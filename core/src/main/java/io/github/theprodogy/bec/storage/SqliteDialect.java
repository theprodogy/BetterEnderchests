package io.github.theprodogy.bec.storage;

import java.util.ArrayList;
import java.util.List;

public final class SqliteDialect implements Dialect {

    @Override
    public String blobType() {
        return "BLOB";
    }

    @Override
    public String upsert(String table, List<String> keys, List<String> columns) {
        List<String> all = new ArrayList<>(keys);
        all.addAll(columns);
        List<String> sets = new ArrayList<>();
        for (String column : columns) {
            sets.add(column + " = excluded." + column);
        }
        return "INSERT INTO " + table + " (" + String.join(", ", all) + ") VALUES (" + Sql.marks(all.size())
                + ") ON CONFLICT (" + String.join(", ", keys) + ") DO UPDATE SET " + String.join(", ", sets);
    }

    @Override
    public String insertIgnore(String table, List<String> columns) {
        return "INSERT OR IGNORE INTO " + table + " (" + String.join(", ", columns) + ") VALUES ("
                + Sql.marks(columns.size()) + ")";
    }

    @Override
    public boolean crossServer() {
        return false;
    }
}
