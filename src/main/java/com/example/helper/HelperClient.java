package com.example.helper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Right Alt + <swap hands key (F)>  - totem mode on/off
 *   ON: swap hands key puts a totem into the offhand instead of swapping.
 * Right Alt + C - crit hint mode on/off
 * Right Alt + M - elytra-mace mode on/off
 *   ON: attack click on a player while wearing elytra = chestplate, mace hit, elytra back.
 */
public class HelperClient implements ClientModInitializer {
    // Change only these two letters if they conflict with other mods
    private static final int KEY_CRIT = GLFW.GLFW_KEY_C;
    private static final int KEY_MACE = GLFW.GLFW_KEY_M;

    private boolean totemMode, critMode, maceMode;
    private boolean wasCrit, wasMace;
    private final ElytraMace elytraMace = new ElytraMace();

    private static boolean down(long w, int key) {
        return GLFW.glfwGetKey(w, key) == GLFW.GLFW_PRESS;
    }

    private static void say(Minecraft mc, String name, boolean on) {
        mc.gui.hud.setOverlayMessage(Component.literal(name + ": " + (on ? "ON" : "OFF")), false);
    }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.gameMode == null || mc.gui.screen() != null) return;
            long w = mc.getWindow().handle();
            boolean altR = down(w, GLFW.GLFW_KEY_RIGHT_ALT);

            // Totem mode: runs before vanilla handles the swap key
            var swapKey = mc.options.keySwapOffhand;
            if (altR) {
                while (swapKey.consumeClick()) {
                    totemMode = !totemMode;
                    say(mc, "Totem mode", totemMode);
                }
            } else if (totemMode) {
                while (swapKey.consumeClick()) Totem.toOffhand(mc);
            }

            // Letter toggles
            boolean critNow = altR && down(w, KEY_CRIT);
            boolean maceNow = altR && down(w, KEY_MACE);
            if (critNow && !wasCrit) { critMode = !critMode; say(mc, "Crit hint", critMode); }
            if (maceNow && !wasMace) { maceMode = !maceMode; say(mc, "Elytra-mace mode", maceMode); }
            wasCrit = critNow;
            wasMace = maceNow;

            // Mace mode: attack click triggers the sequence when everything is ready
            if (maceMode) {
                var attack = mc.options.keyAttack;
                if (elytraMace.busy()) {
                    while (attack.consumeClick()) { }
                } else if (attack.isDown() && elytraMace.start(mc)) {
                    while (attack.consumeClick()) { }
                }
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.gameMode == null) return;
            elytraMace.tick(mc);
            if (critMode) CritHint.tick(mc);
        });
    }
}
