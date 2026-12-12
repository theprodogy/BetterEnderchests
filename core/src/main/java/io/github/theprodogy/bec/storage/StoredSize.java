package io.github.theprodogy.bec.storage;

public record StoredSize(Integer setRows, Integer setPages, Integer knownRows, Integer knownPages) {

    public static final StoredSize EMPTY = new StoredSize(null, null, null, null);
}
