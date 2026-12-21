package com.example.helper;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Items;

public final class Totem {
    private static final int OFFHAND_SLOT = 45; // InventoryMenu offhand slot

    public static void toOffhand(Minecraft mc) {
        var p = mc.player;
        if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
        InventoryMenu menu = p.inventoryMenu;
        for (int i = 9; i <= 44; i++) { // main inventory + hotbar
            if (menu.slots.get(i).getItem().is(Items.TOTEM_OF_UNDYING)) {
                // SWAP with button 40 = swap with offhand
                mc.gameMode.handleContainerInput(menu.containerId, i, 40, ContainerInput.SWAP, p);
                return;
            }
        }
    }
}
