package com.darkdragonballs.mixin;

import com.darkdragonballs.DarkDragonBallsModHooks;
import com.dragonminez.common.dragonball.DragonBallSetDefinition;
import com.dragonminez.server.events.DragonBallsHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dark balls are registered for the whole Otherworld, but placement is kept
 * under Y=96 so they only appear in Hell.
 */
@Mixin(DragonBallsHandler.class)
public class HellSpawnMixin {
    private static final ThreadLocal<String> CURRENT_SET = new ThreadLocal<>();

    @Inject(method = "generateBallSafely", at = @At("HEAD"))
    private static void rememberSet(ServerLevel level, DragonBallSetDefinition set, int star, BlockPos pos, CallbackInfo ci) {
        CURRENT_SET.set(set == null ? null : set.getId());
    }

    @Inject(method = "generateBallSafely", at = @At("RETURN"))
    private static void forgetSet(ServerLevel level, DragonBallSetDefinition set, int star, BlockPos pos, CallbackInfo ci) {
        CURRENT_SET.remove();
    }

    @Redirect(
            method = "generateBallSafely",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;m_6924_(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"))
    private static int hellSurface(ServerLevel level, Heightmap.Types type, int x, int z) {
        int top = level.m_6924_(type, x, z);
        if (!DarkDragonBallsModHooks.SET_ID.equals(CURRENT_SET.get())) {
            return top;
        }
        int min = level.m_141937_() + 2;
        int ceiling = DarkDragonBallsModHooks.HELL_CEILING - 1;
        for (int y = ceiling; y >= min; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState here = level.m_8055_(pos);
            BlockState below = level.m_8055_(pos.m_7495_());
            if (here.m_247087_() && !below.m_247087_()) {
                return y;
            }
        }
        return Math.min(top, ceiling);
    }

    @Redirect(
            method = "generateBallSafely",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;m_151558_()I"))
    private static int capBuildHeight(ServerLevel level) {
        int max = level.m_151558_();
        if (DarkDragonBallsModHooks.SET_ID.equals(CURRENT_SET.get())) {
            return Math.min(max, DarkDragonBallsModHooks.HELL_CEILING);
        }
        return max;
    }
}
