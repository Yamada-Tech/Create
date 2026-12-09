package com.zurrtum.create.client.infrastructure.command;


import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.zurrtum.create.client.foundation.utility.CameraAngleAnimationService;
import com.zurrtum.create.client.foundation.utility.CameraAngleAnimationService.Mode;
import com.zurrtum.create.client.foundation.utility.CameraAngleAnimationService.ModeArgument;
import net.minecraft.commands.suggestions.SuggestionContext;

public class CameraAngleCommand {
    public static LiteralArgumentBuilder<SuggestionContext> register() {
        return ClientCommand.literal("angle").then(ClientCommand.literal("yaw").then(ClientCommand.argument(
            "degrees", FloatArgumentType.floatArg(), context -> {
                CameraAngleAnimationService.setYawTarget(FloatArgumentType.getFloat(context, "degrees"));
                return Command.SINGLE_SUCCESS;
            }
        ))).then(ClientCommand.literal("pitch").then(ClientCommand.argument(
            "degrees", FloatArgumentType.floatArg(), context -> {
                CameraAngleAnimationService.setPitchTarget(FloatArgumentType.getFloat(context, "degrees"));
                return Command.SINGLE_SUCCESS;
            }
        ))).then(ClientCommand.literal("mode").then(ClientCommand.argument(
            // 26.4: StringRepresentableArgument is no longer a brigadier ArgumentType; parse manually.
            "mode", StringArgumentType.word(), context -> {
                CameraAngleAnimationService.setAnimationMode(Mode.valueOf(context.getArgument("mode", String.class)
                    .toUpperCase(java.util.Locale.ROOT)));
                return Command.SINGLE_SUCCESS;
            }
        ).then(ClientCommand.argument(
            "speed", FloatArgumentType.floatArg(0), context -> {
                CameraAngleAnimationService.setAnimationSpeed(FloatArgumentType.getFloat(context, "speed"));
                return Command.SINGLE_SUCCESS;
            }
        ))));
    }
}
