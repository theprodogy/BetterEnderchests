package io.github.theprodogy.bec.storage;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class UnsavedDump {

    private final File folder;
    private final Logger log;

    public UnsavedDump(File dataFolder, Logger log) {
        this.folder = new File(dataFolder, "unsaved");
        this.log = log;
    }

    public void write(List<PageData> pages) {
        if (pages.isEmpty()) {
            return;
        }
        if (!folder.isDirectory() && !folder.mkdirs()) {
            log.severe("Could not create " + folder + ", " + pages.size() + " unsaved chest pages are lost");
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        int i = 0;
        for (PageData page : pages) {
            String path = "pages." + i++;
            yaml.set(path + ".owner", page.owner());
            yaml.set(path + ".page", page.page());
            yaml.set(path + ".data", Base64.getEncoder().encodeToString(page.data()));
        }
        File file = new File(folder, "unsaved-" + System.currentTimeMillis() + ".yml");
        try {
            yaml.save(file);
            log.severe("Saved " + pages.size() + " chest pages that could not reach the database to " + file
                    + ". They are written back on the next start.");
        } catch (IOException e) {
            log.severe("Could not write " + file + ": " + e.getMessage());
        }
    }

    public void replay(Db db) {
        File[] files = folder.listFiles((dir, name) -> name.startsWith("unsaved-") && name.endsWith(".yml"));
        if (files == null) {
            return;
        }
        for (File file : files) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            ConfigurationSection section = yaml.getConfigurationSection("pages");
            List<PageData> pages = new ArrayList<>();
            if (section != null) {
                for (String key : section.getKeys(false)) {
                    String owner = section.getString(key + ".owner");
                    String data = section.getString(key + ".data");
                    if (owner != null && data != null) {
                        pages.add(new PageData(owner, section.getInt(key + ".page"), Base64.getDecoder().decode(data)));
                    }
                }
            }
            try {
                db.callNow(store -> {
                    store.write(pages);
                    return null;
                }, 60);
                if (!file.delete()) {
                    log.warning("Could not delete " + file + " after restoring it, delete it by hand");
                }
                log.info("Restored " + pages.size() + " unsaved chest pages from " + file.getName());
            } catch (Exception e) {
                log.severe("Could not restore " + file.getName() + ": " + e.getMessage() + ". It stays for the next start.");
            }
        }
    }
}
