package io.github.theprodogy.bec.config;

public record MysqlSettings(String host, int port, String database, String username, String password,
                            boolean useSsl, String tablePrefix, String serverId) {
}
