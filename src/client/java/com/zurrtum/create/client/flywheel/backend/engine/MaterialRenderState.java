package com.zurrtum.create.client.flywheel.backend.engine;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.opengl.GlConst;
import com.mojang.renderpearl.backend.opengl.GlSampler;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import com.zurrtum.create.client.flywheel.api.material.DepthTest;
import com.zurrtum.create.client.flywheel.api.material.Material;
import com.zurrtum.create.client.flywheel.api.material.Transparency;
import com.zurrtum.create.client.flywheel.api.material.WriteMask;
import com.zurrtum.create.client.flywheel.backend.Samplers;
import net.minecraft.client.renderer.texture.TextureHandle;
import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL33C;

import java.util.Comparator;

public final class MaterialRenderState {
    public static final Comparator<Material> COMPARATOR = MaterialRenderState::compare;

    private MaterialRenderState() {
    }

    public static void setup(Material material) {
        setupTexture(material);
        setupBackfaceCulling(material.backfaceCulling());
        setupPolygonOffset(material.polygonOffset());
        setupDepthTest(material.depthTest());
        setupTransparency(material.transparency());
        setupWriteMask(material.writeMask());
    }

    public static void setupOit(Material material) {
        setupTexture(material);
        setupBackfaceCulling(material.backfaceCulling());
        setupPolygonOffset(material.polygonOffset());
        setupDepthTest(material.depthTest());
        // 26.4: GlStateManager GL state methods are instance-only; call GL directly.
        GL11.glColorMask(
            (material.writeMask().color() & GlConst.GL_COLOR_BUFFER_BIT) != 0,
            (material.writeMask().color() & GlConst.GL_COLOR_BUFFER_BIT) != 0,
            (material.writeMask().color() & GlConst.GL_COLOR_BUFFER_BIT) != 0,
            (material.writeMask().color() & GlConst.GL_COLOR_BUFFER_BIT) != 0
        );
    }

    private static void setupTexture(Material material) {
        Samplers.DIFFUSE.makeActive();
        TextureHandle texture = material.gpuTexture();
        GlTexture glTexture = (GlTexture) texture.textureView().texture();
        int target;
        if ((glTexture.usage() & 16) != 0) {
            target = GL13.GL_TEXTURE_CUBE_MAP;
            GL11.glBindTexture(target, glTexture.glId());
        } else {
            target = GlConst.GL_TEXTURE_2D;
            GL11.glBindTexture(GlConst.GL_TEXTURE_2D, glTexture.glId());
        }
        GpuSampler textureSampler = texture.sampler();
        FilterMode filterMode = material.blur() ? FilterMode.LINEAR : FilterMode.NEAREST;
        GlSampler sampler = (GlSampler) RenderSystem.getSamplerCache().getSampler(
            textureSampler.getAddressModeU(),
            textureSampler.getAddressModeV(),
            filterMode,
            filterMode,
            material.mipmap()
        );
        GL33C.glBindSampler(Samplers.DIFFUSE.number, sampler.getId());
        GpuTextureView textureView = texture.textureView();
        int mipLevel = textureView.baseMipLevel();
        // 26.4: GlStateManager._texParameter was removed; call GL directly.
        GL11.glTexParameteri(target, GL12.GL_TEXTURE_BASE_LEVEL, mipLevel);
        GL11.glTexParameteri(target, GL12.GL_TEXTURE_MAX_LEVEL, mipLevel + textureView.mipLevels() - 1);
    }

    private static void setupBackfaceCulling(boolean backfaceCulling) {
        // 26.4: GlStateManager GL state methods are instance-only; call GL directly.
        if (backfaceCulling) {
            GL11.glEnable(GL11.GL_CULL_FACE);
        } else {
            GL11.glDisable(GL11.GL_CULL_FACE);
        }
    }

    private static void setupPolygonOffset(boolean polygonOffset) {
        // 26.4: GlStateManager GL state methods are instance-only; call GL directly.
        if (polygonOffset) {
            GL14.glPolygonOffset(1.0F, 10.0F);
            GL14.glEnable(GL14.GL_POLYGON_OFFSET_FILL);
        } else {
            GL14.glPolygonOffset(0.0F, 0.0F);
            GL14.glDisable(GL14.GL_POLYGON_OFFSET_FILL);
        }
    }

    private static void setupDepthTest(DepthTest depthTest) {
        // 26.4: GlStateManager GL state methods are instance-only; call GL directly.
        switch (depthTest) {
            case OFF -> GL11.glDisable(GL11.GL_DEPTH_TEST);
            case NEVER -> {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_NEVER);
            }
            case LESS -> {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_LESS);
            }
            case EQUAL -> {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_EQUAL);
            }
            case LEQUAL -> {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_LEQUAL);
            }
            case GREATER -> {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_GREATER);
            }
            case NOTEQUAL -> {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_NOTEQUAL);
            }
            case GEQUAL -> {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_GEQUAL);
            }
            case ALWAYS -> {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDepthFunc(GL11.GL_ALWAYS);
            }
        }
    }

    private static void setupTransparency(Transparency transparency) {
        // 26.4: GlStateManager GL state methods are instance-only; call GL directly.
        switch (transparency) {
            case OPAQUE -> GL11.glDisable(GL11.GL_BLEND);
            case ADDITIVE -> {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GlConst.GL_ONE, GlConst.GL_ONE);
            }
            case LIGHTNING -> {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GlConst.GL_SRC_ALPHA, GlConst.GL_ONE);
            }
            case GLINT -> {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GlConst.GL_SRC_COLOR, GlConst.GL_ONE);
            }
            case CRUMBLING -> {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GlConst.GL_DST_COLOR, GlConst.GL_SRC_COLOR);
            }
            case TRANSLUCENT -> {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(
                    GlConst.GL_SRC_ALPHA,
                    GlConst.GL_ONE_MINUS_SRC_ALPHA
                );
            }
        }
    }

    private static void setupWriteMask(WriteMask mask) {
        // 26.4: GlStateManager GL state methods are instance-only; call GL directly.
        GL11.glDepthMask(mask.depth());
        GL11.glColorMask(
            (mask.color() & GlConst.GL_COLOR_BUFFER_BIT) != 0,
            (mask.color() & GlConst.GL_COLOR_BUFFER_BIT) != 0,
            (mask.color() & GlConst.GL_COLOR_BUFFER_BIT) != 0,
            (mask.color() & GlConst.GL_COLOR_BUFFER_BIT) != 0
        );
    }

    public static boolean materialEquals(Material lhs, Material rhs) {
        if (lhs == rhs) {
            return true;
        }

        // Not here because ubershader: useLight, useOverlay, diffuse, fog shader, ambient occlusion
        // Everything in the comparator should be here.
        // @formatter:off
        return lhs.blur() == rhs.blur()
            && lhs.mipmap() == rhs.mipmap()
            && lhs.backfaceCulling() == rhs.backfaceCulling()
            && lhs.polygonOffset() == rhs.polygonOffset()
            && lhs.depthTest() == rhs.depthTest()
            && lhs.transparency() == rhs.transparency()
            && lhs.writeMask() == rhs.writeMask()
            && lhs.light().source().equals(rhs.light().source())
            && lhs.texture().equals(rhs.texture())
            && lhs.cutout().source().equals(rhs.cutout().source())
            && lhs.shaders().fragmentSource().equals(rhs.shaders().fragmentSource())
            && lhs.shaders().vertexSource().equals(rhs.shaders().vertexSource());
        // @formatter:on
    }

    public static boolean materialIsAllNonNull(@Nullable Material material) {
        // We do not trust people to give us valid NotNull objects.
        // @formatter:off
        return material != null &&
            material.shaders() != null &&
            material.shaders().fragmentSource() != null &&
            material.shaders().vertexSource() != null &&
            material.fog() != null &&
            material.fog().source() != null &&
            material.cutout() != null &&
            material.cutout().source() != null &&
            material.light() != null &&
            material.light().source() != null &&
            material.texture() != null &&
            material.depthTest() != null &&
            material.transparency() != null &&
            material.writeMask() != null &&
            material.cardinalLightingMode() != null;
        // @formatter:on
    }

    public static int compare(Material lhs, Material rhs) {
        if (lhs == rhs) {
            return 0;
        }

        int cmp;
        cmp = lhs.transparency().compareTo(rhs.transparency());
        if (cmp != 0) {
            return cmp;
        }
        cmp = lhs.light().source().compareTo(rhs.light().source());
        if (cmp != 0) {
            return cmp;
        }
        cmp = lhs.cutout().source().compareTo(rhs.cutout().source());
        if (cmp != 0) {
            return cmp;
        }
        cmp = lhs.shaders().fragmentSource().compareTo(rhs.shaders().fragmentSource());
        if (cmp != 0) {
            return cmp;
        }
        cmp = lhs.shaders().vertexSource().compareTo(rhs.shaders().vertexSource());
        if (cmp != 0) {
            return cmp;
        }
        cmp = lhs.texture().compareTo(rhs.texture());
        if (cmp != 0) {
            return cmp;
        }
        cmp = Boolean.compare(lhs.blur(), rhs.blur());
        if (cmp != 0) {
            return cmp;
        }
        cmp = Boolean.compare(lhs.mipmap(), rhs.mipmap());
        if (cmp != 0) {
            return cmp;
        }
        cmp = Boolean.compare(lhs.backfaceCulling(), rhs.backfaceCulling());
        if (cmp != 0) {
            return cmp;
        }
        cmp = Boolean.compare(lhs.polygonOffset(), rhs.polygonOffset());
        if (cmp != 0) {
            return cmp;
        }
        cmp = lhs.depthTest().compareTo(rhs.depthTest());
        if (cmp != 0) {
            return cmp;
        }
        cmp = lhs.writeMask().compareTo(rhs.writeMask());
        if (cmp != 0) {
            return cmp;
        }
        return 0;
    }
}
