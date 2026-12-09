package com.zurrtum.create.client.catnip.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.flywheel.lib.model.baked.AbstractMeshBuffer;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;

public class EntityBlockLevelSbbBuilder extends EntityBlockSbbBuilder implements FluidRenderer.Output {
    private int fluidX, fluidY, fluidZ;
    private final FluidTemplateMeshBuffer[] fluidBuffers = new FluidTemplateMeshBuffer[]{
        new FluidTemplateMeshBuffer(buffers[0]),
        new FluidTemplateMeshBuffer(buffers[1]),
        new FluidTemplateMeshBuffer(buffers[2]),
    };

    public EntityBlockLevelSbbBuilder() {
        super();
    }

    public EntityBlockLevelSbbBuilder(EntityBlockSbbBuilder builder) {
        super(builder);
    }

    public void prepareForFluid(BlockPos pos) {
        fluidX = pos.getX() & -16;
        fluidY = pos.getY() & -16;
        fluidZ = pos.getZ() & -16;
    }

    /**
     * 26.4: FluidRenderer.Output now only declares {@code put(ChunkSectionLayer, float, float,
     * float, BakedQuad, int, int, int)}; {@code getBuilder} was removed. Keep a helper for
     * internal use and expose the required {@code put} overload.
     */
    public VertexConsumer getBuilder(ChunkSectionLayer layer) {
        return fluidBuffers[layer.ordinal()];
    }

    @Override
    public void put(
        ChunkSectionLayer layer,
        float x,
        float y,
        float z,
        BakedQuad quad,
        int overlayCoords,
        int lightCoords,
        int tintIndex
    ) {
        // 26.4: FluidRenderer hands out full quads with a tint index instead of raw vertices.
        // Forward through the template buffer's VertexConsumer using the 26.4 putBakedQuad API.
        VertexConsumer consumer = getBuilder(layer);
        com.mojang.blaze3d.vertex.PoseStack.Pose pose = new com.mojang.blaze3d.vertex.PoseStack.Pose();
        pose.setIdentity();
        pose.translate(x, y, z);
        consumer.putBakedQuad(pose, quad, new QuadInstance());
    }

    private class FluidTemplateMeshBuffer extends AbstractMeshBuffer {
        private final TemplateMeshBuffer buffer;

        public FluidTemplateMeshBuffer(TemplateMeshBuffer buffer) {
            this.buffer = buffer;
        }

        @Override
        public void addVertex(
            float x,
            float y,
            float z,
            int color,
            float u,
            float v,
            int overlayCoords,
            int lightCoords,
            float nx,
            float ny,
            float nz
        ) {
            buffer.addVertex(fluidX + x, fluidY + y, fluidZ + z, color, u, v, overlayCoords, lightCoords, nx, ny, nz);
        }
    }
}
