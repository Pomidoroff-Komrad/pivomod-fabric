package com.pivomod.client.mixin;

import com.pivomod.client.ClientTutorialEvents;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @Inject(method = "onPress", at = @At("HEAD"), cancellable = true)
    private void pivomod$handleButton(long window, int button, int action, int mods, CallbackInfo ci) {
        if (ClientTutorialEvents.onMouseButton(action, button)) ci.cancel();
    }
}
