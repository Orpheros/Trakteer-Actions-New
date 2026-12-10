package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;

import static dev.keesmand.trakteeractions.TrakteerActionsMod.OPERATION_CONFIG;

public class ApiKeyGetCommand implements Command<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.nullToEmpty("This command can only be run as player"));
            return 0;
        }

        String apiKey = OPERATION_CONFIG.getApiKey(player);
        context.getSource().sendSuccess(
                () -> {
                    if (apiKey == null || apiKey.isEmpty()) return Component.nullToEmpty("No API key is set");
                    MutableComponent key = Component.literal("########")
                            .setStyle(Style.EMPTY.withClickEvent(new ClickEvent.CopyToClipboard(apiKey)));
                    return Component.literal("Click to copy API key to clipboard: ").append(key);
                },
                false);
        return SINGLE_SUCCESS;
    }
}
