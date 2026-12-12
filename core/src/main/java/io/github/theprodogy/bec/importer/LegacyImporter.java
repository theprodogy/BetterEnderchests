package io.github.theprodogy.bec.importer;

import io.github.theprodogy.bec.storage.ChestStore;
import io.github.theprodogy.bec.storage.ItemCodec;
import io.github.theprodogy.bec.storage.PageData;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class LegacyImporter {

    private static final String META = "legacy_import";
    private static final Pattern KEY = Pattern.compile("([0-9a-fA-F-]{36})(?:_page(\\d+))?");

    private final File folder;
    private final Logger log;
    private final String legacyTable;
    private int pages;
    private int failed;

    public LegacyImporter(File folder, Logger log, String legacyTable) {
        this.folder = folder;
        this.log = log;
        this.legacyTable = legacyTable;
    }

    public Void run(ChestStore store) throws Exception {
        if (store.meta(META) != null) {
            return null;
        }
        File data = new File(folder, "data");
        File[] files = data.listFiles((dir, name) -> name.endsWith(".data"));
        File sizes = first(new File(data, "slot_upgrades.yml"), new File(folder, "slot_upgrades.yml"));
        File invites = new File(folder, "invites.yml");
        boolean table = store.dialect().crossServer() && !legacyTable.isEmpty() && store.tableExists(legacyTable);
        if ((files == null || files.length == 0) && sizes == null && !invites.isFile() && !table) {
            store.meta(META, "nothing");
            return null;
        }
        log.info("Old BetterEnderchests data found, importing it...");
        try {
            if (files != null) {
                for (File file : files) {
                    String key = file.getName().substring(0, file.getName().length() - ".data".length());
                    importPage(store, key, Files.readString(file.toPath(), StandardCharsets.UTF_8));
                }
            }
            if (table) {
                for (String[] row : store.legacyRows(legacyTable)) {
                    importPage(store, row[0], row[1]);
                }
            }
        } catch (LinkageError e) {
            log.severe("This server can no longer read the old chest format, import the old data on 1.21.x first. "
                    + "Nothing was changed.");
            return null;
        }
        int sizeCount = sizes == null ? 0 : importSizes(store, sizes);
        int guestCount = invites.isFile() ? importInvites(store, invites) : 0;
        store.meta(META, System.currentTimeMillis() + " pages=" + pages + " failed=" + failed);
        archive(data, sizes, invites);
        log.info("Imported " + pages + " chest pages, " + sizeCount + " size overrides and " + guestCount
                + " invites from the old plugin" + (failed > 0 ? ", " + failed + " pages failed (kept in legacy/)" : "") + ".");
        return null;
    }

    private void importPage(ChestStore store, String key, String base64) throws Exception {
        Matcher matcher = KEY.matcher(key.trim());
        if (!matcher.matches()) {
            return;
        }
        String owner = UUID.fromString(matcher.group(1)).toString();
        int page = matcher.group(2) == null ? 1 : Integer.parseInt(matcher.group(2));
        try {
            String text = base64 == null ? "" : base64.lines().findFirst().orElse("");
            store.write(List.of(new PageData(owner, page, ItemCodec.encode(LegacyCodec.decode(text)))));
            pages++;
        } catch (IOException e) {
            failed++;
            log.warning("Could not read old chest " + key + ": " + e.getMessage());
        }
    }

    private static int importSizes(ChestStore store, File file) throws Exception {
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        List<String> owners = new ArrayList<>();
        for (String section : List.of("rows", "pages")) {
            ConfigurationSection values = yaml.getConfigurationSection(section);
            if (values != null) {
                for (String owner : values.getKeys(false)) {
                    if (!owners.contains(owner)) {
                        owners.add(owner);
                    }
                }
            }
        }
        int count = 0;
        for (String owner : owners) {
            UUID id;
            try {
                id = UUID.fromString(owner);
            } catch (IllegalArgumentException e) {
                continue;
            }
            Integer rows = yaml.isInt("rows." + owner) ? Math.max(3, Math.min(6, yaml.getInt("rows." + owner))) : null;
            Integer pageCount = yaml.isInt("pages." + owner) ? Math.max(1, yaml.getInt("pages." + owner)) : null;
            store.setSize(id, rows, pageCount);
            count++;
        }
        return count;
    }

    private static int importInvites(ChestStore store, File file) throws Exception {
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        int count = 0;
        for (String owner : yaml.getKeys(false)) {
            for (String entry : yaml.getStringList(owner)) {
                try {
                    if (store.addGuest(UUID.fromString(owner), UUID.fromString(entry.split(":")[0].trim()))) {
                        count++;
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return count;
    }

    private void archive(File data, File sizes, File invites) throws IOException {
        File target = new File(folder, "legacy");
        if (!target.isDirectory() && !target.mkdirs()) {
            throw new IOException("could not create " + target);
        }
        for (File file : new File[]{data, sizes, invites}) {
            if (file != null && file.exists()) {
                Files.move(file.toPath(), new File(target, file.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private static File first(File a, File b) {
        return a.isFile() ? a : b.isFile() ? b : null;
    }
}
