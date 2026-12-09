package com.makarkondrayenkosalym.voughtpowers.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class VoughtConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue INTERVAL_SECONDS;
    public static final ForgeConfigSpec.DoubleValue KIT_CHANCE;
    public static final ForgeConfigSpec.DoubleValue THREE_CHOICE_CHANCE;
    public static final ForgeConfigSpec.IntValue MAX_SELECTIONS;
    public static final ForgeConfigSpec.IntValue HASTE_REFRESH_TICKS;
    public static final ForgeConfigSpec.BooleanValue DEBUFFS_ENABLED;
    public static final ForgeConfigSpec SERVER_SPEC;

    static {
        BUILDER.push("selection");
        INTERVAL_SECONDS = BUILDER
                .comment("Seconds between personal power selections. Can also be changed with /powers interval.")
                .defineInRange("intervalSeconds", 60, 10, 3600);
        KIT_CHANCE = BUILDER
                .comment("Chance that a choice slot contains a rare hero package.")
                .defineInRange("kitChance", 0.28D, 0.0D, 1.0D);
        THREE_CHOICE_CHANCE = BUILDER
                .comment("Chance for a special event to offer three cards instead of two.")
                .defineInRange("threeChoiceChance", 0.08D, 0.0D, 1.0D);
        MAX_SELECTIONS = BUILDER
                .comment("Maximum number of retained power selections. Set to 0 for no limit; change with /powers limit.")
                .defineInRange("maxSelections", 15, 0, 500);
        BUILDER.pop();

        BUILDER.push("abilities");
        HASTE_REFRESH_TICKS = BUILDER
                .comment("How often the Haste II effect is refreshed, in ticks. 20 ticks = 1 second.")
                .defineInRange("hasteRefreshTicks", 20, 5, 200);
        BUILDER.pop();

        BUILDER.push("gameplay");
        DEBUFFS_ENABLED = BUILDER
                .comment("Whether negative power drawbacks are active. Can be toggled with /powers debuffs.")
                .define("debuffsEnabled", true);
        BUILDER.pop();

        SERVER_SPEC = BUILDER.build();
    }

    private VoughtConfig() {}
}
