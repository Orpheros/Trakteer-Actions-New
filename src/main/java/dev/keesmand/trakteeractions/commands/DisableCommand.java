package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

import static dev.keesmand.trakteeractions.TrakteerActionsMod.OPERATION_CONFIG;

public class DisableCommand implements Command<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.nullToEmpty("This command can only be run as player"));
            return 0;
        }

        boolean oldValue = OPERATION_CONFIG.isEnabled(player);
        if (!oldValue) {
            context.getSource().sendFailure(Component.nullToEmpty("Polling is already disabled for your account!"));
            return 0;
        }

        OPERATION_CONFIG.setEnabled(player, false);

        context.getSource().sendSuccess(() -> Component.nullToEmpty("Disabled polling."), false);

        return SINGLE_SUCCESS;
    }
}
