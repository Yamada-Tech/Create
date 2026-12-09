package com.zurrtum.create.client.flywheel.backend.gl;

import com.mojang.renderpearl.backend.opengl.GlStateManager;

import static org.lwjgl.opengl.GL13.GL_TEXTURE0;

public enum GlTextureUnit {
    T0(0),
    T1(1),
    T2(2),
    T3(3),
    T4(4),
    T5(5),
    T6(6),
    T7(7),
    T8(8),
    T9(9),
    T10(10),
    T11(11),
    T12(12),
    T13(13),
    T14(14),
    T15(15),
    T16(16),
    T17(17),
    T18(18),
    T19(19),
    T20(20),
    T21(21),
    T22(22),
    T23(23),
    T24(24),
    T25(25),
    T26(26),
    T27(27),
    T28(28),
    T29(29),
    T30(30),
    T31(31);

    public final int number;
    public final int glEnum;

    GlTextureUnit(int unit) {
        number = unit;
        glEnum = GL_TEXTURE0 + unit;
    }

    public void makeActive() {
        // 26.4: GlStateManager._activeTexture is now an instance method; use a direct GL call.
        org.lwjgl.opengl.GL13.glActiveTexture(glEnum);
    }

    public static GlTextureUnit getActive() {
        // 26.4: GlStateManager.activeTexture was removed; query the current texture unit via GL.
        int active = org.lwjgl.opengl.GL13.glGetInteger(org.lwjgl.opengl.GL13.GL_ACTIVE_TEXTURE) - GL_TEXTURE0;
        return fromActiveTexture(active);
    }

    public static GlTextureUnit fromActiveTexture(int activeTexture) {
        return values()[activeTexture];
    }
}
