package io.github.theprodogy.bec.chest;

import java.util.UUID;

public record ChestKey(String owner, int page) {

    private static final String TEAM = "team:";

    public static ChestKey of(UUID owner, int page) {
        return new ChestKey(owner.toString(), page);
    }

    public static ChestKey team(String team) {
        return new ChestKey(TEAM + team, 1);
    }

    public boolean team() {
        return owner.startsWith(TEAM);
    }

    public String teamName() {
        return owner.substring(TEAM.length());
    }

    public UUID ownerId() {
        return UUID.fromString(owner);
    }

    public ChestKey withPage(int page) {
        return new ChestKey(owner, page);
    }
}
