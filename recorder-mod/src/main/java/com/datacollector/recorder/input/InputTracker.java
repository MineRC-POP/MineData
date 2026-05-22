package com.datacollector.recorder.input;

import net.minecraft.client.MinecraftClient;

public class InputTracker {

    public record InputSnapshot(
            boolean attack,
            boolean back,
            boolean forward,
            boolean jump,
            boolean left,
            boolean right,
            boolean sneak,
            boolean sprint,
            boolean use,
            boolean drop,
            boolean inventory,
            int hotbar,
            boolean isGuiOpen,
            float mouseX,
            float mouseY
    ) {}

    public static InputSnapshot capture(MinecraftClient mc) {
        boolean attack = mc.options.attackKey.isPressed();
        boolean use = mc.options.useKey.isPressed();
        boolean forward = mc.options.forwardKey.isPressed();
        boolean back = mc.options.backKey.isPressed();
        boolean left = mc.options.leftKey.isPressed();
        boolean right = mc.options.rightKey.isPressed();
        boolean jump = mc.options.jumpKey.isPressed();
        boolean sneak = mc.options.sneakKey.isPressed();
        boolean sprint = mc.options.sprintKey.isPressed();
        boolean drop = mc.options.dropKey.isPressed();
        boolean inventory = mc.options.inventoryKey.isPressed();

        int hotbar = mc.player != null ? mc.player.getInventory().selectedSlot : 0;
        boolean isGuiOpen = mc.currentScreen != null;

        float mouseX = (float) mc.mouse.getX();
        float mouseY = (float) mc.mouse.getY();

        return new InputSnapshot(
                attack, back, forward, jump, left, right,
                sneak, sprint, use, drop, inventory,
                hotbar, isGuiOpen, mouseX, mouseY
        );
    }
}
