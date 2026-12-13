package com.theabyss.item;

import com.theabyss.TheAbyss;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;

/** Craftable four-piece diving suit for long expeditions in the Abyss. */
public final class AbyssItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TheAbyss.MOD_ID);

    public static final ResourceKey<EquipmentAsset> DEEP_DIVER_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(TheAbyss.MOD_ID, "deep_diver")
    );

    private static final ArmorMaterial DEEP_DIVER_MATERIAL = new ArmorMaterial(
        28,
        Util.make(new EnumMap<>(ArmorType.class), defense -> {
            defense.put(ArmorType.HELMET, 3);
            defense.put(ArmorType.CHESTPLATE, 6);
            defense.put(ArmorType.LEGGINGS, 5);
            defense.put(ArmorType.BOOTS, 2);
            defense.put(ArmorType.BODY, 0);
        }),
        14,
        SoundEvents.ARMOR_EQUIP_IRON,
        1.0F,
        0.05F,
        ItemTags.REPAIRS_IRON_ARMOR,
        DEEP_DIVER_ASSET
    );

    public static final DeferredItem<Item> DEEP_DIVER_HELMET = ITEMS.registerItem(
        "deep_diver_helmet", props -> new Item(props.humanoidArmor(DEEP_DIVER_MATERIAL, ArmorType.HELMET))
    );
    public static final DeferredItem<Item> DEEP_DIVER_CHESTPLATE = ITEMS.registerItem(
        "deep_diver_chestplate", props -> new Item(props.humanoidArmor(DEEP_DIVER_MATERIAL, ArmorType.CHESTPLATE))
    );
    public static final DeferredItem<Item> DEEP_DIVER_LEGGINGS = ITEMS.registerItem(
        "deep_diver_leggings", props -> new Item(props.humanoidArmor(DEEP_DIVER_MATERIAL, ArmorType.LEGGINGS))
    );
    public static final DeferredItem<Item> DEEP_DIVER_BOOTS = ITEMS.registerItem(
        "deep_diver_boots", props -> new Item(props.humanoidArmor(DEEP_DIVER_MATERIAL, ArmorType.BOOTS))
    );

    private AbyssItems() { }
}
