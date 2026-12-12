package io.github.theprodogy.bec.backup;

import io.github.theprodogy.bec.BecCore;
import java.time.LocalDate;
import java.time.LocalTime;

public final class BackupScheduler implements Runnable {

    private final BecCore core;
    private LocalDate lastRun;

    public BackupScheduler(BecCore core) {
        this.core = core;
    }

    @Override
    public void run() {
        if (!core.settings().autoBackup()) {
            return;
        }
        LocalTime now = LocalTime.now();
        LocalDate today = LocalDate.now();
        LocalTime target = core.settings().backupTime();
        if (today.equals(lastRun) || now.isBefore(target) || now.isAfter(target.plusMinutes(5))) {
            return;
        }
        lastRun = today;
        core.backups().create("auto");
    }
}
