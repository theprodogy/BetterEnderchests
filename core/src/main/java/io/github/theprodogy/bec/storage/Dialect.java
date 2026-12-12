package io.github.theprodogy.bec.storage;

import java.util.List;

public interface Dialect {

    String blobType();

    String upsert(String table, List<String> keys, List<String> columns);

    String insertIgnore(String table, List<String> columns);

    boolean crossServer();
}
