package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

import static dev.keesmand.trakteeractions.TrakteerActionsMod.OPERATION_CONFIG;

public class ApiKeySetCommand implements Command<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.nullToEmpty("This command can only be run as player"));
            return 0;
        }

        String apiKey = StringArgumentType.getString(context, "api_key");
        String currentApiKey = OPERATION_CONFIG.getApiKey(player);

        if (currentApiKey != null && currentApiKey.equals(apiKey)) {
            context.getSource().sendSuccess(() -> Component.nullToEmpty("API key already set, verifying..."), false);
            boolean result = OPERATION_CONFIG.verify(player);
            if (result) {
                context.getSource().sendSuccess(() -> Component.nullToEmpty("API key verified!"), false);
            } else {
                context.getSource().sendFailure(Component.nullToEmpty("API key verification failed"));
            }
            return 0;
        }

        try {
            OPERATION_CONFIG.setApiKey(player, apiKey);
        } catch (Exception e) {
            context.getSource().sendFailure(Component.nullToEmpty(String.format("Error: %s", e.getMessage())));
            return 0;
        }

        boolean verified = OPERATION_CONFIG.verify(player);

        if (!verified) {
            context.getSource().sendFailure(Component.nullToEmpty("API key verification failed"));

            try {
                OPERATION_CONFIG.setApiKey(player, "");
            } catch (Exception ignored) {
            }

            return 0;
        }

        context.getSource().sendSuccess(() -> Component.nullToEmpty("API key set"), false);

        return SINGLE_SUCCESS;
    }
}
