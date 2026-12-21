package com.example.helper;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.Entity;

/** Step per tick: elytra -> chestplate, select mace, hit, back to elytra, restore slot. */
public class ElytraMace {
    private static final int CHEST_SLOT = 6; // InventoryMenu chest armor slot

    private int step = -1;
    private int chestplateSlot = -1;
    private int prevHotbar;
    private Entity target;

    private static boolean isChestplate(ItemStack s) {
        var eq = s.get(DataComponents.EQUIPPABLE);
        return eq != null && eq.slot() == EquipmentSlot.CHEST && !s.is(Items.ELYTRA);
    }

    /** Move item between two menu slots using 3 pickup clicks (swaps them). */
    private static void swapSlots(Minecraft mc, int a, int b) {
        Player p = mc.player;
        int id = p.inventoryMenu.containerId;
        mc.gameMode.handleContainerInput(id, a, 0, ContainerInput.PICKUP, p);
        mc.gameMode.handleContainerInput(id, b, 0, ContainerInput.PICKUP, p);
        mc.gameMode.handleContainerInput(id, a, 0, ContainerInput.PICKUP, p);
    }

    public boolean busy() {
        return step != -1;
    }

    /** Returns true when the sequence started. */
    public boolean start(Minecraft mc) {
        if (step != -1) return false;
        var p = mc.player;
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Player)) return false;
        if (!p.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) return false;

        InventoryMenu menu = p.inventoryMenu;
        chestplateSlot = -1;
        for (int i = 9; i <= 44; i++) {
            if (isChestplate(menu.slots.get(i).getItem())) { chestplateSlot = i; break; }
        }
        int maceHotbar = -1;
        for (int i = 0; i < 9; i++) {
            if (p.getInventory().getItem(i).is(Items.MACE)) { maceHotbar = i; break; }
        }
        if (chestplateSlot == -1 || maceHotbar == -1) return false;

        target = hit.getEntity();
        prevHotbar = p.getInventory().getSelectedSlot();
        p.getInventory().setSelectedSlot(maceHotbar);
        step = 0;
        return true;
    }

    public void tick(Minecraft mc) {
        if (step == -1) return;
        var p = mc.player;
        switch (step) {
            case 0 -> swapSlots(mc, CHEST_SLOT, chestplateSlot);          // elytra -> chestplate
            case 1 -> {                                                    // hit
                if (target != null && target.isAlive()) {
                    mc.gameMode.attack(p, target);
                    p.swing(InteractionHand.MAIN_HAND);
                }
            }
            case 2 -> swapSlots(mc, CHEST_SLOT, chestplateSlot);          // chestplate -> elytra
            default -> {
                p.getInventory().setSelectedSlot(prevHotbar);              // fireworks slot untouched
                step = -1;
                target = null;
                return;
            }
        }
        step++;
    }
}
