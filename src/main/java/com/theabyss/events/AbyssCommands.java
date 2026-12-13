package com.theabyss.events;

import com.theabyss.TheAbyss;
import com.theabyss.world.AbyssDimensions;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = TheAbyss.MOD_ID)
public final class AbyssCommands {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("abyss")
            .then(Commands.literal("enter").executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                ServerLevel abyss = context.getSource().getServer().getLevel(AbyssDimensions.DEEP_OCEAN);
                if (abyss == null) return 0;
                player.teleportTo(abyss, 1000.5D, 61.0D, 1000.5D,
                    java.util.Set.of(), player.getYRot(), player.getXRot(), false);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("You descend into the Abyss."), false);
                return 1;
            }))
            .then(Commands.literal("return").executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                ServerLevel overworld = context.getSource().getServer().getLevel(Level.OVERWORLD);
                if (overworld == null) return 0;
                int surfaceY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 1008, 1000);
                player.teleportTo(overworld, 1008.5D, surfaceY + 1.0D, 1000.5D,
                    java.util.Set.of(), player.getYRot(), player.getXRot(), false);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("You return to the Overworld."), false);
                return 1;
            })));
    }

    private AbyssCommands() { }
}
