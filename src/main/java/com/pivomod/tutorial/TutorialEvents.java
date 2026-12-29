package com.pivomod.tutorial;

import com.pivomod.Pivomod;
import com.pivomod.drink.AlcoholState;
import com.pivomod.network.TutorialProgressPayload;
import com.pivomod.registry.ModAttachments;
import com.pivomod.registry.ModBlocks;
import com.pivomod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;
import java.util.function.IntPredicate;

/**
 * Drives the "First Brew" quest (see {@link TutorialSteps}). The quest is strictly sequential:
 * only the current step is checked; when its condition holds, the next step becomes active at
 * once. Inventory checks run twice a second; placing a machine or drinking a beer advances the
 * quest immediately. Progress ({@code done}) and event flags ({@code flags}) live in the
 * {@code pivomod:tutorial} attachment and are pushed to the client with
 * {@link TutorialProgressPayload}.
 */
public final class TutorialEvents {
    private static final int NEARBY_RADIUS_XZ = 8;
    private static final int NEARBY_RADIUS_Y = 4;

    private TutorialEvents() {
    }

    // ------------------------------------------------------------------ events

    public static void onPlayerTick(ServerPlayer player) {
        TutorialState state = player.getAttachedOrCreate(ModAttachments.TUTORIAL);
        if (state.done == TutorialSteps.ALL) {
            return;
        }
        // Normal quest checks inventory twice a second; a replay watches every tick so that even
        // a freshly crafted / picked-up product used in the next machine is noticed in time.
        if (!state.replaying && player.tickCount % 10 != 0) {
            return;
        }
        if (advanceState(player, state)) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new TutorialProgressPayload(state.done, false));
        }
    }

    public static void onLogin(ServerPlayer player) {
        TutorialState state = player.getAttachedOrCreate(ModAttachments.TUTORIAL);
        boolean newBook = grantStarterBook(player, state);
        unlockCraftingRecipes(player);
        advanceState(player, state);
        // The first packet of a session is silent: the client just adopts the current state.
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new TutorialProgressPayload(state.done, true));
        if (newBook && !state.replaying) {
            player.displayClientMessage(Component.translatable("message.pivomod.tutorial.welcome").withStyle(ChatFormatting.GOLD), false);
            player.displayClientMessage(Component.translatable("message.pivomod.tutorial.welcome2").withStyle(ChatFormatting.GRAY), false);
        }
    }

    /**
     * Makes every regular Pivomod crafting recipe known to the player, so the crafting
     * table's recipe book shows them from the start (special component recipes are crafted
     * manually or from the brewer's book/JEI).
     */
    private static void unlockCraftingRecipes(ServerPlayer player) {
        if (player.server == null) {
            return;
        }
        var ids = player.server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(holder -> holder.id().getNamespace().equals(Pivomod.MOD_ID))
                .map(holder -> holder.id())
                .toList();
        if (!ids.isEmpty()) {
            player.awardRecipesByKey(ids);
        }
    }

    /**
     * Hands out the brewer's book once on the player's first appearance in a world.
     * A legacy player who already carries a book is only marked as having received it.
     *
     * @return true when a new book was placed into the player's inventory
     */
    public static boolean grantStarterBook(ServerPlayer player, TutorialState state) {
        if (state.bookGiven) {
            return false;
        }
        state.bookGiven = true;
        if (carriedItems(player).contains(ModItems.BREWERS_BOOK)) {
            return false;
        }
        player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.BREWERS_BOOK));
        return true;
    }

    /**
     * Restarts the completed quest for another run. Old supplies, previously placed machines
     * and an earlier drink no longer count: the replay only accepts fresh events of this run.
     */
    public static void restart(ServerPlayer player) {
        TutorialState state = player.getAttachedOrCreate(ModAttachments.TUTORIAL);
        if (state.done != TutorialSteps.ALL) {
            return;
        }
        state.done = 0;
        state.flags = 0;
        state.replaying = true;
        state.prevCounts = itemCounts(player);
        player.displayClientMessage(Component.translatable("message.pivomod.tutorial.restarted").withStyle(ChatFormatting.GOLD), false);
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new TutorialProgressPayload(0, false));
    }

    public static void onBlockBreak(ServerPlayer player, BlockState broken) {
        if (!broken.is(ModBlocks.BARLEY_CROP)) {
            return;
        }
        if (broken.hasProperty(CropBlock.AGE) && broken.getValue(CropBlock.AGE) < ((CropBlock) broken.getBlock()).getMaxAge()) {
            return;
        }
        TutorialState state = player.getAttachedOrCreate(ModAttachments.TUTORIAL);
        if (!state.replaying || state.done == TutorialSteps.ALL) {
            return;
        }
        state.flags |= TutorialSteps.GROW_BARLEY;
        if (advanceState(player, state)) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new TutorialProgressPayload(state.done, false));
        }
    }

    public static void onBlockPlaced(ServerPlayer player, BlockState placed) {
        int bit = placeBitFor(placed.getBlock());
        if (bit == 0) {
            return;
        }
        TutorialState state = player.getAttachedOrCreate(ModAttachments.TUTORIAL);
        state.flags |= bit;
        if (state.done != TutorialSteps.ALL && advanceState(player, state)) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new TutorialProgressPayload(state.done, false));
        }
    }

    /** Called by {@code DrinkHandler} when the player drinks a portion of beer. */
    public static void onDrink(ServerPlayer player) {
        TutorialState state = player.getAttachedOrCreate(ModAttachments.TUTORIAL);
        if ((state.flags & TutorialSteps.DRINK_BEER) != 0) {
            return;
        }
        state.flags |= TutorialSteps.DRINK_BEER;
        if (state.done != TutorialSteps.ALL && advanceState(player, state)) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new TutorialProgressPayload(state.done, false));
        }
    }

    // ------------------------------------------------------------------ state logic

    /** Advances the active step as far as the player's inventory, flags and surroundings allow. */
    private static boolean advanceState(ServerPlayer player, TutorialState state) {
        if (state.replaying) {
            int[] now = itemCounts(player);
            if (state.prevCounts == null) {
                state.prevCounts = now;
                return false;
            }
            state.flags |= acquiredFlags(state.prevCounts, now);
            state.prevCounts = now;
            int before = state.done;
            state.done = resolveReplay(state.done, state.flags);
            if (state.done == TutorialSteps.ALL) {
                state.replaying = false;
                state.prevCounts = null;
            }
            return state.done != before;
        }
        AlcoholState alcohol = player.getAttachedOrCreate(ModAttachments.ALCOHOL);
        if (alcohol.peakDose > 0.0) {
            // The player has already tasted beer before the quest reached its last step.
            state.flags |= TutorialSteps.DRINK_BEER;
        }
        int before = state.done;
        state.done = resolve(state.done, state.flags, carriedItems(player), bit -> machineNearby(player, bit));
        return state.done != before;
    }

    /**
     * Pure core of a replay run: a step is completed only by a fresh event of this run (its bit
     * in {@code flags}): a newly acquired product, a newly harvested barley crop, a machine
     * placed again or a fresh drink. Old stock and nearby machines from earlier runs are ignored.
     */
    public static int resolveReplay(int done, int flags) {
        int result = done;
        while (result != TutorialSteps.ALL) {
            TutorialSteps.Step step = TutorialSteps.active(result);
            if ((flags & step.bit()) == 0) {
                break;
            }
            result |= step.bit();
        }
        return result;
    }

    /** Flags for products whose total count in the inventory grew since the previous tick. */
    private static int acquiredFlags(int[] prev, int[] now) {
        int flags = 0;
        int[] bits = Acquisition.BITS;
        for (int i = 0; i < now.length; i++) {
            if (now[i] > prev[i]) {
                flags |= bits[i];
            }
        }
        return flags;
    }

    private static int[] itemCounts(ServerPlayer player) {
        Item[] tracked = Acquisition.ITEMS;
        int[] counts = new int[tracked.length];
        addCounts(player.getInventory().items, tracked, counts);
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty()) {
            for (int i = 0; i < tracked.length; i++) {
                if (offhand.is(tracked[i])) {
                    counts[i] += offhand.getCount();
                }
            }
        }
        return counts;
    }

    private static void addCounts(Iterable<ItemStack> stacks, Item[] tracked, int[] counts) {
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            for (int i = 0; i < tracked.length; i++) {
                if (stack.is(tracked[i])) {
                    counts[i] += stack.getCount();
                    break;
                }
            }
        }
    }

    /**
     * Pure core of the quest: starting from {@code done}, completes the active step while its
     * condition holds and moves on to the next one. {@code machineNearby} answers whether a
     * placed machine belonging to the given build step is close to the player.
     */
    public static int resolve(int done, int flags, Set<Item> items, IntPredicate machineNearby) {
        int result = done;
        while (result != TutorialSteps.ALL) {
            TutorialSteps.Step step = TutorialSteps.active(result);
            if (!satisfied(step, flags, items, machineNearby)) {
                break;
            }
            result |= step.bit();
        }
        return result;
    }

    private static boolean satisfied(TutorialSteps.Step step, int flags, Set<Item> items, IntPredicate machineNearby) {
        int bit = step.bit();
        if (bit == TutorialSteps.DRINK_BEER) {
            return (flags & TutorialSteps.DRINK_BEER) != 0;
        }
        if (TutorialSteps.isBuild(bit) && ((flags & bit) != 0 || machineNearby.test(bit))) {
            return true;
        }
        return holds(items, bit);
    }

    private static boolean holds(Set<Item> items, int bit) {
        Item[] proof = switch (bit) {
            case TutorialSteps.FIND_BARLEY -> Proof.SEEDS_OR_LATER;
            case TutorialSteps.FIND_HOPS -> Proof.HOPS_OR_LATER;
            case TutorialSteps.GROW_BARLEY -> Proof.BARLEY_OR_LATER;
            case TutorialSteps.BUILD_MALTHOUSE, TutorialSteps.MAKE_MALT -> Proof.MALT_OR_LATER;
            case TutorialSteps.BUILD_MILL, TutorialSteps.CRUSH_MALT -> Proof.CRUSHED_OR_LATER;
            case TutorialSteps.BUILD_MASH_TUN, TutorialSteps.MAKE_WORT -> Proof.WORT_OR_LATER;
            case TutorialSteps.BUILD_KETTLE, TutorialSteps.BOIL_WORT -> Proof.COOLED_OR_LATER;
            case TutorialSteps.BUILD_FERMENTER, TutorialSteps.FERMENT_BEER -> Proof.GREEN_OR_LATER;
            case TutorialSteps.MAKE_YEAST -> Proof.YEAST_OR_LATER;
            case TutorialSteps.BUILD_BOTTLING, TutorialSteps.BOTTLE_BEER -> Proof.BOTTLE_OR_LATER;
            default -> Proof.NONE;
        };
        for (Item item : proof) {
            if (items.contains(item)) {
                return true;
            }
        }
        return false;
    }

    /** Item types a player is carrying: main inventory, hotbar and the off hand. */
    public static Set<Item> carriedItems(ServerPlayer player) {
        Set<Item> items = new HashSet<>();
        collectItems(player.getInventory().items, items);
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty()) {
            items.add(offhand.getItem());
        }
        return items;
    }

    /** Pure helper for tests: the distinct item types of a list of stacks. */
    public static Set<Item> itemsOf(Iterable<ItemStack> stacks) {
        Set<Item> items = new HashSet<>();
        collectItems(stacks, items);
        return items;
    }

    private static void collectItems(Iterable<ItemStack> stacks, Set<Item> out) {
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                out.add(stack.getItem());
            }
        }
    }

    // ------------------------------------------------------------------ machines

    /** Bit of the build step for a placed machine block, or 0 for any other block. */
    public static int placeBitFor(Block block) {
        if (block == ModBlocks.MALTHOUSE) return TutorialSteps.BUILD_MALTHOUSE;
        if (block == ModBlocks.MILL) return TutorialSteps.BUILD_MILL;
        if (block == ModBlocks.MASH_TUN) return TutorialSteps.BUILD_MASH_TUN;
        if (block == ModBlocks.KETTLE) return TutorialSteps.BUILD_KETTLE;
        if (block == ModBlocks.FERMENTER) return TutorialSteps.BUILD_FERMENTER;
        if (block == ModBlocks.BOTTLING_TABLE) return TutorialSteps.BUILD_BOTTLING;
        return 0;
    }

    private static Block blockFor(int bit) {
        return switch (bit) {
            case TutorialSteps.BUILD_MALTHOUSE -> ModBlocks.MALTHOUSE;
            case TutorialSteps.BUILD_MILL -> ModBlocks.MILL;
            case TutorialSteps.BUILD_MASH_TUN -> ModBlocks.MASH_TUN;
            case TutorialSteps.BUILD_KETTLE -> ModBlocks.KETTLE;
            case TutorialSteps.BUILD_FERMENTER -> ModBlocks.FERMENTER;
            case TutorialSteps.BUILD_BOTTLING -> ModBlocks.BOTTLING_TABLE;
            default -> null;
        };
    }

    /** Looks for a placed machine of the given build step around the player (loaded chunks only). */
    private static boolean machineNearby(ServerPlayer player, int bit) {
        Block block = blockFor(bit);
        if (block == null) {
            return false;
        }
        Level level = player.level();
        BlockPos center = player.blockPosition();
        for (int dy = -NEARBY_RADIUS_Y; dy <= NEARBY_RADIUS_Y; dy++) {
            for (int dz = -NEARBY_RADIUS_XZ; dz <= NEARBY_RADIUS_XZ; dz++) {
                for (int dx = -NEARBY_RADIUS_XZ; dx <= NEARBY_RADIUS_XZ; dx++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (level.hasChunkAt(pos) && level.getBlockState(pos).is(block)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Products watched during a replay: when the total count of one of them in the player's
     * inventory grows from one tick to the next, the matching step bit is set in {@code flags}.
     * Barley growing (a harvested crop) and the final drink are tracked by their own events.
     * Held in a nested class so the registry entries are only resolved after registration.
     */
    private static final class Acquisition {
        static final Item[] ITEMS = {
                ModItems.BARLEY_SEEDS, ModItems.HOPS, ModItems.HOP_RHIZOME, ModItems.HOP_SEEDS,
                ModItems.MALT, ModItems.CRUSHED_MALT, ModItems.WORT_BUCKET,
                ModItems.COOLED_WORT_BUCKET, ModItems.ALE_YEAST,
                ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE, ModItems.BEER_GLASS
        };
        static final int[] BITS = {
                TutorialSteps.FIND_BARLEY, TutorialSteps.FIND_HOPS, TutorialSteps.FIND_HOPS, TutorialSteps.FIND_HOPS,
                TutorialSteps.MAKE_MALT, TutorialSteps.CRUSH_MALT, TutorialSteps.MAKE_WORT,
                TutorialSteps.BOIL_WORT, TutorialSteps.MAKE_YEAST,
                TutorialSteps.FERMENT_BEER, TutorialSteps.BOTTLE_BEER, TutorialSteps.BOTTLE_BEER
        };
    }

    /**
     * Items that prove a step is done: its direct product plus everything made from it later.
     * Held in a nested class so the registry entries are only resolved after registration.
     */
    private static final class Proof {
        static final Item[] NONE = {};
        static final Item[] SEEDS_OR_LATER = {
                ModItems.BARLEY_SEEDS, ModItems.BARLEY, ModItems.MALT, ModItems.CRUSHED_MALT,
                ModItems.WORT_BUCKET, ModItems.SPENT_GRAIN, ModItems.COOLED_WORT_BUCKET,
                ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE, ModItems.BEER_GLASS};
        static final Item[] HOPS_OR_LATER = {
                ModItems.HOPS, ModItems.HOP_RHIZOME, ModItems.HOP_SEEDS, ModItems.COOLED_WORT_BUCKET,
                ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE, ModItems.BEER_GLASS};
        static final Item[] BARLEY_OR_LATER = {
                ModItems.BARLEY, ModItems.MALT, ModItems.CRUSHED_MALT, ModItems.WORT_BUCKET,
                ModItems.SPENT_GRAIN, ModItems.COOLED_WORT_BUCKET, ModItems.GREEN_BEER_BUCKET,
                ModItems.BEER_BOTTLE, ModItems.BEER_GLASS};
        static final Item[] MALT_OR_LATER = {
                ModItems.MALT, ModItems.CRUSHED_MALT, ModItems.WORT_BUCKET, ModItems.SPENT_GRAIN,
                ModItems.COOLED_WORT_BUCKET, ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE,
                ModItems.BEER_GLASS};
        static final Item[] CRUSHED_OR_LATER = {
                ModItems.CRUSHED_MALT, ModItems.WORT_BUCKET, ModItems.SPENT_GRAIN,
                ModItems.COOLED_WORT_BUCKET, ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE,
                ModItems.BEER_GLASS};
        static final Item[] WORT_OR_LATER = {
                ModItems.WORT_BUCKET, ModItems.SPENT_GRAIN, ModItems.COOLED_WORT_BUCKET,
                ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE, ModItems.BEER_GLASS};
        static final Item[] COOLED_OR_LATER = {
                ModItems.COOLED_WORT_BUCKET, ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE,
                ModItems.BEER_GLASS};
        static final Item[] GREEN_OR_LATER = {
                ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE, ModItems.BEER_GLASS};
        static final Item[] YEAST_OR_LATER = {
                ModItems.ALE_YEAST, ModItems.GREEN_BEER_BUCKET, ModItems.BEER_BOTTLE,
                ModItems.BEER_GLASS};
        static final Item[] BOTTLE_OR_LATER = {
                ModItems.BEER_BOTTLE, ModItems.BEER_GLASS};
    }
}
