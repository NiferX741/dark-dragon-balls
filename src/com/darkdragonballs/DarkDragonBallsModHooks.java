package com.darkdragonballs;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class DarkDragonBallsModHooks {
    public static final String SET_ID = "dark";
    /** Same cutoff as DragonMineZ HellStampedeEvents: Otherworld below Y=96 is Hell. */
    public static final int HELL_CEILING = 96;
    public static final ResourceLocation OTHERWORLD = new ResourceLocation("dragonminez", "otherworld");

    private DarkDragonBallsModHooks() {
    }

    public static boolean isHellDimension(ResourceKey<?> dimension) {
        return dimension != null && OTHERWORLD.equals(dimension.m_135782_());
    }

    public static boolean isInHell(ResourceKey<?> dimension, double y) {
        return isHellDimension(dimension) && y < HELL_CEILING;
    }
}
