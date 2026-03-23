package com.suzano.core.enums;

public enum AllocationOrigin {
    ALGORITHM("Algoritmo", "Sugestão gerada automaticamente"),

    MANUAL("Manual", "Alocação definida manualmente pelo operador");

    private final String label;

    private final String description;

    AllocationOrigin(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
