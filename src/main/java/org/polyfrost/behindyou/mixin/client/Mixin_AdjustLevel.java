package org.polyfrost.behindyou.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
//?} else {
/*import net.minecraft.client.renderer.GameRenderer;
*///?}
import org.polyfrost.behindyou.client.BehindYouClient;
import org.polyfrost.behindyou.client.BehindYouConfig;
import org.spongepowered.asm.mixin.Mixin;
//? if > 1.8.9
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
//? if > 1.8.9 {
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} else {
/*import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}

//? if > 1.8.9 {
@Mixin(Camera.class)
public abstract class Mixin_AdjustLevel {
    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void move(float forwards, float up, float right);

    //? if >=26.1 {
    @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
    //?} else
    //@WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
    private float behindyouv3$inline$adjustLevel(Camera instance, float zoom, Operation<Float> original) {
        float maxZoom = original.call(instance, zoom);

        if (BehindYouConfig.INSTANCE.isEnabled()) {
            return (float) BehindYouClient.getLevel(maxZoom);
        } else {
            return maxZoom;
        }
    }

    //? if >=26.1 {
    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    //?} else
    //@Inject(method = "setup", at = @At("TAIL"))
    private void behindyouv3$glideIntoFirstPerson(CallbackInfo ci) {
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
    @ModifyVariable(method = "transformCamera", at = @At("STORE"), ordinal = 3)
    private double behindyouv3$adjustLevel(double maxZoom) {
        if (BehindYouConfig.INSTANCE.isEnabled()) {
            return BehindYouClient.getLevel(maxZoom);
        } else {
            return maxZoom;
        }
    }

    @ModifyArg(method = "transformCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;translatef(FFF)V", ordinal = 3), index = 2)
    private float behindyouv3$glideIntoFirstPerson(float z) {
        return -BehindYouClient.getFirstPersonLevel(-z);
    }
}
*///?}
