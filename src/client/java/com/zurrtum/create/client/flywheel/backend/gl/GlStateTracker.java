package com.zurrtum.create.client.flywheel.backend.gl;

import com.mojang.renderpearl.backend.opengl.GlConst;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.zurrtum.create.client.flywheel.backend.gl.buffer.GlBufferType;

/**
 * Tracks bound buffers/vbos because GlStateManager doesn't do that for us.
 */
public class GlStateTracker {
    private static final int[] BUFFERS = new int[GlBufferType.values().length];
    private static int vao;
    private static int program;

    public static int getBuffer(GlBufferType type) {
        return BUFFERS[type.ordinal()];
    }

    public static int getVertexArray() {
        return vao;
    }

    public static int getProgram() {
        return program;
    }

    public static void _setBuffer(GlBufferType type, int id) {
        BUFFERS[type.ordinal()] = id;
    }

    public static void _setVertexArray(int id) {
        vao = id;
    }

    public static void _setProgram(int id) {
        program = id;
    }

    public static State getRestoreState() {
        // 26.4: GlStateManager.activeTexture was removed; query the current texture unit via GL.
        int active = org.lwjgl.opengl.GL13.glGetInteger(org.lwjgl.opengl.GL13.GL_ACTIVE_TEXTURE);
        return new State(BUFFERS.clone(), vao, program, active);
    }

    public static void bindVao(int vao) {
        if (vao != GlStateTracker.vao) {
            // 26.4: GlStateManager._glBindVertexArray was removed; call GL directly.
            org.lwjgl.opengl.GL30.glBindVertexArray(vao);
        }
    }

    public static void bindBuffer(GlBufferType type, int buffer) {
        if (BUFFERS[type.ordinal()] != buffer || type == GlBufferType.ELEMENT_ARRAY_BUFFER) {
            // 26.4: GlStateManager._glBindBuffer was removed; call GL directly.
            org.lwjgl.opengl.GL15.glBindBuffer(type.glEnum, buffer);
        }
    }

    public record State(int[] buffers, int vao, int program, int activeTexture) implements AutoCloseable {
        public void restore() {
            // 26.4: GlStateManager GL state methods were removed; call GL directly.
            if (vao != GlStateTracker.vao) {
                org.lwjgl.opengl.GL30.glBindVertexArray(vao);
            }

            GlBufferType[] values = GlBufferType.values();

            for (int i = 0; i < values.length; i++) {
                if (buffers[i] != BUFFERS[i] && values[i] != GlBufferType.ELEMENT_ARRAY_BUFFER) {
                    org.lwjgl.opengl.GL15.glBindBuffer(values[i].glEnum, buffers[i]);
                }
            }

            if (program != GlStateTracker.program) {
                org.lwjgl.opengl.GL20.glUseProgram(program);
            }

            org.lwjgl.opengl.GL13.glActiveTexture(activeTexture);
        }

        @Override
        public void close() {
            restore();
        }
    }
}
