package com.darkdragonballs;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(DarkDragonBalls.MOD_ID)
public class DarkDragonBalls {
    public static final String MOD_ID = "darkdragonballs";

    public DarkDragonBalls() {
        MinecraftForge.EVENT_BUS.register(DarkBallAbsorb.class);
        if (isClient()) {
            try {
                Class.forName("com.darkdragonballs.client.DarkBallChest").getMethod("register").invoke(null);
            } catch (ReflectiveOperationException exception) {
                throw new RuntimeException("Failed to register the dark dragon ball chest model", exception);
            }
        }
    }

    private static boolean isClient() {
        try {
            Object dist = Class.forName("net.minecraftforge.fml.loading.FMLEnvironment").getField("dist").get(null);
            return dist != null && "CLIENT".equals(dist.toString());
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }
}
