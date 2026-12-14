package com.spearbackport;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public class SpearBackport implements ModInitializer {
    @Override
    public void onInitialize() {
        register("wooden_spear", ToolMaterial.WOOD);
        register("stone_spear", ToolMaterial.STONE);
        register("iron_spear", ToolMaterial.IRON);
        register("golden_spear", ToolMaterial.GOLD);
        register("diamond_spear", ToolMaterial.DIAMOND);
        register("netherite_spear", ToolMaterial.NETHERITE);
    }

    private static void register(String name, ToolMaterial material) {
        // نفس الأيدي حق 1.21.11 (minecraft:iron_spear ...) عشان الأوامر والسيرفرات تشتغل
        Identifier id = Identifier.of("minecraft", name);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        Item item = new SpearItem(material, new Item.Settings().registryKey(key));
        Registry.register(Registries.ITEM, key, item);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(item));
    }
}
