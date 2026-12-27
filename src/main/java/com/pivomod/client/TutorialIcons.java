package com.pivomod.client;

import com.pivomod.registry.ModItems;
import com.pivomod.tutorial.TutorialSteps;
import net.minecraft.world.item.ItemStack;

/** Item icons of the quest steps, shared by the HUD tracker and the completion toasts. */
public final class TutorialIcons {
    private TutorialIcons() {
    }

    /** Icon of a step: the item it is about (grain, machine, bucket, bottle...). */
    public static ItemStack forStep(TutorialSteps.Step step) {
        return switch (step.id()) {
            case "find_barley" -> new ItemStack(ModItems.BARLEY_SEEDS);
            case "find_hops" -> new ItemStack(ModItems.HOPS);
            case "grow_barley" -> new ItemStack(ModItems.BARLEY);
            case "build_malthouse" -> new ItemStack(ModItems.MALTHOUSE);
            case "make_malt" -> new ItemStack(ModItems.MALT);
            case "build_mill" -> new ItemStack(ModItems.MILL);
            case "crush_malt" -> new ItemStack(ModItems.CRUSHED_MALT);
            case "build_mash_tun" -> new ItemStack(ModItems.MASH_TUN);
            case "make_wort" -> new ItemStack(ModItems.WORT_BUCKET);
            case "build_kettle" -> new ItemStack(ModItems.KETTLE);
            case "boil_wort" -> new ItemStack(ModItems.COOLED_WORT_BUCKET);
            case "build_fermenter" -> new ItemStack(ModItems.FERMENTER);
            case "make_yeast" -> new ItemStack(ModItems.ALE_YEAST);
            case "ferment_beer" -> new ItemStack(ModItems.GREEN_BEER_BUCKET);
            case "build_bottling" -> new ItemStack(ModItems.BOTTLING_TABLE);
            case "bottle_beer" -> new ItemStack(ModItems.BEER_BOTTLE);
            case "drink_beer" -> new ItemStack(ModItems.BEER_GLASS);
            default -> book();
        };
    }

    public static ItemStack book() {
        return new ItemStack(ModItems.BREWERS_BOOK);
    }

    /** Icon of the finished quest: a glass of house pale ale. */
    public static ItemStack finished() {
        return new ItemStack(ModItems.BEER_GLASS);
    }
}
