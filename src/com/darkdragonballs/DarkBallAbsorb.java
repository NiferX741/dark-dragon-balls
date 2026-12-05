package com.darkdragonballs;

import com.dragonminez.common.init.block.custom.DragonBallBlock;
import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.network.S2C.StatsSyncS2C;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class DarkBallAbsorb {
    public static final String EFFECT = "darkball";
    public static final double POWER = 1.5D;
    /** Ten minutes, in the same ticks DragonMineZ uses for stat effects. */
    public static final int DURATION_TICKS = 10 * 60 * 20;
    /** AlignmentBand.EVIL is every value at or below 40. */
    public static final int EVIL_MAX = 40;

    private DarkBallAbsorb() {
    }

    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().f_46443_ || !event.getEntity().m_6144_() || !isDarkBall(event.getItemStack())) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        StatsProvider.get(StatsCapability.INSTANCE, player).ifPresent(data -> {
            if (data.getResources().getAlignment() > EVIL_MAX) {
                player.m_5661_(Component.m_237115_("message.darkdragonballs.absorb_evil_only"), true);
                return;
            }
            data.getEffects().addEffect(EFFECT, POWER, DURATION_TICKS);
            if (!player.m_7500_()) {
                event.getItemStack().m_41774_(1);
            }
            NetworkHandler.sendToTrackingEntityAndSelf(new StatsSyncS2C(player), player);
            player.m_5661_(Component.m_237115_("message.darkdragonballs.absorb"), true);
        });
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!isDarkBall(event.getItemStack())) {
            return;
        }
        event.getToolTip().add(Component.m_237115_("tooltip.darkdragonballs.absorb").m_130940_(ChatFormatting.DARK_RED));
    }

    private static boolean isDarkBall(ItemStack stack) {
        if (!(stack.m_41720_() instanceof BlockItem blockItem)) {
            return false;
        }
        Block block = blockItem.m_40614_();
        return block instanceof DragonBallBlock ball && DarkDragonBallsModHooks.SET_ID.equals(ball.getBallSetId());
    }
}
