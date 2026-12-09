package com.makarkondrayenkosalym.voughtpowers.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class VoughtKeys {
    public static final KeyMapping PROFILE = new KeyMapping(
            "key.voughtpowers.profile", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.voughtpowers");
    public static final KeyMapping NEXT_POWER = new KeyMapping(
            "key.voughtpowers.next_power", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.voughtpowers");
    public static final KeyMapping ACTIVATE = new KeyMapping(
            "key.voughtpowers.activate", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.voughtpowers");
    public static final KeyMapping ACTIVATE_SLOT_ONE = new KeyMapping(
            "key.voughtpowers.activate_slot_one", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, "key.categories.voughtpowers");
    public static final KeyMapping ACTIVATE_SLOT_TWO = new KeyMapping(
            "key.voughtpowers.activate_slot_two", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.voughtpowers");

    private VoughtKeys() {}
}
