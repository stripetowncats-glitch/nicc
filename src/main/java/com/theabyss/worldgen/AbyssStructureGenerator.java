package com.theabyss.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Player-proximity structure placement. Structures are generated once, only after
 * their chunks are loaded, and sit on the local seabed in the deep-ocean dimension.
 */
public final class AbyssStructureGenerator {
    private record Site(int x, int z, int radius, String name, int variant) { }

    private static final Site[] SITES = {
        new Site(790, 970, 8, "Survey Outpost 04", 0),
        new Site(1180, 760, 10, "Pelagic Research Station", 1),
        new Site(1390, 1110, 11, "Trench Observation Laboratory", 2),
        new Site(1010, 1470, 12, "Project THALASSA Archive", 3),
        new Site(1600, 1570, 10, "Leviathan Containment Annex", 4)
    };

    public static void generateNearby(ServerLevel level, BlockPos playerPos) {
        for (Site site : SITES) {
            long dx = (long) playerPos.getX() - site.x();
            long dz = (long) playerPos.getZ() - site.z();
            if (dx * dx + dz * dz > 150L * 150L) continue;

            // Avoid forcing distant chunks to load just to check a possible site.
            if (!level.hasChunkAt(new BlockPos(site.x(), playerPos.getY(), site.z()))) continue;
            int floorY = level.getHeight(Heightmap.Types.OCEAN_FLOOR, site.x(), site.z());
            // Only build on the deep seabed, not in the upper water layers.
            if (floorY > -165 || floorY < level.getMinY() + 12) continue;

            BlockPos marker = new BlockPos(site.x(), floorY - 1, site.z());
            if (!level.hasChunkAt(marker)) continue;
            if (level.getBlockState(marker).is(Blocks.BEDROCK)) continue;

            int half = site.radius();
            if (!level.hasChunkAt(new BlockPos(site.x() - half - 2, floorY + 9, site.z() - half - 2))
                || !level.hasChunkAt(new BlockPos(site.x() + half + 6, floorY + 9, site.z() + half + 2))) {
                continue;
            }

            buildStation(level, site, floorY);
            level.setBlock(marker, Blocks.BEDROCK.defaultBlockState(), 3); // hidden one-time generation marker
        }
    }

    private static void buildStation(ServerLevel level, Site site, int floorY) {
        int cx = site.x();
        int cz = site.z();
        int half = site.radius();
        int width = half * 2 + 1;
        int height = site.variant() == 0 ? 6 : 8;
        int roofY = floorY + height;

        BlockState floor = site.variant() == 4 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
            : Blocks.PRISMARINE_BRICKS.defaultBlockState();
        BlockState wall = site.variant() == 4 ? Blocks.DARK_PRISMARINE.defaultBlockState()
            : Blocks.PRISMARINE.defaultBlockState();
        BlockState window = Blocks.TINTED_GLASS.defaultBlockState();
        BlockState light = Blocks.SEA_LANTERN.defaultBlockState();

        // A solid foundation and an air-filled, sealed interior.
        for (int x = -half; x <= half; x++) {
            for (int z = -half; z <= half; z++) {
                level.setBlock(new BlockPos(cx + x, floorY, cz + z), floor, 3);
                boolean edge = Math.abs(x) == half || Math.abs(z) == half;
                for (int y = floorY + 1; y < roofY; y++) {
                    BlockPos pos = new BlockPos(cx + x, y, cz + z);
                    if (edge) {
                        boolean windowBand = y == floorY + 3 || y == floorY + 4;
                        boolean windowSide = (Math.abs(x) == half && Math.abs(z) <= half - 3)
                            || (Math.abs(z) == half && Math.abs(x) <= half - 3);
                        level.setBlock(pos, windowBand && windowSide ? window : wall, 3);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
                if (x == -half || x == half || z == -half || z == half) {
                    level.setBlock(new BlockPos(cx + x, roofY, cz + z), wall, 3);
                } else if ((Math.abs(x) % 5 == 0) && (Math.abs(z) % 5 == 0)) {
                    level.setBlock(new BlockPos(cx + x, roofY, cz + z), light, 3);
                } else {
                    level.setBlock(new BlockPos(cx + x, roofY, cz + z), floor, 3);
                }
            }
        }

        // Reinforced corner supports and a lit central instrument table.
        for (int x : new int[]{-half, half}) {
            for (int z : new int[]{-half, half}) {
                for (int y = floorY + 1; y <= roofY; y++) {
                    level.setBlock(new BlockPos(cx + x, y, cz + z), wall, 3);
                }
            }
        }
        level.setBlock(new BlockPos(cx, floorY + 1, cz), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx - 1, floorY + 1, cz), light, 3);
        level.setBlock(new BlockPos(cx + 1, floorY + 1, cz), light, 3);

        // Two-block iron pressure door and short reinforced access collar.
        int doorZ = cz + half;
        BlockState doorBottom = Blocks.IRON_DOOR.defaultBlockState()
            .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
            .setValue(DoorBlock.FACING, Direction.SOUTH);
        BlockState doorTop = doorBottom.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
        level.setBlock(new BlockPos(cx, floorY + 1, doorZ), doorBottom, 3);
        level.setBlock(new BlockPos(cx, floorY + 2, doorZ), doorTop, 3);
        for (int z = doorZ + 1; z <= doorZ + 4; z++) {
            level.setBlock(new BlockPos(cx - 1, floorY + 1, z), window, 3);
            level.setBlock(new BlockPos(cx + 1, floorY + 1, z), window, 3);
            level.setBlock(new BlockPos(cx - 1, floorY + 2, z), window, 3);
            level.setBlock(new BlockPos(cx + 1, floorY + 2, z), window, 3);
            level.setBlock(new BlockPos(cx, floorY, z), floor, 3);
            level.setBlock(new BlockPos(cx, floorY + 3, z), floor, 3);
        }

        // Different stations contain different research notes and discoveries.
        switch (site.variant()) {
            case 0 -> {
                placeBook(level, new BlockPos(cx - 2, floorY + 1, cz - 2),
                    "Survey Log 04", "M. Kessler", List.of(
                        "Day 6. The upper water is full of harmless drifters. They circle the station windows and seem to study the people inside.",
                        "We have marked the seabed with blue lights. The rays follow them at night, but never approach the surface lamps.",
                        "A low vibration comes from the south trench. It is too slow to be a machine."
                    ));
            }
            case 1 -> {
                placeBook(level, new BlockPos(cx - 3, floorY + 1, cz - 3),
                    "Pelagic Field Notes", "Dr. Elara Voss", List.of(
                        "The Lantern Rays are not predators. They hover at the edge of the light and turn as one when a diver moves.",
                        "Their glow is strongest near mineral vents. We think the lights are a form of communication, not a lure.",
                        "Do not mistake curiosity for aggression. The ocean has many ways to watch us without harming us."
                    ));
                placeBook(level, new BlockPos(cx + 3, floorY + 1, cz - 3),
                    "Pressure Suit Notes", "Chief Engineer Rami", List.of(
                        "Copper seals corrode less quickly when paired with treated leather. Keep spare gaskets in the chest by the airlock.",
                        "The helmet glass needs two layers. A single pane cracked during the descent test.",
                        "The complete suit maintains a breathing reserve and makes swimming in heavy water much easier."
                    ));
            }
            case 2 -> {
                placeBook(level, new BlockPos(cx - 4, floorY + 1, cz - 3),
                    "Trench Watch Report", "Observer N. Imani", List.of(
                        "The Stalkers patrol the deeper ridges. They approach the observation glass, turn their faces toward us, and then drift away.",
                        "No attack has been recorded. They appear to defend a boundary, not hunt every creature that crosses it.",
                        "At the bottom of the trench the water becomes almost completely dark. Our lights reach only a short distance."
                    ));
                placeBook(level, new BlockPos(cx + 4, floorY + 1, cz - 3),
                    "Acoustic Record 17", "A. Chen", List.of(
                        "Three knocks. A pause. Then a sound like stone sliding across stone.",
                        "The sound returned from below us, though the floor map shows no cave beneath the station.",
                        "The signal stopped whenever we powered down the outer lights. Something is listening for the lamps."
                    ));
            }
            case 3 -> {
                placeBook(level, new BlockPos(cx - 5, floorY + 1, cz - 4),
                    "Project THALASSA", "Director S. Vale", List.of(
                        "Our mission was to catalogue the abyss, not to wake it. The first surveys found a migration route that runs through the deepest basin.",
                        "The large shape recorded below the southern shelf is not a school of fish. It moves alone and changes direction when it hears the engines.",
                        "All personnel are ordered to remain above the final pressure marker. No expedition is to approach the giant below."
                    ));
                placeBook(level, new BlockPos(cx + 5, floorY + 1, cz - 4),
                    "Last Transmission", "Dr. Elara Voss", List.of(
                        "The Leviathan ignored the lights. It ignored the drone. It ignored the flare we dropped into the trench.",
                        "It watched the airlock for almost an hour. Then the sonar went silent, and every Lantern Ray fled upward.",
                        "If you find this archive, do not follow the sound. Keep your suit sealed, stay above the lowest shelf, and leave the trench alone."
                    ));
            }
            case 4 -> {
                placeBook(level, new BlockPos(cx - 3, floorY + 1, cz - 3),
                    "Containment Protocol", "Abyss Research Authority", List.of(
                        "WARNING: This annex was abandoned after repeated pressure failures. The specimen was never contained; the walls were built only to observe it.",
                        "The Leviathan does not pursue divers in the upper ocean. Every confirmed strike occurred after a diver crossed the deepest pressure line and came too close.",
                        "Do not open the outer shutters. Do not use sonar. Do not mistake silence for an empty trench."
                    ));
                placeBook(level, new BlockPos(cx + 3, floorY + 1, cz - 3),
                    "Anatomy of a Giant", "Dr. Ilya Moroz", List.of(
                        "Its shadow spans the full observation window. The body is larger than any creature in the known ocean.",
                        "The eyes turn toward movement long before the body follows. The creature appears to remember divers that retreat.",
                        "The lower ocean is its territory. We are visitors, and the warning signs should have been enough."
                    ));
            }
            default -> { }
        }

        // A few visible props make each laboratory feel occupied and abandoned.
        level.setBlock(new BlockPos(cx - 2, floorY + 1, cz + 2), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 2, floorY + 1, cz + 2), Blocks.COPPER_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx, floorY + 3, cz - half + 1), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx, floorY + 2, cz - half + 1), Blocks.LEVER.defaultBlockState(), 3);
    }

    private static void placeBook(ServerLevel level, BlockPos pos, String title, String author, List<String> pages) {
        BlockState lecternState = Blocks.LECTERN.defaultBlockState();
        level.setBlock(pos, lecternState, 3);
        if (level.getBlockEntity(pos) instanceof LecternBlockEntity lectern) {
            List<Filterable<Component>> bookPages = pages.stream()
                .map(page -> Filterable.<Component>passThrough(Component.literal(page)))
                .toList();
            ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
            book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough(title), author, 0, bookPages, true
            ));
            lectern.setBook(book);
            lectern.setChanged();
            level.sendBlockUpdated(pos, lecternState, lecternState, 3);
        }
    }

    private AbyssStructureGenerator() { }
}
