package com.zurrtum.create.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.ParseResults;
import com.zurrtum.create.client.flywheel.impl.FlwCommands;
import com.zurrtum.create.client.infrastructure.command.AllCommands;
import com.zurrtum.create.client.infrastructure.command.ClientCommand;
import com.zurrtum.create.client.ponder.command.PonderCommands;
import com.zurrtum.create.foundation.blockEntity.SyncedBlockEntity;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    // 26.4: The `commands` CommandDispatcher field was replaced by `commandSuggestions` (SuggestionBox).
    // Register client commands lazily on first sendCommand. Field/method access goes through
    // Mixin @Shadow members so the names are remapped correctly in a release (production)
    // environment; plain string reflection would not be remapped.

    @Shadow
    private net.minecraft.commands.SuggestionBox commandSuggestions;

    @Shadow
    private net.minecraft.client.multiplayer.ClientSuggestionContext suggestionsProvider;

    @org.spongepowered.asm.mixin.Unique
    private boolean create$commandsRegistered = false;

    @Inject(method = "sendCommand(Ljava/lang/String;)V", at = @At("HEAD"))
    private void create$registerCommandsOnFirstUse(String command, CallbackInfo ci) {
        if (create$commandsRegistered) {
            return;
        }
        create$commandsRegistered = true;
        net.minecraft.commands.SuggestionBox box = commandSuggestions;
        if (box == null) {
            return;
        }
        com.mojang.brigadier.CommandDispatcher<SuggestionContext> dispatcher = create$getDispatcher(box);
        if (dispatcher != null) {
            FlwCommands.registerClientCommands(dispatcher);
            PonderCommands.registerClient(dispatcher);
            AllCommands.registerClient(dispatcher);
        }
    }

    // 26.4: sendCommand parses via SuggestionBox.parse which returns a Result exposing
    // parseResults(). Parse the command here, and if the resolved node is a Create
    // ClientCommand, run it locally and cancel the network send.
    @Inject(method = "sendCommand(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void create$interceptClientCommand(String commandString, CallbackInfo ci) {
        net.minecraft.commands.SuggestionBox box = commandSuggestions;
        if (box == null) {
            return;
        }
        net.minecraft.commands.suggestions.SuggestionContext provider = suggestionsProvider;
        net.minecraft.commands.SuggestionBox.Result result = box.parse(commandString, provider);
        ParseResults<SuggestionContext> parseResults = result.parseResults();
        if (parseResults != null) {
            ClientCommand clientCommand = create$clientCommandFor(parseResults);
            if (clientCommand != null) {
                clientCommand.run(parseResults, commandString);
                ci.cancel();
            }
        }
    }

    @org.spongepowered.asm.mixin.Unique
    private static ClientCommand create$clientCommandFor(ParseResults<SuggestionContext> parseResults) {
        com.mojang.brigadier.context.CommandContextBuilder<SuggestionContext> context = parseResults.getContext();
        // Literal/argument nodes registered via ClientCommand execute a ClientCommandMarker
        // that carries the original ClientCommand. Also handle a direct ClientCommand node.
        if (context.getCommand() instanceof ClientCommand.ClientCommandMarker marker) {
            return marker.command;
        }
        if (context.getCommand() instanceof ClientCommand clientCommand) {
            return clientCommand;
        }
        return null;
    }

    @org.spongepowered.asm.mixin.Unique
    private static com.mojang.brigadier.CommandDispatcher<SuggestionContext> create$getDispatcher(
        net.minecraft.commands.SuggestionBox box
    ) {
        // `dispatcher` is a protected field on CommandBox; access it through the
        // CommandBoxAccessorMixin generated on CommandBox (remapped in production).
        return ((CommandBoxAccessor<SuggestionContext>) box).create$getDispatcher();
    }

    @WrapOperation(method = "lambda$handleBlockEntityData$0(Lnet/minecraft/network/protocol/game/ClientboundBlockEntityDataPacket;Lnet/minecraft/world/level/block/entity/BlockEntity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/world/level/storage/ValueInput;)V"))
    private void onDataPacket(BlockEntity blockEntity, ValueInput input, Operation<Void> original) {
        if (blockEntity instanceof SyncedBlockEntity syncedBlockEntity) {
            syncedBlockEntity.onDataPacket(input);
        } else {
            original.call(blockEntity, input);
        }
    }
}
