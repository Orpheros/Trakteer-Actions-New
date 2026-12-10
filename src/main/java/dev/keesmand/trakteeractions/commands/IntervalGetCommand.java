package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import dev.keesmand.trakteeractions.TrakteerActionsMod;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public class IntervalGetCommand implements Command<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        int interval = TrakteerActionsMod.OPERATION_CONFIG.getInterval();

        context.getSource().sendSuccess(
                () -> Component.nullToEmpty(interval <= 0 ? "Interval is disabled" : String.format("Interval is %ds", interval)),
                false);

        return SINGLE_SUCCESS;
    }
}
