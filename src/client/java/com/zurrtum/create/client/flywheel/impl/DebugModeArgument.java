package com.zurrtum.create.client.flywheel.impl;

import com.zurrtum.create.client.flywheel.backend.engine.uniform.DebugMode;
import net.minecraft.commands.arguments.StringRepresentableArgument;

public class DebugModeArgument extends StringRepresentableArgument<DebugMode> {
    public static final DebugModeArgument INSTANCE = new DebugModeArgument();

    public DebugModeArgument() {
        super(DebugMode.CODEC, DebugMode::values);
    }

    // 26.4: StringRepresentableArgument now requires a type() override.
    @Override
    public net.minecraft.commands.arguments.SerializableArgument.Type<? extends StringRepresentableArgument<DebugMode>> type() {
        throw new UnsupportedOperationException("type() is not needed for brigadier arguments");
    }
}
