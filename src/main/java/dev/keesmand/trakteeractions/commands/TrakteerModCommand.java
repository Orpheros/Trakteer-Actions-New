package dev.keesmand.trakteeractions.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;

public class TrakteerModCommand {
    public static LiteralCommandNode<CommandSourceStack> register() {
        LiteralCommandNode<CommandSourceStack> baseNode = Commands
                .literal("trakteermod")
                .executes(new InfoCommand())
                .build();

        LiteralCommandNode<CommandSourceStack> statusNode = Commands
                .literal("status")
                .executes(new StatusCommand())
                .build();

        LiteralCommandNode<CommandSourceStack> intervalNode = Commands
                .literal("interval")
                .requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
                .executes(new IntervalGetCommand())
                .then(Commands.argument("interval", IntegerArgumentType.integer())
                        .executes(new IntervalSetCommand())
                )
                .build();

        LiteralCommandNode<CommandSourceStack> modeNode = Commands
                .literal("mode")
                .requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
                .executes(new ModeGetCommand())
                .then(Commands.argument("mode", StringArgumentType.word())
                        .suggests(new ModeSetCommand())
                        .executes(new ModeSetCommand())
                )
                .build();

        LiteralCommandNode<CommandSourceStack> apiKeyNode = Commands
                .literal("apiKey")
                .executes(new ApiKeyGetCommand())
                .then(Commands.argument("api_key", StringArgumentType.word())
                        .executes(new ApiKeySetCommand())
                )
                .build();

        LiteralCommandNode<CommandSourceStack> enableNode = Commands
                .literal("enable")
                .executes(new EnableCommand())
                .build();

        LiteralCommandNode<CommandSourceStack> disableNode = Commands
                .literal("disable")
                .executes(new DisableCommand())
                .build();

        LiteralCommandNode<CommandSourceStack> reloadNode = Commands
                .literal("reload")
                .requires(Commands.hasPermission(Commands.LEVEL_OWNERS))
                .executes(new ReloadCommand())
                .build();

        baseNode.addChild(statusNode);
        baseNode.addChild(intervalNode);
        baseNode.addChild(modeNode);
        baseNode.addChild(apiKeyNode);
        baseNode.addChild(enableNode);
        baseNode.addChild(disableNode);
        baseNode.addChild(reloadNode);

        return baseNode;
    }
}
