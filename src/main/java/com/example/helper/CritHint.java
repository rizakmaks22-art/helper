package com.example.helper;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Only shows a hint. The player presses attack himself. */
public final class CritHint {
    public static void tick(Minecraft mc) {
        var p = mc.player;
        boolean canCrit = p.fallDistance > 0
                && !p.onGround()
                && !p.onClimbable()
                && !p.isInWater()
                && !p.isPassenger()
                && p.getAttackStrengthScale(0.5f) > 0.9f;
        if (canCrit) mc.gui.hud.setOverlayMessage(Component.literal("CRIT!"), false);
    }
}
