package com.theabyss.events;

import com.theabyss.TheAbyss;
import com.theabyss.entity.AbyssDrifter;
import com.theabyss.entity.AbyssEntities;
import com.theabyss.entity.AbyssLantern;
import com.theabyss.entity.AbyssLeviathan;
import com.theabyss.entity.AbyssStalker;
import com.theabyss.item.AbyssItems;
import com.theabyss.worldgen.AbyssStructureGenerator;
import com.theabyss.world.AbyssDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

@EventBusSubscriber(modid = TheAbyss.MOD_ID)
public final class AbyssWorldEvents {
    private static final double PORTAL_X = 1000.5D;
    private static final double PORTAL_Z = 1000.5D;
    private static final int SPAWN_INTERVAL = 240;

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!level.dimension().equals(AbyssDimensions.DEEP_OCEAN)) {
            return;
        }

        // A 5,000 x 5,000 block playable ocean, centered on the requested coordinates.
        level.getWorldBorder().setCenter(1000.0D, 1000.0D);
        level.getWorldBorder().setSize(5000.0D);
        level.getWorldBorder().setDamagePerBlock(0.0D);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
            || !(player.level() instanceof ServerLevel currentLevel)) {
            return;
        }

        // The complete Deep Diver set provides a breathing reserve and stronger swim control
        // in any underwater area. Darkness is intentionally not removed by the suit.
        if (player.isInWater() && hasFullDivingSuit(player) && player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 260, 0, true, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100, 0, true, false, false));
        }

        // Crossing the requested Overworld coordinates takes the player to the ocean surface.
        if (player.level().dimension().equals(Level.OVERWORLD)
            && player.getY() > 30.0D
            && Math.abs(player.getX() - PORTAL_X) <= 3.0D
            && Math.abs(player.getZ() - PORTAL_Z) <= 3.0D) {
            ServerLevel abyss = currentLevel.getServer().getLevel(AbyssDimensions.DEEP_OCEAN);
            if (abyss != null) {
                player.teleportTo(abyss, PORTAL_X, 61.0D, PORTAL_Z,
                    java.util.Set.of(), player.getYRot(), player.getXRot(), false);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "The sunlight disappears above you. Welcome to the Abyss."), true);
            }
            return;
        }

        if (!player.level().dimension().equals(AbyssDimensions.DEEP_OCEAN)) {
            return;
        }

        int y = player.blockPosition().getY();
        if (y < -90 && player.tickCount % 35 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 55, 0, true, false, false));
        }
        if (y < -210 && player.tickCount % 75 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 95, 0, true, false, false));
        }

        if (player.tickCount % 100 == 0) {
            AbyssStructureGenerator.generateNearby(currentLevel, player.blockPosition());
        }
        if (player.tickCount % SPAWN_INTERVAL == 0) {
            spawnDepthCreatures(player, currentLevel);
        }
    }

    private static boolean hasFullDivingSuit(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(AbyssItems.DEEP_DIVER_HELMET.get())
            && player.getItemBySlot(EquipmentSlot.CHEST).is(AbyssItems.DEEP_DIVER_CHESTPLATE.get())
            && player.getItemBySlot(EquipmentSlot.LEGS).is(AbyssItems.DEEP_DIVER_LEGGINGS.get())
            && player.getItemBySlot(EquipmentSlot.FEET).is(AbyssItems.DEEP_DIVER_BOOTS.get());
    }

    private static void spawnDepthCreatures(ServerPlayer player, ServerLevel level) {
        AABB nearbyArea = player.getBoundingBox().inflate(56.0D, 38.0D, 56.0D);
        List<Mob> nearby = level.getEntitiesOfClass(Mob.class, nearbyArea,
            mob -> mob instanceof AbyssDrifter
                || mob instanceof AbyssLantern
                || mob instanceof AbyssStalker
                || mob instanceof AbyssLeviathan);

        if (nearby.size() >= 10) {
            return;
        }

        int y = player.blockPosition().getY();
        int attempts = 12;
        while (attempts-- > 0) {
            int horizontalRange = y <= -240 ? 30 : 22;
            int dx = level.getRandom().nextInt(horizontalRange * 2 + 1) - horizontalRange;
            int dz = level.getRandom().nextInt(horizontalRange * 2 + 1) - horizontalRange;
            int dy = level.getRandom().nextInt(17) - 8;
            int spawnY = Math.max(-312, Math.min(55, y + dy));
            BlockPos pos = BlockPos.containing(player.getX() + dx, spawnY, player.getZ() + dz);

            if (!level.getFluidState(pos).is(FluidTags.WATER)
                || !level.getFluidState(pos.above()).is(FluidTags.WATER)) {
                continue;
            }

            if (y > -80) {
                spawnDrifter(level, pos);
            } else if (y > -160) {
                if (level.getRandom().nextBoolean()) spawnDrifter(level, pos);
                else spawnLantern(level, pos);
            } else if (y > -240) {
                if (level.getRandom().nextInt(4) == 0) spawnLantern(level, pos);
                else spawnStalker(level, pos);
            } else {
                boolean hasLeviathan = nearby.stream().anyMatch(mob -> mob instanceof AbyssLeviathan);
                if (!hasLeviathan && level.getRandom().nextInt(3) == 0) {
                    spawnLeviathan(level, pos);
                } else if (level.getRandom().nextBoolean()) {
                    spawnStalker(level, pos);
                } else {
                    spawnLantern(level, pos);
                }
            }
            return;
        }
    }

    private static void spawnDrifter(ServerLevel level, BlockPos pos) {
        AbyssDrifter mob = AbyssEntities.DRIFTER.get().create(level, EntitySpawnReason.EVENT);
        if (mob != null) addMob(level, mob, pos);
    }

    private static void spawnLantern(ServerLevel level, BlockPos pos) {
        AbyssLantern mob = AbyssEntities.LANTERN.get().create(level, EntitySpawnReason.EVENT);
        if (mob != null) addMob(level, mob, pos);
    }

    private static void spawnStalker(ServerLevel level, BlockPos pos) {
        AbyssStalker mob = AbyssEntities.STALKER.get().create(level, EntitySpawnReason.EVENT);
        if (mob != null) addMob(level, mob, pos);
    }

    private static void spawnLeviathan(ServerLevel level, BlockPos pos) {
        AbyssLeviathan mob = AbyssEntities.LEVIATHAN.get().create(level, EntitySpawnReason.EVENT);
        if (mob != null) addMob(level, mob, pos);
    }

    private static void addMob(ServerLevel level, Mob mob, BlockPos pos) {
        mob.snapTo(pos.getX() + 0.5D, pos.getY() + 0.25D, pos.getZ() + 0.5D,
            level.getRandom().nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(mob);
    }

    private AbyssWorldEvents() { }
}
