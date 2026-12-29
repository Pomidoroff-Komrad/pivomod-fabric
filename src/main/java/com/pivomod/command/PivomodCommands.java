package com.pivomod.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.pivomod.registry.ModBlocks;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.Locale;

/**
 * Mod commands: {@code /pivomod locate barley|hops|juniper|crop|orange} reports the nearest wild
 * barley, wild hops, juniper bush, barley crop or orange tree leaves in the loaded chunks around
 * the player (useful when hunting for plants to complete the tutorial or a replay). Vanilla
 * {@code /locate} only knows structures and biomes, so this fills the gap for mod blocks.
 */
public final class PivomodCommands {
    /** Chunk radius around the player: 24 chunks = 384 blocks. */
    private static final int CHUNK_RADIUS = 24;

    private PivomodCommands() {
    }

    public static void onRegisterCommands(com.mojang.brigadier.CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("pivomod")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("locate")
                        .then(Commands.argument("what", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    builder.suggest("barley");
                                    builder.suggest("hops");
                                    builder.suggest("juniper");
                                    builder.suggest("crop");
                                    builder.suggest("orange");
                                    return builder.buildFuture();
                                })
                                .executes(PivomodCommands::locate))));
    }

    private static int locate(CommandContext<CommandSourceStack> context) {
        String raw = StringArgumentType.getString(context, "what").toLowerCase(Locale.ROOT);
        String key;
        Block target;
        switch (raw) {
            case "barley", "wild_barley" -> {
                key = "barley";
                target = ModBlocks.WILD_BARLEY;
            }
            case "hops", "wild_hops" -> {
                key = "hops";
                target = ModBlocks.WILD_HOPS;
            }
            case "juniper", "juniper_bush" -> {
                key = "juniper";
                target = ModBlocks.JUNIPER_BUSH;
            }
            case "crop", "barley_crop" -> {
                key = "crop";
                target = ModBlocks.BARLEY_CROP;
            }
            case "orange", "orange_tree", "orange_leaves" -> {
                key = "orange";
                target = ModBlocks.ORANGE_LEAVES;
            }
            default -> {
                context.getSource().sendFailure(Component.translatable("command.pivomod.locate.unknown", raw));
                return 0;
            }
        }
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        BlockPos origin = BlockPos.containing(source.getPosition());
        BlockPos best = null;
        long bestDist = Long.MAX_VALUE;
        int pcx = origin.getX() >> 4;
        int pcz = origin.getZ() >> 4;
        for (int cx = pcx - CHUNK_RADIUS; cx <= pcx + CHUNK_RADIUS; cx++) {
            for (int cz = pcz - CHUNK_RADIUS; cz <= pcz + CHUNK_RADIUS; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                // Skip a chunk if even its nearest block is farther than the best match so far.
                int chunkMinX = cx << 4;
                int chunkMinZ = cz << 4;
                long cdx = origin.getX() - Math.max(chunkMinX, Math.min(origin.getX(), chunkMinX + 15));
                long cdz = origin.getZ() - Math.max(chunkMinZ, Math.min(origin.getZ(), chunkMinZ + 15));
                if (best != null && cdx * cdx + cdz * cdz >= bestDist) {
                    continue;
                }
                LevelChunkSection[] sections = chunk.getSections();
                int minSection = level.getMinSection();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section == null || section.hasOnlyAir() || !section.maybeHas(state -> state.is(target))) {
                        continue;
                    }
                    int baseY = (minSection + i) << 4;
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                if (!section.getBlockState(x, y, z).is(target)) {
                                    continue;
                                }
                                int wx = chunkMinX + x;
                                int wy = baseY + y;
                                int wz = chunkMinZ + z;
                                long dx = wx - origin.getX();
                                long dy = wy - origin.getY();
                                long dz = wz - origin.getZ();
                                long dist = dx * dx + dy * dy + dz * dz;
                                if (dist < bestDist) {
                                    bestDist = dist;
                                    best = new BlockPos(wx, wy, wz);
                                }
                            }
                        }
                    }
                }
            }
        }
        if (best == null) {
            source.sendFailure(Component.translatable("command.pivomod.locate.not_found"));
            return 0;
        }
        final BlockPos found = best;
        final String nameKey = "command.pivomod.locate.name." + key;
        long distanceSquared = bestDist;
        source.sendSuccess(() -> Component.translatable("command.pivomod.locate.found",
                Component.translatable(nameKey), found.getX(), found.getY(), found.getZ(),
                (int) Math.round(Math.sqrt((double) distanceSquared))), false);
        return 1;
    }
}
