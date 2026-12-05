package com.darkdragonballs.mixin;

import com.darkdragonballs.DarkDragonPackInstaller;
import com.dragonminez.common.dragonball.DragonBallPackManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DragonBallPackManager.class)
public class PackInstallMixin {
    @Inject(method = "loadAll", at = @At("HEAD"))
    private static void installDarkPack(CallbackInfoReturnable<DragonBallPackManager.LoadedDefinitions> callback) {
        DarkDragonPackInstaller.install();
    }
}
