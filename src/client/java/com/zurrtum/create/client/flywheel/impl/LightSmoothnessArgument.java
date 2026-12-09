package com.zurrtum.create.client.flywheel.impl;

import com.zurrtum.create.client.flywheel.backend.compile.LightSmoothness;
import net.minecraft.commands.arguments.StringRepresentableArgument;

public class LightSmoothnessArgument extends StringRepresentableArgument<LightSmoothness> {
    public static final LightSmoothnessArgument INSTANCE = new LightSmoothnessArgument();

    public LightSmoothnessArgument() {
        super(LightSmoothness.CODEC, LightSmoothness::values);
    }

    // 26.4: StringRepresentableArgument now requires a type() override.
    @Override
    public net.minecraft.commands.arguments.SerializableArgument.Type<? extends StringRepresentableArgument<LightSmoothness>> type() {
        throw new UnsupportedOperationException("type() is not needed for brigadier arguments");
    }
}
