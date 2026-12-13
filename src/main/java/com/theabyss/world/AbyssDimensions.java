package com.theabyss.world;

import com.theabyss.TheAbyss;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public final class AbyssDimensions {
    public static final ResourceKey<Level> DEEP_OCEAN = ResourceKey.create(
        Registries.DIMENSION,
        Identifier.fromNamespaceAndPath(TheAbyss.MOD_ID, "deep_ocean")
    );

    private AbyssDimensions() { }
}
