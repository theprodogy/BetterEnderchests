package io.github.theprodogy.bec;

import io.github.theprodogy.bec.access.KnownSizeListener;
import io.github.theprodogy.bec.access.SizeResolver;
import io.github.theprodogy.bec.admin.SizeAdmin;
import io.github.theprodogy.bec.backup.BackupCommands;
import io.github.theprodogy.bec.backup.BackupScheduler;
import io.github.theprodogy.bec.backup.BackupService;
import io.github.theprodogy.bec.chest.ChestCache;
import io.github.theprodogy.bec.chest.ChestListener;
import io.github.theprodogy.bec.chest.ChestOpener;
import io.github.theprodogy.bec.command.EcActions;
import io.github.theprodogy.bec.config.ConfigUpdater;
import io.github.theprodogy.bec.config.Messages;
import io.github.theprodogy.bec.config.Settings;
import io.github.theprodogy.bec.config.Sounds;
import io.github.theprodogy.bec.guard.Blacklist;
import io.github.theprodogy.bec.guard.BlockRedirect;
import io.github.theprodogy.bec.guard.ClickGuard;
import io.github.theprodogy.bec.guard.OpenCooldown;
import io.github.theprodogy.bec.importer.LegacyImporter;
import io.github.theprodogy.bec.importer.VanillaImporter;
import io.github.theprodogy.bec.metrics.MetricsSetup;
import io.github.theprodogy.bec.own.OwnChestAction;
import io.github.theprodogy.bec.page.NavRow;
import io.github.theprodogy.bec.page.PageSwitcher;
import io.github.theprodogy.bec.platform.Platform;
import io.github.theprodogy.bec.see.SeeAction;
import io.github.theprodogy.bec.share.GuestService;
import io.github.theprodogy.bec.share.SharedChestAction;
import io.github.theprodogy.bec.storage.ChestStore;
import io.github.theprodogy.bec.storage.ConnectionFactory;
import io.github.theprodogy.bec.storage.Db;
import io.github.theprodogy.bec.storage.MysqlDialect;
import io.github.theprodogy.bec.storage.PageData;
import io.github.theprodogy.bec.storage.ServerId;
import io.github.theprodogy.bec.storage.SqliteDialect;
import io.github.theprodogy.bec.storage.UnsavedDump;
import io.github.theprodogy.bec.team.TeamChestAction;
import java.io.File;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bstats.bukkit.Metrics;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class BecCore {

    private final JavaPlugin plugin;
    private final Platform platform;
    private final Messages messages;
    private final Sounds sounds;
    private volatile Settings settings;
    private String serverId;
    private Db db;
    private UnsavedDump dump;
    private ChestCache cache;
    private NavRow nav;
    private PageSwitcher pages;
    private ChestOpener opener;
    private SizeResolver sizes;
    private OpenCooldown cooldown;
    private Blacklist blacklist;
    private VanillaImporter vanilla;
    private OwnChestAction own;
    private SharedChestAction shared;
    private GuestService guests;
    private TeamChestAction team;
    private SeeAction see;
    private SizeAdmin sizeAdmin;
    private BackupService backups;
    private BackupCommands backupCommands;
    private EcActions actions;
    private Metrics metrics;
    private boolean enabled;

    public BecCore(JavaPlugin plugin, Platform platform) {
        this.plugin = plugin;
        this.platform = platform;
        this.messages = new Messages(platform.text());
        this.sounds = new Sounds(this::settings);
    }

    public boolean enable() {
        try {
            File folder = plugin.getDataFolder();
            if (!folder.isDirectory() && !folder.mkdirs()) {
                throw new IllegalStateException("could not create " + folder);
            }
            loadFiles();
            settings.warnings().forEach(w -> log().warning("config.yml: " + w));
            serverId = ServerId.resolve(folder, settings.mysql().serverId());
            db = openDb(folder);
            db.start();
            String server = serverId;
            db.callNow(store -> {
                store.clearLocks(server);
                return null;
            }, 30);
            dump = new UnsavedDump(folder, log());
            dump.replay(db);
            db.callNow(new LegacyImporter(folder, log(), settings.legacyTable())::run, 600);
        } catch (Exception e) {
            log().log(Level.SEVERE, "BetterEnderchests could not start, the plugin is disabled", e);
            if (db != null) {
                db.stop();
            }
            return false;
        }
        cache = new ChestCache(this);
        nav = new NavRow(this);
        pages = new PageSwitcher(this);
        opener = new ChestOpener(this);
        sizes = new SizeResolver(this);
        cooldown = new OpenCooldown(this);
        blacklist = new Blacklist(this);
        vanilla = new VanillaImporter(this);
        own = new OwnChestAction(this);
        shared = new SharedChestAction(this);
        guests = new GuestService(this);
        team = new TeamChestAction(this);
        see = new SeeAction(this);
        sizeAdmin = new SizeAdmin(this);
        backups = new BackupService(this);
        backupCommands = new BackupCommands(this);
        actions = new EcActions(this);

        for (Listener listener : List.of(new ChestListener(this), new ClickGuard(this), new BlockRedirect(this),
                new KnownSizeListener(this))) {
            plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        }
        platform.tasks().repeat(cache::flushAll, 10);
        platform.tasks().repeat(new BackupScheduler(this), 1200);
        if (db.crossServer()) {
            String server = serverId;
            platform.tasks().repeat(() -> db.call(store -> {
                store.heartbeat(server, System.currentTimeMillis());
                return null;
            }), 200);
        }
        if (platform.tasks().folia() && settings.teamEnabled()) {
            log().info("Team chests are off on Folia (scoreboards are not available there)");
        }
        applyMetrics();
        enabled = true;
        return true;
    }

    private Db openDb(File folder) {
        if (settings.mysqlEnabled()) {
            return new Db(new ChestStore(new MysqlDialect(), settings.mysql().tablePrefix()),
                    ConnectionFactory.mysql(settings.mysql()));
        }
        return new Db(new ChestStore(new SqliteDialect(), "bec_"), ConnectionFactory.sqlite(new File(folder, "chests.db")));
    }

    private void loadFiles() throws Exception {
        ConfigUpdater.update(plugin, "config.yml");
        ConfigUpdater.update(plugin, "messages.yml");
        plugin.reloadConfig();
        settings = Settings.load(plugin.getConfig());
        messages.load(new File(plugin.getDataFolder(), "messages.yml"));
    }

    public List<String> reload() {
        try {
            String storage = settings.storageType();
            loadFiles();
            cache.clearBroken();
            if (!storage.equals(settings.storageType())) {
                log().warning("storage-type changed, restart the server to switch storage");
            }
            applyMetrics();
            settings.warnings().forEach(w -> log().warning("config.yml: " + w));
            return settings.warnings();
        } catch (Exception e) {
            log().log(Level.SEVERE, "Reload failed, keeping the old settings", e);
            return null;
        }
    }

    private void applyMetrics() {
        if (settings.metrics() && metrics == null) {
            metrics = MetricsSetup.start(this);
        } else if (!settings.metrics() && metrics != null) {
            metrics.shutdown();
            metrics = null;
        }
    }

    public void disable() {
        if (!enabled) {
            return;
        }
        enabled = false;
        if (metrics != null) {
            metrics.shutdown();
            metrics = null;
        }
        platform.tasks().cancelAll();
        List<PageData> pending = cache.shutdown();
        if (!pending.isEmpty()) {
            try {
                db.callNow(store -> {
                    store.write(pending);
                    return null;
                }, 20);
            } catch (Exception e) {
                log().log(Level.SEVERE, "Could not save open ender chests on shutdown", e);
                dump.write(pending);
            }
        }
        String server = serverId;
        try {
            db.callNow(store -> {
                store.clearLocks(server);
                return null;
            }, 10);
        } catch (Exception e) {
            log().warning("Could not release chest locks: " + e.getMessage());
        }
        db.stop();
    }

    public JavaPlugin plugin() {
        return plugin;
    }

    public Platform platform() {
        return platform;
    }

    public Logger log() {
        return plugin.getLogger();
    }

    public Settings settings() {
        return settings;
    }

    public Messages messages() {
        return messages;
    }

    public Sounds sounds() {
        return sounds;
    }

    public String serverId() {
        return serverId;
    }

    public Db db() {
        return db;
    }

    public ChestCache cache() {
        return cache;
    }

    public NavRow nav() {
        return nav;
    }

    public PageSwitcher pages() {
        return pages;
    }

    public ChestOpener opener() {
        return opener;
    }

    public SizeResolver sizes() {
        return sizes;
    }

    public OpenCooldown cooldown() {
        return cooldown;
    }

    public Blacklist blacklist() {
        return blacklist;
    }

    public VanillaImporter vanilla() {
        return vanilla;
    }

    public OwnChestAction own() {
        return own;
    }

    public SharedChestAction shared() {
        return shared;
    }

    public GuestService guests() {
        return guests;
    }

    public TeamChestAction team() {
        return team;
    }

    public SeeAction see() {
        return see;
    }

    public SizeAdmin sizeAdmin() {
        return sizeAdmin;
    }

    public BackupService backups() {
        return backups;
    }

    public BackupCommands backupCommands() {
        return backupCommands;
    }

    public EcActions actions() {
        return actions;
    }
}
