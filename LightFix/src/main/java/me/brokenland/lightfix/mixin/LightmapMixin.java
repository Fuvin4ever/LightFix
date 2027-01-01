package me.brokenland.lightfix.mixin;

import me.brokenland.lightfix.LightFixClient;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightTexture.class)
public final class LightmapMixin {

    @Inject(
        method = "getBrightness(Lnet/minecraft/world/level/dimension/DimensionType;I)F",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void lightfix$boostDarkAreas(
            DimensionType dimensionType,
            int lightLevel,
            CallbackInfoReturnable<Float> cir
    ) {
        float value = cir.getReturnValueF();

        if (Float.isNaN(value)) {
            return;
        }

        value = Math.max(0.0F, Math.min(1.0F, value));

        float gamma = LightFixClient.gamma;

        if (gamma != 1.0F) {
            value = (float) Math.pow(value, 1.0F / gamma);
        }

        value = Math.max(value, LightFixClient.floor);

        cir.setReturnValue(Math.min(1.0F, value));
    }
}
