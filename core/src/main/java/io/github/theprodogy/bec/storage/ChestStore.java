package io.github.theprodogy.bec.storage;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ChestStore {

    public static final int SCHEMA = 1;

    private final Dialect dialect;
    private final String chests;
    private final String sizes;
    private final String guests;
    private final String locks;
    private final String meta;
    private Connection connection;

    public ChestStore(Dialect dialect, String prefix) {
        this.dialect = dialect;
        this.chests = prefix + "chests";
        this.sizes = prefix + "sizes";
        this.guests = prefix + "guests";
        this.locks = prefix + "locks";
        this.meta = prefix + "meta";
    }

    void use(Connection connection) {
        this.connection = connection;
    }

    public Dialect dialect() {
        return dialect;
    }

    void createSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS " + chests + " (owner VARCHAR(64) NOT NULL, page INT NOT NULL, data "
                    + dialect.blobType() + " NOT NULL, PRIMARY KEY (owner, page))");
            statement.execute("CREATE TABLE IF NOT EXISTS " + sizes + " (owner VARCHAR(36) NOT NULL PRIMARY KEY, set_rows INT NULL,"
                    + " set_pages INT NULL, known_rows INT NULL, known_pages INT NULL)");
            statement.execute("CREATE TABLE IF NOT EXISTS " + guests + " (owner VARCHAR(36) NOT NULL, guest VARCHAR(36) NOT NULL,"
                    + " PRIMARY KEY (owner, guest))");
            statement.execute("CREATE TABLE IF NOT EXISTS " + locks + " (owner VARCHAR(64) NOT NULL PRIMARY KEY,"
                    + " server VARCHAR(64) NOT NULL, heartbeat BIGINT NOT NULL)");
            statement.execute("CREATE TABLE IF NOT EXISTS " + meta + " (k VARCHAR(128) NOT NULL PRIMARY KEY, v TEXT NOT NULL)");
        }
        String schema = meta("schema_version");
        if (schema == null) {
            meta("schema_version", String.valueOf(SCHEMA));
        } else if (Integer.parseInt(schema) > SCHEMA) {
            throw new SQLException("Database schema " + schema + " is newer than this plugin supports (" + SCHEMA
                    + "). Update BetterEnderchests.");
        }
    }

    public byte[] page(String owner, int page) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT data FROM " + chests + " WHERE owner = ? AND page = ?")) {
            statement.setString(1, owner);
            statement.setInt(2, page);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getBytes(1) : null;
            }
        }
    }

    public Map<Integer, byte[]> pages(String owner) throws SQLException {
        Map<Integer, byte[]> out = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT page, data FROM " + chests + " WHERE owner = ?")) {
            statement.setString(1, owner);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    out.put(result.getInt(1), result.getBytes(2));
                }
            }
        }
        return out;
    }

    public List<PageData> allPages() throws SQLException {
        List<PageData> out = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT owner, page, data FROM " + chests)) {
            while (result.next()) {
                out.add(new PageData(result.getString(1), result.getInt(2), result.getBytes(3)));
            }
        }
        return out;
    }

    public void write(List<PageData> pages) throws SQLException {
        transaction(() -> {
            for (PageData page : pages) {
                writeOne(page);
            }
        });
    }

    public void writeWithMeta(PageData page, String key, String value) throws SQLException {
        transaction(() -> {
            writeOne(page);
            meta(key, value);
        });
    }

    public void replaceOwner(String owner, Map<Integer, byte[]> pages) throws SQLException {
        transaction(() -> {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM " + chests + " WHERE owner = ?")) {
                statement.setString(1, owner);
                statement.executeUpdate();
            }
            for (Map.Entry<Integer, byte[]> entry : pages.entrySet()) {
                writeOne(new PageData(owner, entry.getKey(), entry.getValue()));
            }
        });
    }

    private void writeOne(PageData page) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                dialect.upsert(chests, List.of("owner", "page"), List.of("data")))) {
            statement.setString(1, page.owner());
            statement.setInt(2, page.page());
            statement.setBytes(3, page.data());
            statement.executeUpdate();
        }
    }

    public StoredSize size(UUID owner) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT set_rows, set_pages, known_rows, known_pages FROM " + sizes + " WHERE owner = ?")) {
            statement.setString(1, owner.toString());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return StoredSize.EMPTY;
                }
                return new StoredSize(integer(result, 1), integer(result, 2), integer(result, 3), integer(result, 4));
            }
        }
    }

    public void setSize(UUID owner, Integer rows, Integer pages) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                dialect.upsert(sizes, List.of("owner"), List.of("set_rows", "set_pages")))) {
            statement.setString(1, owner.toString());
            Sql.intOrNull(statement, 2, rows);
            Sql.intOrNull(statement, 3, pages);
            statement.executeUpdate();
        }
    }

    public void known(UUID owner, int rows, int pages) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                dialect.upsert(sizes, List.of("owner"), List.of("known_rows", "known_pages")))) {
            statement.setString(1, owner.toString());
            statement.setInt(2, rows);
            statement.setInt(3, pages);
            statement.executeUpdate();
        }
    }

    public Set<UUID> guests(UUID owner) throws SQLException {
        Set<UUID> out = new HashSet<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT guest FROM " + guests + " WHERE owner = ?")) {
            statement.setString(1, owner.toString());
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    out.add(UUID.fromString(result.getString(1)));
                }
            }
        }
        return out;
    }

    public boolean addGuest(UUID owner, UUID guest) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(dialect.insertIgnore(guests, List.of("owner", "guest")))) {
            statement.setString(1, owner.toString());
            statement.setString(2, guest.toString());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean removeGuest(UUID owner, UUID guest) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM " + guests + " WHERE owner = ? AND guest = ?")) {
            statement.setString(1, owner.toString());
            statement.setString(2, guest.toString());
            return statement.executeUpdate() > 0;
        }
    }

    public String meta(String key) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT v FROM " + meta + " WHERE k = ?")) {
            statement.setString(1, key);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString(1) : null;
            }
        }
    }

    public void meta(String key, String value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(dialect.upsert(meta, List.of("k"), List.of("v")))) {
            statement.setString(1, key);
            statement.setString(2, value);
            statement.executeUpdate();
        }
    }

    public boolean tryLock(String owner, String server, long now, long staleBefore) throws SQLException {
        if (!dialect.crossServer()) {
            return true;
        }
        try (PreparedStatement insert = connection.prepareStatement(dialect.insertIgnore(locks, List.of("owner", "server", "heartbeat")))) {
            insert.setString(1, owner);
            insert.setString(2, server);
            insert.setLong(3, now);
            if (insert.executeUpdate() > 0) {
                return true;
            }
        }
        try (PreparedStatement update = connection.prepareStatement("UPDATE " + locks
                + " SET server = ?, heartbeat = ? WHERE owner = ? AND (server = ? OR heartbeat < ?)")) {
            update.setString(1, server);
            update.setLong(2, now);
            update.setString(3, owner);
            update.setString(4, server);
            update.setLong(5, staleBefore);
            return update.executeUpdate() > 0;
        }
    }

    public void unlock(String owner, String server) throws SQLException {
        if (!dialect.crossServer()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM " + locks + " WHERE owner = ? AND server = ?")) {
            statement.setString(1, owner);
            statement.setString(2, server);
            statement.executeUpdate();
        }
    }

    public void heartbeat(String server, long now) throws SQLException {
        if (!dialect.crossServer()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement("UPDATE " + locks + " SET heartbeat = ? WHERE server = ?")) {
            statement.setLong(1, now);
            statement.setString(2, server);
            statement.executeUpdate();
        }
    }

    public void clearLocks(String server) throws SQLException {
        if (!dialect.crossServer()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM " + locks + " WHERE server = ?")) {
            statement.setString(1, server);
            statement.executeUpdate();
        }
    }

    public boolean tableExists(String table) throws SQLException {
        DatabaseMetaData data = connection.getMetaData();
        try (ResultSet result = data.getTables(connection.getCatalog(), null, table, new String[]{"TABLE"})) {
            return result.next();
        }
    }

    public List<String[]> legacyRows(String table) throws SQLException {
        List<String[]> out = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT uuid, data FROM " + table)) {
            while (result.next()) {
                out.add(new String[]{result.getString(1), result.getString(2)});
            }
        }
        return out;
    }

    private static Integer integer(ResultSet result, int column) throws SQLException {
        int value = result.getInt(column);
        return result.wasNull() ? null : value;
    }

    private void transaction(SqlBlock block) throws SQLException {
        boolean auto = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            block.run();
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(auto);
        }
    }

    @FunctionalInterface
    private interface SqlBlock {
        void run() throws SQLException;
    }
}
