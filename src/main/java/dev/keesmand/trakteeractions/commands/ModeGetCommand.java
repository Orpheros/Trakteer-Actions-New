package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import dev.keesmand.trakteeractions.TrakteerActionsMod;
import dev.keesmand.trakteeractions.model.OperationMode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public class ModeGetCommand implements Command<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        OperationMode mode = TrakteerActionsMod.OPERATION_CONFIG.getMode();

        context.getSource().sendSuccess(
                () -> Component.nullToEmpty(String.format("Mode is %s", mode.name())),
                false);

        return SINGLE_SUCCESS;
    }
}
