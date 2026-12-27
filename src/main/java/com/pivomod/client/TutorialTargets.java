package com.pivomod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pivomod.registry.ModBlocks;
import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Picks the blocks the player should walk up to for the current tutorial step (the nearest
 * machine, crafting table or wild plant / crop) and draws a pulsing outline around them, so
 * the HUD "where" line and the book always point at something visible in the world.
 */
public final class TutorialTargets {
    private static final int RESCAN_TICKS = 15;
    private static final int MACHINE_RADIUS_XZ = 16;
    private static final int MACHINE_RADIUS_Y = 8;
    private static final int PLANT_RADIUS_XZ = 12;
    private static final int PLANT_RADIUS_Y = 6;
    private static final int MAX_MACHINES = 2;
    private static final int MAX_PLANTS = 4;

    private static final List<BlockPos> TARGETS = new ArrayList<>();
    private static final List<BlockPos> SCRATCH = new ArrayList<>();
    private static int cooldown;
    private static int lastMask = -1;
    private static BlockPos lastScanPos;

    private TutorialTargets() {
    }

    /** Blocks currently highlighted in the world (empty when the step needs no target). */
    public static List<BlockPos> targets() {
        return TARGETS;
    }

    /** Block the active step asks the player to approach, or {@code null}. */
    public static Block targetFor(String stepId) {
        return switch (stepId) {
            case "find_barley" -> ModBlocks.WILD_BARLEY;
            case "find_hops" -> ModBlocks.WILD_HOPS;
            case "grow_barley" -> ModBlocks.BARLEY_CROP;
            case "make_malt" -> ModBlocks.MALTHOUSE;
            case "crush_malt" -> ModBlocks.MILL;
            case "make_wort" -> ModBlocks.MASH_TUN;
            case "boil_wort" -> ModBlocks.KETTLE;
            case "make_yeast" -> Blocks.CRAFTING_TABLE;
            case "ferment_beer" -> ModBlocks.FERMENTER;
            case "bottle_beer" -> ModBlocks.BOTTLING_TABLE;
            default -> null;
        };
    }

    /** True for wild plants and crops: small cross-shaped blocks outlined by their own shape. */
    public static boolean isPlant(Block block) {
        return block == ModBlocks.WILD_BARLEY || block == ModBlocks.WILD_HOPS
                || block == ModBlocks.BARLEY_CROP;
    }

    /** Rescans nearby blocks a few times per second (and immediately when the step changes). */
    public static void tick(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.level == null) {
            TARGETS.clear();
            lastMask = -1;
            lastScanPos = null;
            cooldown = 0;
            return;
        }
        int mask = ClientTutorial.mask();
        BlockPos playerPos = minecraft.player.blockPosition();
        boolean stepChanged = mask != lastMask;
        boolean moved = lastScanPos == null || !lastScanPos.closerThan(playerPos, 2.0);
        if (!stepChanged && cooldown > 0) {
            cooldown--;
            return;
        }
        cooldown = RESCAN_TICKS;
        lastMask = mask;
        lastScanPos = playerPos;
        rescan(minecraft.level, playerPos, mask);
    }

    private static void rescan(Level level, BlockPos center, int mask) {
        TARGETS.clear();
        if (ClientTutorial.hidden()) {
            return;
        }
        TutorialSteps.Step step = TutorialSteps.active(mask);
        if (step == null) {
            return;
        }
        Block target = targetFor(step.id());
        if (target == null) {
            return;
        }
        boolean plant = isPlant(target);
        int rx = plant ? PLANT_RADIUS_XZ : MACHINE_RADIUS_XZ;
        int ry = plant ? PLANT_RADIUS_Y : MACHINE_RADIUS_Y;
        int max = plant ? MAX_PLANTS : MAX_MACHINES;
        SCRATCH.clear();
        BlockPos min = center.offset(-rx, -ry, -rx);
        BlockPos maxPos = center.offset(rx, ry, rx);
        for (BlockPos pos : BlockPos.betweenClosed(min, maxPos)) {
            if (level.getBlockState(pos).is(target)) {
                SCRATCH.add(pos.immutable());
            }
        }
        SCRATCH.sort(Comparator.comparingDouble(pos -> pos.distSqr(center)));
        for (int i = 0; i < SCRATCH.size() && i < max; i++) {
            TARGETS.add(SCRATCH.get(i));
        }
    }

    /** Draws pulsing outlines around the current targets (called from the level render stage event). */
    public static void render(Minecraft minecraft, PoseStack poseStack, Vec3 cameraPos) {
        if (TARGETS.isEmpty() || minecraft.level == null) {
            return;
        }
        float pulse = 0.55F + 0.35F * (float) Math.sin(System.currentTimeMillis() / 170.0);
        MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
        poseStack.pushPose();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        for (BlockPos pos : TARGETS) {
            BlockState state = minecraft.level.getBlockState(pos);
            AABB box;
            if (isPlant(state.getBlock())) {
                AABB shape = state.getShape(minecraft.level, pos).bounds();
                box = shape.getXsize() > 0.0 ? shape.inflate(0.06).move(pos) : new AABB(pos).inflate(0.05);
            } else {
                box = new AABB(pos).inflate(0.025, 0.02, 0.025);
            }
            VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
            LevelRenderer.renderLineBox(poseStack, consumer, box, 1.0F, 0.82F, 0.28F, pulse);
        }
        buffer.endBatch(RenderType.lines());
        poseStack.popPose();
    }
}
