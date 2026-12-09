package com.zurrtum.create.client.mixin;

import com.zurrtum.create.client.flywheel.backend.engine.uniform.FogUniforms;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;
import java.util.List;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    // 26.4: FOG_ENVIRONMENTS is a private static final List.of(...). Expose it via a
    // @Mutable @Accessor so AllFluidConfigs can replace it with a mutable list without
    // reflective static-final hacks (sun.misc.Unsafe is deprecated for removal).
    @Mutable
    @Accessor("FOG_ENVIRONMENTS")
    public static void setFogEnvironments(List<FogEnvironment> environments) {
        throw new UnsupportedOperationException("Mixin-generated");
    }

    @Accessor("FOG_ENVIRONMENTS")
    public static List<FogEnvironment> getFogEnvironments() {
        throw new UnsupportedOperationException("Mixin-generated");
    }

    @Inject(method = "updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V", at = @At("TAIL"))
    private void applyFog(
        ByteBuffer byteBuffer,
        int offset,
        Vector4f fogColor,
        float environmentalStart,
        float environmentalEnd,
        float renderDistanceStart,
        float renderDistanceEnd,
        float skyEnd,
        float endClouds,
        CallbackInfo ci
    ) {
        FogUniforms.update(fogColor, environmentalStart, environmentalEnd, renderDistanceStart, renderDistanceEnd);
    }
}
