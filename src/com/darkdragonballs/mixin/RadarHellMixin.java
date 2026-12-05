package com.darkdragonballs.mixin;

import com.darkdragonballs.DarkDragonBallsModHooks;
import com.dragonminez.client.events.RadarRenderEvent;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The classic radar HUD only draws in the Overworld and on Namek.
 * In the whole Otherworld, treat the dimension as that Overworld scan and
 * feed it the dark ball positions. Hell is the lower half, but the radar
 * only uses X/Z, and players enter Otherworld up in heaven.
 */
@Mixin(RadarRenderEvent.class)
public class RadarHellMixin {
    @Shadow
    private static List<BlockPos> clientEarthPositions;

    @Shadow
    private static Map<String, List<BlockPos>> clientPositionsBySet;

    private static final List<BlockPos> NO_DARK_BALLS = List.of();
    private static List<BlockPos> savedEarth;
    private static boolean swapped;

    @Inject(method = "onRenderGameOverlay", at = @At("HEAD"))
    private static void beforeOverlay(RenderGuiOverlayEvent.Pre event, CallbackInfo ci) {
        swapped = false;
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || !DarkDragonBallsModHooks.isHellDimension(player.m_9236_().m_46472_())) {
            return;
        }
        List<BlockPos> dark = clientPositionsBySet == null
                ? NO_DARK_BALLS
                : clientPositionsBySet.getOrDefault(DarkDragonBallsModHooks.SET_ID, NO_DARK_BALLS);
        savedEarth = clientEarthPositions;
        clientEarthPositions = dark;
        swapped = true;
    }

    @Redirect(
            method = "onRenderGameOverlay",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceKey;equals(Ljava/lang/Object;)Z"))
    private static boolean countHellAsOverworld(ResourceKey<?> self, Object other) {
        if (self.equals(other)) {
            return true;
        }
        return swapped && other == Level.f_46428_;
    }

    @Inject(method = "onRenderGameOverlay", at = @At("RETURN"))
    private static void afterOverlay(RenderGuiOverlayEvent.Pre event, CallbackInfo ci) {
        if (!swapped) {
            return;
        }
        clientEarthPositions = savedEarth;
        savedEarth = null;
        swapped = false;
    }
}
