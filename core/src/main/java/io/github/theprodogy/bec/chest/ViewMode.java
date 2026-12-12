package io.github.theprodogy.bec.chest;

public enum ViewMode {
    OWNER,
    GUEST,
    TEAM,
    SEE,
    SEE_EDIT;

    public boolean viewOnly() {
        return this == SEE;
    }
}
