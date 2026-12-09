package com.zurrtum.create.client.catnip.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.DebugPrimitiveRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.resources.Identifier;

import java.util.Optional;

import static com.zurrtum.create.client.ponder.Ponder.MOD_ID;

public class PonderRenderPipelines {
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public static final Optional<DepthStencilState> DEFAULT_TEST_NOT_WRITE = Optional.of(new DepthStencilState(
        CompareOp.GREATER_THAN_OR_EQUAL,
        false
    ));

    private static final Identifier ENTITY_BLOCK_ID = Identifier.fromNamespaceAndPath(MOD_ID, "entity_block");

    public static final RenderPipeline.Snippet ENTITY_BLOCK_NO_FORMAT_SNIPPET =
        RenderPipeline.builder()
            .withVertexShader(ENTITY_BLOCK_ID).withFragmentShader(ENTITY_BLOCK_ID)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2).withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT).buildSnippet();

    public static final RenderPipeline.Snippet OIT_ENTITY_BLOCK_NO_FORMAT_SNIPPET = RenderPipeline.builder()
        .withVertexShader(ENTITY_BLOCK_ID).withFragmentShader(ENTITY_BLOCK_ID)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS).withBindGroupLayout(BindGroupLayouts.FOG)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0).withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(DEFAULT_TEST_NOT_WRITE).withShaderDefine("ALPHA_CUTOUT", 0.1F).buildSnippet();

    public static final RenderPipeline.Snippet ENTITY_BLOCK_SNIPPET =
        RenderPipeline.builder(ENTITY_BLOCK_NO_FORMAT_SNIPPET)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY).buildSnippet();

    public static final RenderPipeline.Snippet ENTITY_BLOCK_LIGHT_SNIPPET =
        RenderPipeline.builder(ENTITY_BLOCK_NO_FORMAT_SNIPPET)
            .withVertexBinding(0, DefaultVertexFormat.BLOCK).buildSnippet();

    public static final RenderPipeline.Snippet OIT_ENTITY_BLOCK_SNIPPET =
        RenderPipeline.builder(OIT_ENTITY_BLOCK_NO_FORMAT_SNIPPET)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY).buildSnippet();

    public static final RenderPipeline.Snippet OIT_ENTITY_BLOCK_LIGHT_SNIPPET =
        RenderPipeline.builder(OIT_ENTITY_BLOCK_NO_FORMAT_SNIPPET)
            .withVertexBinding(0, DefaultVertexFormat.BLOCK).buildSnippet();

    public static final RenderPipeline ENTITY_BLOCK_SOLID =
        RenderPipeline.builder(ENTITY_BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/entity_block_solid"))
            .withShaderDefine("OVERWORLD").withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline ENTITY_BLOCK_CUTOUT =
        RenderPipeline.builder(ENTITY_BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/entity_block_cutout"))
            .withShaderDefine("OVERWORLD").withShaderDefine("ALPHA_CUTOUT", 0.5F)
            .withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline ENTITY_BLOCK_TRANSLUCENT =
        RenderPipeline.builder(ENTITY_BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/entity_block_translucent"))
            .withShaderDefine("OVERWORLD").withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();

    public static final java.util.function.Function<net.minecraft.client.renderer.oit.OitStage, RenderPipeline>
        OIT_ENTITY_BLOCK_TRANSLUCENT = stage -> RenderPipeline.builder(
            OIT_ENTITY_BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "oit/entity_block_translucent_" + stage))
            .withShaderDefine("OVERWORLD")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
            .build();

    public static final RenderPipeline ENTITY_BLOCK_LIGHT_SOLID =
        RenderPipeline.builder(ENTITY_BLOCK_LIGHT_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/entity_block_light_solid"))
            .withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline ENTITY_BLOCK_LIGHT_CUTOUT =
        RenderPipeline.builder(ENTITY_BLOCK_LIGHT_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/entity_block_light_cutout"))
            .withShaderDefine("ALPHA_CUTOUT", 0.5F).withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline ENTITY_BLOCK_LIGHT_TRANSLUCENT =
        RenderPipeline.builder(ENTITY_BLOCK_LIGHT_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/entity_block_light_translucent"))
            .withShaderDefine("ALPHA_CUTOUT", 0.1F).withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .build();

    public static final java.util.function.Function<net.minecraft.client.renderer.oit.OitStage, RenderPipeline>
        OIT_ENTITY_BLOCK_LIGHT_TRANSLUCENT = stage -> RenderPipeline.builder(
            OIT_ENTITY_BLOCK_LIGHT_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "oit/entity_block_light_translucent_" + stage))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
            .build();

    public static final RenderPipeline NETHER_ENTITY_BLOCK_SOLID =
        RenderPipeline.builder(ENTITY_BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/nether_entity_block_solid"))
            .withShaderDefine("NETHER").withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline NETHER_ENTITY_BLOCK_CUTOUT =
        RenderPipeline.builder(ENTITY_BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/nether_entity_block_cutout"))
            .withShaderDefine("NETHER").withShaderDefine("ALPHA_CUTOUT", 0.5F)
            .withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline NETHER_ENTITY_BLOCK_TRANSLUCENT =
        RenderPipeline.builder(ENTITY_BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/nether_entity_block_translucent"))
            .withShaderDefine("NETHER").withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();

    public static final java.util.function.Function<net.minecraft.client.renderer.oit.OitStage, RenderPipeline>
        OIT_NETHER_ENTITY_BLOCK_TRANSLUCENT = stage -> RenderPipeline.builder(
            OIT_ENTITY_BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "oit/nether_entity_block_translucent_" + stage))
            .withShaderDefine("NETHER")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
            .build();

    public static final RenderPipeline NETHER_ENTITY_BLOCK_LIGHT_SOLID =
        RenderPipeline.builder(ENTITY_BLOCK_LIGHT_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/nether_entity_block_light_solid"))
            .withShaderDefine("NETHER_LIGHT").withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline NETHER_ENTITY_BLOCK_LIGHT_CUTOUT =
        RenderPipeline.builder(ENTITY_BLOCK_LIGHT_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/nether_entity_block_light_cutout"))
            .withShaderDefine("NETHER_LIGHT").withShaderDefine("ALPHA_CUTOUT", 0.5F)
            .withColorTargetState(ColorTargetState.DEFAULT).build();

    public static final RenderPipeline NETHER_ENTITY_BLOCK_LIGHT_TRANSLUCENT =
        RenderPipeline.builder(ENTITY_BLOCK_LIGHT_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/nether_entity_block_light_translucent"))
            .withShaderDefine("NETHER_LIGHT").withShaderDefine("ALPHA_CUTOUT", 0.1F)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();

    public static final java.util.function.Function<net.minecraft.client.renderer.oit.OitStage, RenderPipeline>
        OIT_NETHER_ENTITY_BLOCK_LIGHT_TRANSLUCENT = stage -> RenderPipeline.builder(
            OIT_ENTITY_BLOCK_LIGHT_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "oit/nether_entity_block_light_translucent_" + stage))
            .withShaderDefine("NETHER_LIGHT")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
            .build();

    public static final RenderPipeline GUI = RenderPipelines.gui(
        new RenderPipelines.GuiParameters(GuiRenderPipelineVariant.DEFAULT));

    public static final RenderPipeline ENTITY_TRANSLUCENT_CULL = RenderPipelines.entity(
        new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT_CULL, null));

    public static final RenderPipeline ENTITY_TRANSLUCENT = RenderPipelines.entity(
        new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.TRANSLUCENT, null));

    public static final RenderPipeline TRIANGLE_FAN = RenderPipelines.debugPrimitive(
        new RenderPipelines.DebugPrimitiveParameters(DebugPrimitiveRenderPipelineVariant.TRIANGLE_FAN, null));

    public static final RenderPipeline POSITION_COLOR_TRIANGLES =
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/position_color_triangles"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader("core/position_color").withFragmentShader("core/position_color")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR).withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withCull(false).build();

    public static final RenderPipeline POSITION_COLOR_STRIP = RenderPipelines.debugPrimitive(
        new RenderPipelines.DebugPrimitiveParameters(DebugPrimitiveRenderPipelineVariant.QUADS, null));
}
