package com.derex.chestelytraswapper.client;

import java.util.Locale;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ChestSwapper {

    public static SwapKeyBinding swapKey;
    private static int lastChestplateSlot = -1;
    private static int lastElytraSlot = -1;

    public static SwapKeyBinding createKey() {
        if (swapKey == null) {
            KeyMapping.Category category = KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath("chestelytraswapper", "swap"));
            swapKey = new SwapKeyBinding("key.chestelytraswapper.swap", InputConstants.KEY_G, category);
        }
        return swapKey;
    }

    public static void resetMemory() {
        lastChestplateSlot = -1;
        lastElytraSlot = -1;
    }

    public static void swap(Minecraft client) {
        if (!(client.player instanceof LocalPlayer player) || client.gameMode == null || player.isDeadOrDying()) {
            return;
        }

        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean wearingElytra = worn.has(DataComponents.GLIDER);
        boolean wearingChestplate = isChestplate(worn);

        if (!worn.isEmpty() && !wearingElytra && !wearingChestplate) {
            return;
        }

        int slot = wearingElytra ? findBestChestplate(player) : findBestElytra(player);
        if (slot < 0) return;

        if (wearingChestplate) {
            lastChestplateSlot = slot;
        } else if (wearingElytra) {
            lastElytraSlot = slot;
        }

        int chestMenuSlot = getArmorMenuSlot(player, EquipmentSlot.CHEST);
        if (chestMenuSlot < 0) return;

        int sentSlot = getMenuSlot(slot);
        client.gameMode.handleContainerInput(InventoryMenu.CONTAINER_ID, sentSlot, 0, ContainerInput.PICKUP, player);
        if (player.inventoryMenu.getCarried().isEmpty()) return;
        client.gameMode.handleContainerInput(InventoryMenu.CONTAINER_ID, chestMenuSlot, 0, ContainerInput.PICKUP, player);
        client.gameMode.handleContainerInput(InventoryMenu.CONTAINER_ID, sentSlot, 0, ContainerInput.PICKUP, player);
    }

    private static int findBestChestplate(LocalPlayer player) {
        if (isValidSlot(lastChestplateSlot) && isChestplate(player.getInventory().getItem(lastChestplateSlot))) {
            return lastChestplateSlot;
        }

        int bestSlot = -1;
        double bestScore = -1;
        for (int slot : searchOrder()) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!isChestplate(stack)) continue;
            double score = scoreChestplate(stack, slot);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private static int findBestElytra(LocalPlayer player) {
        if (isValidSlot(lastElytraSlot) && isUsableElytra(player.getInventory().getItem(lastElytraSlot))) {
            return lastElytraSlot;
        }

        int bestSlot = -1;
        int bestScore = -1;
        for (int slot : searchOrder()) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!isUsableElytra(stack)) continue;
            int remaining = stack.getMaxDamage() - stack.getDamageValue();
            int score = remaining + (stack.isEnchanted() ? 500 : 0);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private static boolean isChestplate(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() == Items.ELYTRA) return false;
        var equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot() != EquipmentSlot.CHEST) return false;
        return stack.getItem().toString().toLowerCase(Locale.ROOT).contains("chestplate");
    }

    private static boolean isUsableElytra(ItemStack stack) {
        if (!stack.has(DataComponents.GLIDER)) return false;
        return !stack.isDamageableItem() || stack.getMaxDamage() - stack.getDamageValue() > 1;
    }

    private static double scoreChestplate(ItemStack stack, int slot) {
        double score = 100;
        if (stack.is(Items.NETHERITE_CHESTPLATE)) score = 600;
        else if (stack.is(Items.DIAMOND_CHESTPLATE)) score = 500;
        else if (stack.is(Items.IRON_CHESTPLATE)) score = 400;
        else if (stack.is(Items.CHAINMAIL_CHESTPLATE)) score = 300;
        else if (stack.is(Items.GOLDEN_CHESTPLATE)) score = 200;

        score += stack.getEnchantments().size() * 50.0;
        if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
            score += (1.0 - (double) stack.getDamageValue() / stack.getMaxDamage()) * 20.0;
        }
        if (slot < 9) score += 5.0;
        return score;
    }

    private static int[] searchOrder() {
        int mainSize = Inventory.INVENTORY_SIZE;
        int hotbarSize = Inventory.getSelectionSize();
        int[] order = new int[mainSize + 1];
        for (int i = 0; i < mainSize - hotbarSize; i++) {
            order[i] = i + hotbarSize;
        }
        order[mainSize - hotbarSize] = Inventory.SLOT_OFFHAND;
        for (int i = 0; i < hotbarSize; i++) {
            order[mainSize - hotbarSize + 1 + i] = i;
        }
        return order;
    }

    private static boolean isValidSlot(int slot) {
        return (slot >= 0 && slot < Inventory.INVENTORY_SIZE) || slot == Inventory.SLOT_OFFHAND;
    }

    private static int getArmorMenuSlot(LocalPlayer player, EquipmentSlot equipmentSlot) {
        int containerSlot = equipmentSlot.getIndex(Inventory.INVENTORY_SIZE);
        for (int i = InventoryMenu.ARMOR_SLOT_START; i < InventoryMenu.ARMOR_SLOT_END; i++) {
            if (player.inventoryMenu.slots.get(i).getContainerSlot() == containerSlot) {
                return i;
            }
        }
        return -1;
    }

    private static int getMenuSlot(int slot) {
        if (slot == Inventory.SLOT_OFFHAND) return InventoryMenu.SHIELD_SLOT;
        if (slot < Inventory.getSelectionSize()) return InventoryMenu.USE_ROW_SLOT_START + slot;
        return slot;
    }
}
