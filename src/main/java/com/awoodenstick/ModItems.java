package com.awoodenstick;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AWoodenStickMod.MODID);

    public static final RegistryObject<Item> A_WOODEN_STICK = ITEMS.register("a_wooden_stick",
            () -> new WoodenStickItem(new Item.Properties()
                    .stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
}
