package com.pivomod;

import com.pivomod.network.ModNetwork;
import com.pivomod.registry.ModAttachments;
import com.pivomod.registry.ModBlockEntities;
import com.pivomod.registry.ModBlocks;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModCreativeTabs;
import com.pivomod.registry.ModEffects;
import com.pivomod.registry.ModFeatures;
import com.pivomod.registry.ModItems;
import com.pivomod.registry.ModMenus;
import com.pivomod.registry.ModRecipes;
import net.minecraft.resources.ResourceLocation;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import com.pivomod.tutorial.TutorialEvents;
import com.pivomod.drink.AlcoholEvents;

public class Pivomod implements ModInitializer {
    public static final String MOD_ID = "pivomod";
    public static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    @Override
    public void onInitialize() {
        ModComponents.register();
        ModBlocks.register();
        ModItems.register();
        ModBlockEntities.register();
        ModMenus.register();
        ModEffects.register();
        ModRecipes.register();
        ModFeatures.register();
        ModAttachments.register();
        ModCreativeTabs.register();
        ModNetwork.register();
        for (String feature : new String[]{"wild_hops", "wild_barley", "juniper_bush", "orange_tree"}) {
            BiomeModifications.addFeature(BiomeSelectors.tag(TagKey.create(Registries.BIOME, id("has_" + feature))),
                    GenerationStep.Decoration.VEGETAL_DECORATION, ResourceKey.create(Registries.PLACED_FEATURE, id(feature)));
        }
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var player : server.getPlayerList().getPlayers()) {
                AlcoholEvents.onPlayerTick(player);
                TutorialEvents.onPlayerTick(player);
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> TutorialEvents.onLogin(handler.player));
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                TutorialEvents.onBlockBreak(serverPlayer, state);
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, ctx, env) ->
                com.pivomod.command.PivomodCommands.onRegisterCommands(dispatcher));
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
