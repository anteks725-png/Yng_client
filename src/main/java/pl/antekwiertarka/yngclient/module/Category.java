package pl.antekwiertarka.yngclient.module;

public enum Category {
    VISUALS("Visuals");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
