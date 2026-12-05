package com.starfall;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(StarfallMod.MODID)
public class StarfallMod {
    public static final String MODID = "starfall";

    public StarfallMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        bus.addListener(this::addCreative);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.STARFALL.get().getDefaultInstance());
        }
    }

    /** Anvils (vanilla and modded anvil-style menus using this event) can't touch the sword. */
    @SubscribeEvent
    public void onAnvil(AnvilUpdateEvent event) {
        if (event.getLeft().getItem() instanceof StarfallItem
                || event.getRight().getItem() instanceof StarfallItem) {
            event.setCanceled(true);
        }
    }

    /**
     * Melee hit with the sword: a lightning bolt lands on the struck mob only (visual bolt +
     * thunder; the sword's own damage does the hurting, so nothing around it is touched).
     * Works for every living mob, vanilla or modded, including sweep-attack targets.
     */
    @SubscribeEvent
    public void onSwordHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (event.getSource().getDirectEntity() != player) return;      // melee only
        if (!(player.getMainHandItem().getItem() instanceof StarfallItem)) return;
        if (target == player || target instanceof Player) return;       // mobs only

        ServerLevel level = player.serverLevel();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(target.getX(), target.getY(), target.getZ());
        bolt.setVisualOnly(true); // flash + thunder on the target only; no area damage or fire
        level.addFreshEntity(bolt);
    }
}
