package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import dev.keesmand.trakteeractions.TrakteerActionsMod;
import dev.keesmand.trakteeractions.config.UserSettings;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

public class StatusCommand implements Command<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.nullToEmpty("This command can only be run as player"));
            return 0;
        }

        UserSettings settings = TrakteerActionsMod.OPERATION_CONFIG.getUserSettings(player);
        if (settings == null) {
            context.getSource().sendSuccess(() -> Component.nullToEmpty("Not configured"), false);
            return 0;
        }

        String message = String.format("[%s] status", TrakteerActionsMod.MOD_METADATA.getName()) +
                String.format("\nAPI key verified: %s", settings.isVerified() ? "yes" : "no") +
                String.format("\nPolling enabled: %s", settings.isEnabled() ? "yes" : "no");
        context.getSource().sendSuccess(() -> Component.nullToEmpty(message), false);

        return SINGLE_SUCCESS;
    }
}
