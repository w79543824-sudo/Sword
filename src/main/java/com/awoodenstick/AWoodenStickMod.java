package com.awoodenstick;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AWoodenStickMod.MODID)
public class AWoodenStickMod {
    public static final String MODID = "awoodenstick";

    public AWoodenStickMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        bus.addListener(this::addCreative);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.A_WOODEN_STICK.get().getDefaultInstance());
        }
    }

    /** Anvils (vanilla and modded anvil-style menus using this event) can't touch the sword. */
    @SubscribeEvent
    public void onAnvil(AnvilUpdateEvent event) {
        if (event.getLeft().getItem() instanceof WoodenStickItem
                || event.getRight().getItem() instanceof WoodenStickItem) {
            event.setCanceled(true);
        }
    }

    /**
     * Lightning from the sword hurts mobs for real, but never destroys dropped
     * items or XP orbs, and never hits the player who swung it.
     */
    @SubscribeEvent
    public void onLightning(EntityStruckByLightningEvent event) {
        LightningBolt bolt = event.getLightning();
        if (bolt.getCause() == null) return; // natural / other lightning: untouched
        if (event.getEntity() instanceof ItemEntity
                || event.getEntity() instanceof ExperienceOrb
                || event.getEntity() == bolt.getCause()) {
            event.setCanceled(true);
        }
    }

    /**
     * Melee hit with the sword: strike the target with real lightning, on top of it,
     * before the damage lands (so the mob is still alive and standing in the bolt).
     * Works for every living mob, vanilla or modded, including sweep-attack targets.
     */
    @SubscribeEvent
    public void onSwordHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (event.getSource().getDirectEntity() != player) return;      // melee only
        if (!(player.getMainHandItem().getItem() instanceof WoodenStickItem)) return;
        if (target == player || target instanceof Player) return;       // mobs only

        ServerLevel level = player.serverLevel();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(target.getX(), target.getY(), target.getZ());
        bolt.setCause(player);
        level.addFreshEntity(bolt);
    }
}
