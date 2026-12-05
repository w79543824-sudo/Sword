package com.awoodenstick;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Dynamic light while the sword is held. Forge has no built-in dynamic lighting,
 * so a single invisible vanilla light block follows the player's head and is
 * removed again the moment the sword is put away. Works without any client mod.
 */
@Mod.EventBusSubscriber(modid = AWoodenStickMod.MODID)
public class HeldLight {

    private static final int LIGHT_LEVEL = 12;

    private record Spot(ResourceKey<Level> dim, BlockPos pos) {}

    private static final Map<UUID, Spot> SPOTS = new HashMap<>();

    private static boolean holdingStick(ServerPlayer p) {
        return p.getMainHandItem().getItem() instanceof WoodenStickItem
                || p.getOffhandItem().getItem() instanceof WoodenStickItem;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;

        if (!holdingStick(player) || !player.isAlive() || player.isSpectator()) {
            clear(player.getServer(), player.getUUID());
            return;
        }

        ServerLevel level = player.serverLevel();
        BlockPos target = findSpot(level, player);
        Spot current = SPOTS.get(player.getUUID());

        if (target == null) {
            clear(player.getServer(), player.getUUID());
            return;
        }
        if (current != null && current.dim().equals(level.dimension()) && current.pos().equals(target)
                && level.getBlockState(target).is(Blocks.LIGHT)) {
            return; // already lit here
        }

        clear(player.getServer(), player.getUUID());
        place(level, target);
        SPOTS.put(player.getUUID(), new Spot(level.dimension(), target));
    }

    /** Head height first, then feet; only air or still water can host the light. */
    private static BlockPos findSpot(ServerLevel level, ServerPlayer player) {
        BlockPos head = player.blockPosition().above();
        if (canHost(level.getBlockState(head))) return head;
        BlockPos feet = player.blockPosition();
        if (canHost(level.getBlockState(feet))) return feet;
        return null;
    }

    private static boolean canHost(BlockState state) {
        return state.isAir() || state.is(Blocks.LIGHT)
                || (state.is(Blocks.WATER) && state.getFluidState().isSource());
    }

    private static void place(ServerLevel level, BlockPos pos) {
        boolean water = level.getBlockState(pos).is(Blocks.WATER);
        BlockState light = Blocks.LIGHT.defaultBlockState()
                .setValue(LightBlock.LEVEL, LIGHT_LEVEL)
                .setValue(LightBlock.WATERLOGGED, water);
        level.setBlock(pos, light, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void remove(MinecraftServer server, Spot spot) {
        ServerLevel level = server == null ? null : server.getLevel(spot.dim());
        if (level == null || !level.hasChunkAt(spot.pos())) return;
        BlockState state = level.getBlockState(spot.pos());
        if (!state.is(Blocks.LIGHT)) return;
        BlockState after = state.getValue(LightBlock.WATERLOGGED)
                ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        level.setBlock(spot.pos(), after, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void clear(MinecraftServer server, UUID id) {
        Spot old = SPOTS.remove(id);
        if (old != null) remove(server, old);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) clear(p.getServer(), p.getUUID());
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) clear(p.getServer(), p.getUUID());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) clear(p.getServer(), p.getUUID());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (Iterator<Map.Entry<UUID, Spot>> it = SPOTS.entrySet().iterator(); it.hasNext(); ) {
            remove(event.getServer(), it.next().getValue());
            it.remove();
        }
    }
}
