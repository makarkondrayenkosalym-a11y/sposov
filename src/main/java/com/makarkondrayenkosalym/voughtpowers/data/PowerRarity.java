package com.makarkondrayenkosalym.voughtpowers.data;

public enum PowerRarity {
    COMMON("ОБЫЧНАЯ", 0xFFB7C2CE),
    RARE("РЕДКАЯ", 0xFF55C7E8),
    EPIC("ЭПИЧЕСКАЯ", 0xFFB18AFF),
    LEGENDARY("ЛЕГЕНДАРНАЯ", 0xFFFFB84D);

    private final String displayName;
    private final int color;

    PowerRarity(String displayName, int color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String displayName() { return displayName; }
    public int color() { return color; }

    public static PowerRarity byName(String name) {
        try {
            return valueOf(name);
        } catch (IllegalArgumentException | NullPointerException ignored) {
            return COMMON;
        }
    }
}
