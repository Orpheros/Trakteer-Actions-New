# Yarn -> Mojang (official) mapping reference for MC 1.21.11 / 26.3

Build now uses `loom.officialMojangMappings()`. Rename every Yarn symbol in src/ to the Mojang
name below. Mapped jar to verify anything not listed:
`~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged/1.21.11-loom.mappings.1_21_11.layered+hash.253056520-v2/minecraft-merged-1.21.11-loom.mappings.1_21_11.layered+hash.253056520-v2.jar`
Inspect with: `javap -cp "$JAR" <fqcn>`

## Classes (import changes)
| Yarn | Mojang |
|---|---|
| net.minecraft.nbt.NbtCompound | net.minecraft.nbt.CompoundTag |
| net.minecraft.nbt.NbtElement | net.minecraft.nbt.Tag |
| net.minecraft.nbt.NbtList | net.minecraft.nbt.ListTag |
| net.minecraft.nbt.NbtIo | net.minecraft.nbt.NbtIo (same) |
| net.minecraft.nbt.NbtSizeTracker | net.minecraft.nbt.NbtAccounter |
| net.minecraft.server.MinecraftServer | net.minecraft.server.MinecraftServer (same) |
| net.minecraft.server.PlayerManager | net.minecraft.server.players.PlayerList |
| net.minecraft.server.PlayerConfigEntry | net.minecraft.server.players.NameAndId |
| net.minecraft.server.network.ServerPlayerEntity | net.minecraft.server.level.ServerPlayer |
| net.minecraft.server.command.CommandManager | net.minecraft.commands.Commands |
| net.minecraft.server.command.ServerCommandSource | net.minecraft.commands.CommandSourceStack |
| net.minecraft.command.CommandSource | net.minecraft.commands.CommandSource (same name, pkg net.minecraft.commands) |
| net.minecraft.text.Text | net.minecraft.network.chat.Component |
| net.minecraft.text.MutableText | net.minecraft.network.chat.MutableComponent |
| net.minecraft.text.Style | net.minecraft.network.chat.Style |
| net.minecraft.text.ClickEvent | net.minecraft.network.chat.ClickEvent |
| net.minecraft.util.Formatting | net.minecraft.ChatFormatting |
| net.minecraft.util.WorldSavePath | net.minecraft.world.level.storage.LevelResource |
| net.minecraft.world.rule.GameRules | net.minecraft.world.level.gamerules.GameRules |
| net.minecraft.registry.DynamicRegistryManager | net.minecraft.core.RegistryAccess |
| net.minecraft.registry.RegistryWrapper | net.minecraft.core.HolderLookup (RegistryWrapper.WrapperLookup -> HolderLookup.Provider) |

## Methods / members
- Text.of(str) -> Component.nullToEmpty(str)   (Component has no `of`; use nullToEmpty for plain strings)
- Text.literal(str) -> Component.literal(str)
- `.formatted(Formatting.RED)` -> `.withStyle(ChatFormatting.RED)`
- MinecraftServer.getPlayerManager() -> getPlayerList()
- PlayerManager.getPlayer(uuid|name) -> PlayerList.getPlayer(uuid|name) (same)
- MinecraftServer.getUserCache()/getApiServices().nameToIdCache() -> services().nameToIdCache()  (returns UserNameToIdResolver)
- UserNameToIdResolver.getByUuid(uuid) -> get(uuid) returns Optional<NameAndId>
- NameAndId.id() / .name()  (was PlayerConfigEntry.id()/name())
- GameProfile stays (authlib). new GameProfile(uuid, name); .id(); .name()
- MinecraftServer.getTicks() -> getTickCount()  (VERIFY in jar)
- MinecraftServer.getOverworld() -> overworld()
- ServerLevel.getGameRules() -> getGameRules() (same)
- GameRules rule constant: GameRules.SEND_COMMAND_FEEDBACK (type GameRule<Boolean>)
- GameRules.getValue(rule) -> get(rule);  setValue(rule,v,server) -> set(rule, v, server)
- MinecraftServer.getCommandManager() -> getCommands()
- CommandManager.executeWithPrefix(src,cmd) / parseAndExecute -> Commands.performPrefixedCommand(src, cmd)
- MinecraftServer.getCommandSource() -> createCommandSourceStack()
- CommandManager.literal/argument -> Commands.literal/argument
- CommandManager.requirePermissionLevel(OWNERS_CHECK) -> Commands.hasPermission(Commands.LEVEL_OWNERS)
- CommandManager.OWNERS_CHECK -> Commands.LEVEL_OWNERS (type PermissionCheck)
- Runtime op check: source.hasPermissionLevel(4) -> Commands.LEVEL_OWNERS.check(source.permissions())
  player.hasPermissionLevel(4) -> Commands.LEVEL_OWNERS.check(player.permissions())
  (PermissionCheck.check(PermissionSet); CommandSourceStack.permissions(); ServerPlayer.permissions())
- CommandSourceStack.sendFeedback(supplier, bool) -> sendSuccess(supplier, bool)
- CommandSourceStack.sendError(text) -> sendFailure(text)
- CommandSourceStack.getPlayer() -> getPlayer() (same)
- ServerPlayer.sendMessage(text, bool) -> sendSystemMessage(text) or sendSystemMessage(text, overlay)
- Style.withClickEvent(ClickEvent) (same)
- new ClickEvent.CopyToClipboard(apiKey) (same)
- NBT getters: getIntOr(k,def), getStringOr(k,def), getBooleanOr(k,def), getListOrEmpty(k), getCompoundOrEmpty(k)
- NbtIo.writeCompressed(CompoundTag, Path) / readCompressed(InputStream, NbtAccounter) ; NbtAccounter.unlimitedHeap()  (VERIFY)
- MinecraftServer.getSavePath(WorldSavePath.ROOT) -> getWorldPath(LevelResource.ROOT)
- server.getRegistryManager() -> registryAccess()  (RegistryAccess.Frozen)
- PersistentState: Mojang name is SavedData. Since mod only used markDirty()/writeNbt helper and
  manual NBT, EASIEST: drop the `extends PersistentState/SavedData` entirely and keep markDirty() as
  a no-op (or remove calls). VERIFY there are no other PersistentState uses. The mod writes/reads its
  own .nbt file, so SavedData registration is not needed.

## Command registration entrypoint
CommandRegistrationCallback.EVENT lambda params (dispatcher, registryAccess, environment): the fabric
callback types are unchanged by mappings. Keep as-is.

## fabric.mod.json / mixins.json
- mixins.json compatibilityLevel: JAVA_21 is fine (Fabric API uses JAVA_25; keep 21 unless build complains).
- No refmap needed: with Mojang mappings + fabric-loom-remap the jar manifest will say
  `Fabric-Mapping-Namespace: official`, matching the 26.3 server.
