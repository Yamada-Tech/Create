package com.zurrtum.create.client.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.ParseContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Mixin accessor for the protected {@code dispatcher} field of {@link net.minecraft.commands.CommandBox}.
 * Using a Mixin @Accessor keeps the field reference remapped in a release (production) environment,
 * unlike plain string reflection which would fail against the production namespace.
 */
@Mixin(net.minecraft.commands.CommandBox.class)
public interface CommandBoxAccessor<C extends ParseContext> {
    @Accessor("dispatcher")
    CommandDispatcher<C> create$getDispatcher();
}