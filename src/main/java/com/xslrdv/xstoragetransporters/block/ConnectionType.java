package com.xslrdv.xstoragetransporters.block;

import net.minecraft.util.StringRepresentable;

public enum ConnectionType implements StringRepresentable {
    NONE("none"),
    CONNECTED("connected"),
    EXTRACT("extract"),
    DISABLED("disabled");

    private final String name;
    ConnectionType(String name) { this.name = name; }

    @Override
    public String getSerializedName() { return this.name; }

    public boolean isConnected() {
        return this == CONNECTED || this == EXTRACT;
    }
}
