package com.pivomod.client;

import com.pivomod.beer.BeerSpices;
import com.pivomod.beer.BeerStyles;
import com.pivomod.client.hud.ThermometerLayer;
import com.pivomod.client.hud.TutorialHudLayer;
import com.pivomod.client.screen.BottlingTableScreen;
import com.pivomod.client.screen.FermenterScreen;
import com.pivomod.client.screen.KettleScreen;
import com.pivomod.client.screen.MalthouseScreen;
import com.pivomod.client.screen.MashTunScreen;
import com.pivomod.client.screen.MillScreen;
import com.pivomod.component.BeerData;
import com.pivomod.component.GreenBeerData;
import com.pivomod.component.HoppedWortData;
import com.pivomod.registry.ModComponents;
import com.pivomod.registry.ModItems;
import com.pivomod.registry.ModMenus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import com.pivomod.network.TutorialProgressPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import com.pivomod.registry.ModBlocks;

public final class ClientRegistration implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(ClientKeys.TOGGLE_TUTORIAL);
        HudRenderCallback.EVENT.register(new ThermometerLayer()::render);
        HudRenderCallback.EVENT.register(new TutorialHudLayer()::render);
        ClientPlayNetworking.registerGlobalReceiver(TutorialProgressPayload.TYPE,
                (packet, context) -> ClientTutorial.update(packet.mask(), packet.initial()));
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientTutorialEvents.onClientTick());
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            var client = Minecraft.getInstance();
            if (client.player != null && !client.options.hideGui && ctx.matrixStack() != null)
                TutorialTargets.render(client, ctx.matrixStack(), ctx.camera().getPosition());
        });
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), ModBlocks.WILD_BARLEY, ModBlocks.WILD_HOPS,
                ModBlocks.BARLEY_CROP, ModBlocks.HOP_CROP, ModBlocks.FERMENTER, ModBlocks.KETTLE,
                ModBlocks.MALTHOUSE, ModBlocks.MILL, ModBlocks.BOTTLING_TABLE, ModBlocks.MASH_TUN,
                ModBlocks.ORANGE_SAPLING);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutoutMipped(), ModBlocks.ORANGE_LEAVES);
        MenuScreens.register(ModMenus.MALTHOUSE, MalthouseScreen::new);
        MenuScreens.register(ModMenus.MILL, MillScreen::new);
        MenuScreens.register(ModMenus.MASH_TUN, MashTunScreen::new);
        MenuScreens.register(ModMenus.KETTLE, KettleScreen::new);
        MenuScreens.register(ModMenus.FERMENTER, FermenterScreen::new);
        MenuScreens.register(ModMenus.BOTTLING_TABLE, BottlingTableScreen::new);
        // Item tints are read as ARGB: the alpha channel must be opaque or the quad turns invisible.
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 1 ? beerColor(stack) : 0xFFFFFFFF,
                ModItems.BEER_BOTTLE, ModItems.BEER_GLASS);
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 1 ? 0xFFD2A04A : 0xFFFFFFFF, ModItems.WORT_BUCKET);
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 1 ? cooledWortColor(stack) : 0xFFFFFFFF, ModItems.COOLED_WORT_BUCKET);
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 1 ? greenBeerColor(stack) : 0xFFFFFFFF, ModItems.GREEN_BEER_BUCKET);
    }

    private static int beerColor(ItemStack stack) {
        // A bottle or glass without the component (e.g. /give) is treated as the house pale ale,
        // exactly like AbstractBeerContainerItem.dataOf does.
        BeerData data = stack.get(ModComponents.BEER_DATA);
        ResourceLocation style = data == null ? BeerStyles.PALE_ALE_ID : data.style();
        ResourceLocation spice = stack.get(ModComponents.BEER_SPICE);
        return 0xFF000000 | (BeerStyles.color(style, spice) & 0xFFFFFF);
    }

    private static int cooledWortColor(ItemStack stack) {
        int base = 0xC8963E;
        HoppedWortData wort = stack.get(ModComponents.HOPPED_WORT_DATA);
        ResourceLocation spice = wort == null ? null : wort.primarySpice();
        return 0xFF000000 | (BeerSpices.tint(base, spice) & 0xFFFFFF);
    }

    private static int greenBeerColor(ItemStack stack) {
        int base = 0xBE9450;
        GreenBeerData green = stack.get(ModComponents.GREEN_BEER_DATA);
        ResourceLocation spice = green == null ? null : green.wort().primarySpice();
        return 0xFF000000 | (BeerSpices.tint(base, spice) & 0xFFFFFF);
    }
}
