package com.zurrtum.create.client.mixin;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.commands.SuggestionBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Exposes the inherited {@code commandSuggestions} field of
 * {@link ClientCommonPacketListenerImpl} through its public getter, which IS a
 * declared member of the parent class. A plain @Shadow field on a mixin targeting
 * ClientPacketListener cannot resolve this field (it is declared on the parent,
 * and Mixin's attachFields searches only the target class) — without a refmap the
 * apply fails with "No refMap loaded" (crash r107/r108). The @Shadow method is
 * remapped by the Mixin AP at compile time, so this stays remap-safe in production.
 *
 * <p>Cast site: {@code ((CommandSuggestionsGetterMixin) (Object) listener).commandSuggestions()}
 * in {@link ClientPacketListenerMixin#create$getBox()} — at runtime the mixin is merged
 * into the listener instance, so the cast succeeds after apply.
 */
@Mixin(ClientCommonPacketListenerImpl.class)
public class CommandSuggestionsGetterMixin {
    @Shadow
    public SuggestionBox commandSuggestions() {
        throw new AssertionError("unmapped");
    }
}