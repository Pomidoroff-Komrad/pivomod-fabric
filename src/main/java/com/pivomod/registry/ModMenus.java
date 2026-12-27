package com.pivomod.registry;

import com.pivomod.Pivomod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.pivomod.machine.bottling.BottlingTableMenu;
import com.pivomod.machine.fermenter.FermenterMenu;
import com.pivomod.machine.kettle.KettleMenu;
import com.pivomod.machine.malthouse.MalthouseMenu;
import com.pivomod.machine.mash.MashTunMenu;
import com.pivomod.machine.mill.MillMenu;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    /** Triggers class initialization and registers the static entries below. */
    public static void register() {}

    public static final MenuType<MalthouseMenu> MALTHOUSE =
            Registry.register(BuiltInRegistries.MENU, Pivomod.id("malthouse"), new MenuType<>(MalthouseMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final MenuType<MillMenu> MILL =
            Registry.register(BuiltInRegistries.MENU, Pivomod.id("mill"), new MenuType<>(MillMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final MenuType<MashTunMenu> MASH_TUN =
            Registry.register(BuiltInRegistries.MENU, Pivomod.id("mash_tun"), new MenuType<>(MashTunMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final MenuType<KettleMenu> KETTLE =
            Registry.register(BuiltInRegistries.MENU, Pivomod.id("kettle"), new MenuType<>(KettleMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final MenuType<FermenterMenu> FERMENTER =
            Registry.register(BuiltInRegistries.MENU, Pivomod.id("fermenter"), new MenuType<>(FermenterMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final MenuType<BottlingTableMenu> BOTTLING_TABLE =
            Registry.register(BuiltInRegistries.MENU, Pivomod.id("bottling_table"), new MenuType<>(BottlingTableMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {
    }
}
