package io.github.theprodogy.bec.storage;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class Db {

    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "BetterEnderchests-DB");
        thread.setDaemon(true);
        return thread;
    });
    private final ChestStore store;
    private final ConnectionFactory factory;
    private Connection connection;

    public Db(ChestStore store, ConnectionFactory factory) {
        this.store = store;
        this.factory = factory;
    }

    public boolean crossServer() {
        return store.dialect().crossServer();
    }

    public void start() throws Exception {
        executor.submit(() -> {
            ensure();
            store.createSchema();
            return null;
        }).get(30, TimeUnit.SECONDS);
    }

    public <T> CompletableFuture<T> call(SqlCall<T> call) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ensure();
                return call.run(store);
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, executor);
    }

    public <T> T callNow(SqlCall<T> call, long timeoutSeconds) throws Exception {
        try {
            return call(call).get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (java.util.concurrent.ExecutionException e) {
            Throwable cause = e.getCause() instanceof CompletionException c && c.getCause() != null ? c.getCause() : e.getCause();
            throw cause instanceof Exception ex ? ex : e;
        }
    }

    public void stop() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(15, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        closeQuietly();
    }

    private void ensure() throws SQLException {
        if (connection != null && !connection.isClosed() && connection.isValid(2)) {
            return;
        }
        closeQuietly();
        connection = factory.open();
        store.use(connection);
    }

    private void closeQuietly() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException ignored) {
        }
        connection = null;
    }
}
