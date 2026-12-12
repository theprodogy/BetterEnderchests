package io.github.theprodogy.bec.storage;

@FunctionalInterface
public interface SqlCall<T> {

    T run(ChestStore store) throws Exception;
}
