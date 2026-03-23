package com.suzano.core.enums;

public enum AlgorithmType {

    SUCCESSIVE_SHORTEST_PATH("Successive Shortest Path"),

    NETWORK_SIMPLEX("Network Simplex"),

    OR_TOOLS("OR-Tools");

    private final String displayName;

    AlgorithmType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
