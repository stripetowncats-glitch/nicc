package com.theabyss.client;

import com.theabyss.TheAbyss;
import com.theabyss.entity.AbyssEntities;
import com.theabyss.entity.AbyssDrifter;
import com.theabyss.entity.AbyssLantern;
import net.minecraft.client.model.animal.squid.SquidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ElderGuardianRenderer;
import net.minecraft.client.renderer.entity.GlowSquidRenderer;
import net.minecraft.client.renderer.entity.GuardianRenderer;
import net.minecraft.client.renderer.entity.SquidRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = TheAbyss.MOD_ID, value = Dist.CLIENT)
public final class AbyssClientEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AbyssEntities.DRIFTER.get(), context -> new SquidRenderer<AbyssDrifter>(
            context,
            new SquidModel(context.bakeLayer(ModelLayers.SQUID)),
            new SquidModel(context.bakeLayer(ModelLayers.SQUID_BABY))
        ));
        event.registerEntityRenderer(AbyssEntities.LANTERN.get(), context -> new GlowSquidRenderer(
            context,
            new SquidModel(context.bakeLayer(ModelLayers.GLOW_SQUID)),
            new SquidModel(context.bakeLayer(ModelLayers.GLOW_SQUID_BABY))
        ));
        event.registerEntityRenderer(AbyssEntities.STALKER.get(), GuardianRenderer::new);
        event.registerEntityRenderer(AbyssEntities.LEVIATHAN.get(), ElderGuardianRenderer::new);
    }

    private AbyssClientEvents() { }
}
