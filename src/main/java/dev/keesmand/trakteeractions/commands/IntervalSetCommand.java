package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.keesmand.trakteeractions.TrakteerActionsMod;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public class IntervalSetCommand implements Command<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        int interval = IntegerArgumentType.getInteger(context, "interval");
        int oldInterval = TrakteerActionsMod.OPERATION_CONFIG.getInterval();

        if (oldInterval == interval) {
            context.getSource().sendFailure(Component.nullToEmpty("Same interval, nothing changed"));
            return 0;
        }

        TrakteerActionsMod.OPERATION_CONFIG.setInterval(interval);

        context.getSource().sendSuccess(() -> Component.nullToEmpty(String.format("Set interval to %ds", interval)), true);

        return SINGLE_SUCCESS;
    }
}
