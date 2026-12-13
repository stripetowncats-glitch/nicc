package com.theabyss;

import com.theabyss.entity.AbyssEntities;
import com.theabyss.item.AbyssItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(TheAbyss.MOD_ID)
public final class TheAbyss {
    public static final String MOD_ID = "theabyss";

    public TheAbyss(IEventBus modEventBus) {
        AbyssEntities.ENTITY_TYPES.register(modEventBus);
        AbyssItems.ITEMS.register(modEventBus);
        modEventBus.addListener(AbyssEntities::createAttributes);
    }
}
