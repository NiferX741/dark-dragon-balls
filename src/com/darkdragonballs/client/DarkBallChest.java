package com.darkdragonballs.client;

import com.darkdragonballs.DarkBallAbsorb;
import com.darkdragonballs.DarkDragonBalls;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.lang.reflect.Method;

/**
 * Draws the absorbed dark dragon ball on the player's chest for the whole boost.
 * Loaded only on the client.
 */
public final class DarkBallChest {
    private static final Method ADD_LAYER = addLayerMethod();
    private static final Ball[] BALLS = new Ball[8];
    private static GeoObjectRenderer<Ball> renderer;

    private DarkBallChest() {
    }

    public static void register() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(DarkBallChest::onAddLayers);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            LivingEntityRenderer<?, ?> skinRenderer = event.getSkin(skin);
            if (!(skinRenderer instanceof PlayerRenderer playerRenderer)) {
                continue;
            }
            try {
                ADD_LAYER.invoke(playerRenderer, new BallLayer(playerRenderer));
            } catch (ReflectiveOperationException exception) {
                throw new RuntimeException("Failed to attach the dark dragon ball to the player", exception);
            }
        }
    }

    private static GeoObjectRenderer<Ball> renderer() {
        if (renderer == null) {
            renderer = new ChestBallRenderer(new BallModel());
        }
        return renderer;
    }

    private static Ball ball(int stars) {
        Ball ball = BALLS[stars];
        if (ball == null) {
            ball = new Ball(stars);
            BALLS[stars] = ball;
        }
        return ball;
    }

    static int absorbedStar(Player player) {
        if (player.m_20145_() || player.m_5833_()) {
            return 0;
        }
        int[] found = new int[1];
        StatsProvider.get(StatsCapability.INSTANCE, player).ifPresent(data -> {
            var effects = data.getEffects();
            for (int star = 1; star <= 7; star++) {
                if (effects.hasEffect(DarkBallAbsorb.effectId(star))) {
                    found[0] = star;
                    return;
                }
            }
            if (effects.hasEffect(DarkBallAbsorb.EFFECT_PREFIX)) {
                found[0] = 4;
            }
        });
        return found[0];
    }

    private static Method addLayerMethod() {
        try {
            Method method = LivingEntityRenderer.class.getDeclaredMethod("m_115326_", RenderLayer.class);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException exception) {
            throw new RuntimeException(exception);
        }
    }

    private static final class Ball implements GeoAnimatable {
        private final int stars;
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private double tick;

        private Ball(int stars) {
            this.stars = stars;
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }

        @Override
        public double getTick(Object animatable) {
            return this.tick;
        }
    }

    private static final class BallModel extends GeoModel<Ball> {
        private static final ResourceLocation MODEL = new ResourceLocation("dragonminez", "geo/block/dball.geo.json");
        private static final ResourceLocation ANIMATION = new ResourceLocation("dragonminez", "animations/block/dball.animation.json");

        @Override
        public ResourceLocation getModelResource(Ball ball) {
            return MODEL;
        }

        @Override
        public ResourceLocation getTextureResource(Ball ball) {
            return new ResourceLocation(DarkDragonBalls.MOD_ID, "textures/block/custom/dballdark" + ball.stars + ".png");
        }

        @Override
        public ResourceLocation getAnimationResource(Ball ball) {
            return ANIMATION;
        }

        @Override
        public RenderType getRenderType(Ball ball, ResourceLocation texture) {
            return RenderType.m_110458_(texture);
        }
    }

    private static final class BallLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        private BallLayer(PlayerRenderer renderer) {
            super(renderer);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                            float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                            float netHeadYaw, float headPitch) {
            int stars = absorbedStar(player);
            if (stars == 0) {
                return;
            }
            Ball ball = ball(stars);
            ball.tick = player.f_19797_ + partialTick;
            pose.m_85836_();
            this.m_117386_().f_102810_.m_104299_(pose);
            // Shoulder pivot, Y points down. Middle of the torso, on the front of the chest.
            pose.m_252880_(0.0F, 6.0F / 16.0F, -2.0F / 16.0F);
            pose.m_252781_(new Quaternionf().rotationX((float) Math.PI));
            // Stars sit on the north face. Turn that face toward the front of the chest.
            pose.m_252781_(new Quaternionf().rotationY((float) Math.PI));
            pose.m_85841_(0.85F, 0.85F, 0.85F);
            // Geo cubes sit above their pivot. Shift so the ball center stays on the chest.
            pose.m_252880_(0.0F, -3.375F / 16.0F, 0.0F);
            renderer().render(pose, ball, buffer, null, null, packedLight);
            pose.m_85849_();
        }
    }

    /** GeoObjectRenderer centers a block. That offset is what pushed the ball out of the chest. */
    private static final class ChestBallRenderer extends GeoObjectRenderer<Ball> {
        private ChestBallRenderer(BallModel model) {
            super(model);
        }

        @Override
        public void preRender(PoseStack poseStack, Ball animatable, BakedGeoModel model, MultiBufferSource bufferSource,
                              VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight,
                              int packedOverlay, float red, float green, float blue, float alpha) {
            super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight,
                    packedOverlay, red, green, blue, alpha);
            poseStack.m_252880_(-0.5F, -0.51F, -0.5F);
        }
    }
}
