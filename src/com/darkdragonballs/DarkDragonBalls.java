package com.darkdragonballs;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(DarkDragonBalls.MOD_ID)
public class DarkDragonBalls {
    public static final String MOD_ID = "darkdragonballs";

    public DarkDragonBalls() {
        MinecraftForge.EVENT_BUS.register(DarkBallAbsorb.class);
    }
}
