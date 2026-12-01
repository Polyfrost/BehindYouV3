package org.polyfrost.behindyou.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if > 1.8.9 {
import net.minecraft.client.Camera;
//?} else {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
*///?}
import org.polyfrost.behindyou.client.BehindYouClient;
import org.polyfrost.behindyou.client.BehindYouConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if = 1.8.9 {
/*import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}

//? if > 1.8.9 {
@Mixin(Camera.class)
public abstract class Mixin_AdjustLevel {
    @Shadow
    private float xRot;

    @Shadow
    private float yRot;

    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void move(float forwards, float up, float right);

    //? if >=26.1 {
    @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
    //?} else
    //@WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
    private float adjustLevel(Camera instance, float zoom, Operation<Float> original) {
        if (!BehindYouConfig.INSTANCE.isEnabled()) {
            return original.call(instance, zoom);
        }

        float offset = BehindYouClient.getOrbitOffset();
        if (offset != 0.0F) {
            setRotation(yRot + offset, BehindYouClient.getOrbitPitch(xRot, offset));
        }

        return (float) BehindYouClient.getLevel(original.call(instance, zoom));
    }

    //? if >=26.1 {
    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    //?} else
    //@Inject(method = "setup", at = @At("TAIL"))
    private void glideIntoFirstPerson(CallbackInfo ci) {
        if (detached) return;

        float level = BehindYouClient.getFirstPersonLevel(0.0F);
        if (level > 0.0F) {
            move(-level, 0.0F, 0.0F);
        }
    }
}
//?} else {
/*@Mixin(GameRenderer.class)
public class Mixin_AdjustLevel {
    @Shadow
    private Minecraft minecraft;

    @ModifyVariable(method = "transformCamera", at = @At("STORE"), ordinal = 3)
    private double adjustLevel(double maxZoom) {
        if (BehindYouConfig.INSTANCE.isEnabled()) {
            return BehindYouClient.getLevel(maxZoom);
        } else {
            return maxZoom;
        }
    }

    @WrapOperation(method = "transformCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;rayTrace(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/world/HitResult;"))
    private HitResult clipOrbitingCamera(ClientWorld world, Vec3d from, Vec3d to, Operation<HitResult> original) {
        float offset = BehindYouConfig.INSTANCE.isEnabled() ? BehindYouClient.getOrbitOffset() : 0.0F;
        if (offset == 0.0F) return original.call(world, from, to);

        Entity entity = minecraft.getCamera();
        float yaw = viewYaw(entity.yaw) + offset;
        float pitch = BehindYouClient.getOrbitPitch(viewPitch(entity.pitch), offset);
        double distance = from.distanceTo(to);
        double radYaw = Math.toRadians(yaw);
        double radPitch = Math.toRadians(pitch);
        Vec3d orbitTo = from.add(
            MathHelper.sin((float) radYaw) * MathHelper.cos((float) radPitch) * distance,
            MathHelper.sin((float) radPitch) * distance,
            -MathHelper.cos((float) radYaw) * MathHelper.cos((float) radPitch) * distance
        );
        return original.call(world, from, orbitTo);
    }

    @ModifyArg(method = "transformCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;translatef(FFF)V", ordinal = 3), index = 2)
    private float glideIntoFirstPerson(float z) {
        return -BehindYouClient.getFirstPersonLevel(-z);
    }

    @Inject(method = "transformCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;translatef(FFF)V", ordinal = 4))
    private void orbitCamera(float tickDelta, CallbackInfo ci) {
        if (!BehindYouConfig.INSTANCE.isEnabled() || minecraft.options.debugCamera) return;

        float offset = BehindYouClient.getOrbitOffset();
        if (offset == 0.0F) return;

        Entity entity = minecraft.getCamera();
        float yaw = viewYaw(entity.lastYaw + (entity.yaw - entity.lastYaw) * tickDelta);
        float pitch = viewPitch(entity.lastPitch + (entity.pitch - entity.lastPitch) * tickDelta);

        GlStateManager.rotatef(-(yaw + 180.0F), 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(BehindYouClient.getOrbitPitch(pitch, offset) - pitch, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(yaw + 180.0F + offset, 0.0F, 1.0F, 0.0F);
    }

    private static float viewYaw(float yaw) {
        return BehindYouClient.isMirroredView() ? yaw + 180.0F : yaw;
    }

    private static float viewPitch(float pitch) {
        return BehindYouClient.isMirroredView() ? -pitch : pitch;
    }
}
*///?}
