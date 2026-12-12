package io.github.theprodogy.bec.backup;

import io.github.theprodogy.bec.storage.PageData;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class BackupFiles {

    private static final String MAGIC = "BECBACKUP";
    private static final int VERSION = 1;
    private static final String SUFFIX = ".bec.gz";
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private final File folder;

    public BackupFiles(File dataFolder) {
        this.folder = new File(dataFolder, "backups");
    }

    public String write(String tag, List<PageData> pages) throws IOException {
        if (!folder.isDirectory() && !folder.mkdirs()) {
            throw new IOException("could not create " + folder);
        }
        String name = LocalDateTime.now().format(STAMP) + "-" + tag;
        File temp = new File(folder, name + SUFFIX + ".tmp");
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(new FileOutputStream(temp))))) {
            out.writeUTF(MAGIC);
            out.writeInt(VERSION);
            out.writeInt(pages.size());
            for (PageData page : pages) {
                out.writeUTF(page.owner());
                out.writeInt(page.page());
                out.writeInt(page.data().length);
                out.write(page.data());
            }
        }
        Files.move(temp.toPath(), new File(folder, name + SUFFIX).toPath(), StandardCopyOption.ATOMIC_MOVE);
        return name;
    }

    public List<PageData> read(String name) throws IOException {
        File file = file(name);
        if (!file.isFile()) {
            throw new IOException("backup " + name + " not found");
        }
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new FileInputStream(file))))) {
            if (!MAGIC.equals(in.readUTF()) || in.readInt() != VERSION) {
                throw new IOException(name + " is not a BetterEnderchests backup");
            }
            int count = in.readInt();
            List<PageData> pages = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                String owner = in.readUTF();
                int page = in.readInt();
                byte[] data = new byte[in.readInt()];
                in.readFully(data);
                pages.add(new PageData(owner, page, data));
            }
            return pages;
        }
    }

    public boolean exists(String name) {
        return name.matches("[A-Za-z0-9_.-]+") && file(name).isFile();
    }

    public List<String> list() {
        File[] files = folder.listFiles((dir, file) -> file.endsWith(SUFFIX));
        if (files == null) {
            return List.of();
        }
        return Arrays.stream(files).map(f -> f.getName().substring(0, f.getName().length() - SUFFIX.length()))
                .sorted().toList();
    }

    public void prune(int keep) throws IOException {
        List<String> names = list();
        for (int i = 0; i < names.size() - keep; i++) {
            Files.deleteIfExists(file(names.get(i)).toPath());
        }
    }

    private File file(String name) {
        return new File(folder, name + SUFFIX);
    }
}
