package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.keesmand.trakteeractions.TrakteerActionsMod;
import dev.keesmand.trakteeractions.model.OperationMode;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

import static dev.keesmand.trakteeractions.TrakteerActionsMod.OPERATION_CONFIG;

public class ModeSetCommand implements Command<CommandSourceStack>, SuggestionProvider<CommandSourceStack> {
    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        String value = StringArgumentType.getString(context, "mode");
        if (Arrays.stream(OperationMode.values()).map(Enum::name).noneMatch(m -> m.equals(value))) {
            context.getSource().sendFailure(Component.nullToEmpty("Invalid mode!"));
            return 0;
        }

        OperationMode mode = OperationMode.valueOf(value);

        context.getSource().sendSuccess(() -> Component.nullToEmpty("Changing mode..."), false);

        OPERATION_CONFIG.setMode(mode);

        context.getSource().sendSuccess(() -> Component.nullToEmpty(String.format("%sSet mode to %s", TrakteerActionsMod.logPrefix, mode.name())), true);
        return SINGLE_SUCCESS;
    }

    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(
                Arrays.stream(OperationMode.values()).map(Enum::name),
                builder);
    }
}
