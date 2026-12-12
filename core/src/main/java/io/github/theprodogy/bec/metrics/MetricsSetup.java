package io.github.theprodogy.bec.metrics;

import io.github.theprodogy.bec.BecCore;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;

public final class MetricsSetup {

    private static final int PLUGIN_ID = 36016;

    private MetricsSetup() {
    }

    public static Metrics start(BecCore core) {
        Metrics metrics = new Metrics(core.plugin(), PLUGIN_ID);
        metrics.addCustomChart(new SimplePie("storage_type", () -> core.settings().storageType()));
        metrics.addCustomChart(new SimplePie("pages_enabled", () -> onOff(core.settings().pagesEnabled())));
        metrics.addCustomChart(new SimplePie("sharing_enabled", () -> onOff(core.settings().sharingEnabled())));
        metrics.addCustomChart(new SimplePie("team_chest_enabled", () -> onOff(core.settings().teamEnabled())));
        metrics.addCustomChart(new SimplePie("backups_enabled", () -> onOff(core.settings().autoBackup())));
        metrics.addCustomChart(new SimplePie("platform", () -> core.platform().name()));
        return metrics;
    }

    private static String onOff(boolean value) {
        return value ? "enabled" : "disabled";
    }
}
