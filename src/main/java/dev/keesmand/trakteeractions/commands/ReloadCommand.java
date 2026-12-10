package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.keesmand.trakteeractions.TrakteerActionsMod;
import dev.keesmand.trakteeractions.config.ConfigManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public class ReloadCommand implements Command<CommandSourceStack> {

    @Override
    public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();

        try {
            TrakteerActionsMod.ACTION_CONFIG = ConfigManager.readActionConfig();
            source.sendSuccess(() -> Component.nullToEmpty(TrakteerActionsMod.logPrefix + "New Actions config loaded successfully!"), true);
            return SINGLE_SUCCESS;
        } catch (Exception e) {
            TrakteerActionsMod.ACTION_CONFIG = null;
            source.sendFailure(Component.nullToEmpty(String.format("Error reloading config: %s\nMod disabled.", e)));
        }

        return 0;
    }
}
