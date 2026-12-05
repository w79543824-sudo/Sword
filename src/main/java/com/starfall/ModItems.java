package com.starfall;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, StarfallMod.MODID);

    public static final RegistryObject<Item> STARFALL = ITEMS.register("starfall",
            () -> new StarfallItem(new Item.Properties()
                    .stacksTo(1).fireResistant().rarity(Rarity.EPIC)));
}
