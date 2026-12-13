package com.theabyss.entity;

import com.theabyss.TheAbyss;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class AbyssEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(TheAbyss.MOD_ID);

    public static final Supplier<EntityType<AbyssDrifter>> DRIFTER = ENTITY_TYPES.registerEntityType(
        "abyss_drifter", AbyssDrifter::new, MobCategory.WATER_CREATURE,
        builder -> builder.sized(0.9F, 0.8F).clientTrackingRange(10).updateInterval(3)
    );

    public static final Supplier<EntityType<AbyssLantern>> LANTERN = ENTITY_TYPES.registerEntityType(
        "abyss_lantern", AbyssLantern::new, MobCategory.WATER_CREATURE,
        builder -> builder.sized(1.2F, 1.1F).clientTrackingRange(10).updateInterval(3)
    );

    public static final Supplier<EntityType<AbyssStalker>> STALKER = ENTITY_TYPES.registerEntityType(
        "trench_stalker", AbyssStalker::new, MobCategory.WATER_CREATURE,
        builder -> builder.sized(1.8F, 1.8F).clientTrackingRange(12).updateInterval(3)
    );

    public static final Supplier<EntityType<AbyssLeviathan>> LEVIATHAN = ENTITY_TYPES.registerEntityType(
        "abyss_leviathan", AbyssLeviathan::new, MobCategory.MONSTER,
        builder -> builder.sized(2.4F, 2.4F).clientTrackingRange(16).updateInterval(2)
    );

    public static void createAttributes(EntityAttributeCreationEvent event) {
        event.put(DRIFTER.get(), aquaticAttributes(12.0, 0.19, 0.9).build());
        event.put(LANTERN.get(), aquaticAttributes(28.0, 0.16, 1.35).build());
        event.put(STALKER.get(), aquaticAttributes(90.0, 0.14, 2.0).build());
        event.put(LEVIATHAN.get(), Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 420.0)
            .add(Attributes.MOVEMENT_SPEED, 0.12)
            .add(Attributes.FOLLOW_RANGE, 28.0)
            .add(Attributes.ATTACK_DAMAGE, 22.0)
            .add(Attributes.ATTACK_KNOCKBACK, 3.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0)
            .add(Attributes.SCALE, 4.0)
            .build());
    }

    private static AttributeSupplier.Builder aquaticAttributes(double health, double speed, double scale) {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, health)
            .add(Attributes.MOVEMENT_SPEED, speed)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.ATTACK_DAMAGE, 0.0)
            .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0)
            .add(Attributes.SCALE, scale);
    }

    private AbyssEntities() { }
}
