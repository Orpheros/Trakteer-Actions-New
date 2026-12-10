package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import dev.keesmand.trakteeractions.TrakteerActionsMod;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public class InfoCommand implements Command<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.nullToEmpty(String.format("Running Trakteer Functions v%s",
                TrakteerActionsMod.MOD_METADATA.getVersion().getFriendlyString())), false);

        if (Commands.LEVEL_OWNERS.check(context.getSource().permissions())) {
            int activeUsers = TrakteerActionsMod.OPERATION_CONFIG.getReadyUserSettings().size();
            context.getSource().sendSuccess(
                    () -> Component.nullToEmpty(TrakteerActionsMod.isObstructed()
                                    ? "Mod disabled due to bad config."
                                    : String.format("Polling for %d users", activeUsers)
                            ),
                    false);
        }

        return SINGLE_SUCCESS;
    }
}
