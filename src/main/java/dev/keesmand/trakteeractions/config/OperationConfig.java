package dev.keesmand.trakteeractions.config;

import dev.keesmand.trakteeractions.TrakteerActionsMod;
import dev.keesmand.trakteeractions.model.OperationMode;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OperationConfig {
    private final List<UserSettings> userSettingsList;
    private int interval;
    private OperationMode mode;

    public OperationConfig(int interval, OperationMode mode, List<UserSettings> userSettingsList) {
        this.interval = interval;
        this.mode = mode;
        this.userSettingsList = userSettingsList;
    }

    public static OperationConfig fromNbt(CompoundTag nbt) {
        int interval = nbt.getIntOr("interval", 10);
        String mode = nbt.getStringOr("mode", OperationMode.real.name());
        List<UserSettings> userSettingsList = new ArrayList<>();
        ListTag nbtUserSettingsList = nbt.getListOrEmpty("userSettings");
        for (Tag userSettingsElement : nbtUserSettingsList) {
            UserSettings userSettings = UserSettings.fromNbt((CompoundTag) userSettingsElement);
            userSettingsList.add(userSettings);
        }
        return new OperationConfig(interval, OperationMode.valueOf(mode), userSettingsList);
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public OperationMode getMode() {
        return mode;
    }

    public void setMode(OperationMode mode) {
        this.mode = mode;
        TrakteerActionsMod.initializeDonations();
    }

    public void setApiKey(ServerPlayer player, String apiKey) throws Exception {
        setApiKey(player.getUUID(), apiKey);
    }

    public void setApiKey(UUID uuid, String apiKey) throws Exception {
        if (apiKey != null && !apiKey.isEmpty() && apiKeyInUse(apiKey))
            throw new Exception("apiKey can only be linked to 1 account");

        UserSettings userSettings = getUserSettings(uuid);

        if (userSettings == null) {
            userSettings = new UserSettings(uuid, apiKey);
            userSettingsList.add(userSettings);
        } else {
            userSettings.setApiKey(apiKey);
        }
    }

    public void setEnabled(ServerPlayer player, boolean enabled) {
        setEnabled(player.getUUID(), enabled);
    }

    public void setEnabled(UUID uuid, boolean enabled) {
        UserSettings userSettings = getUserSettings(uuid);

        if (userSettings == null) {
            userSettings = new UserSettings(uuid, "");
            userSettingsList.add(userSettings);
        }

        userSettings.setEnabled(enabled);
    }

    public boolean verify(ServerPlayer player) {
        return verify(player.getUUID());
    }

    public boolean verify(UUID uuid) {
        UserSettings userSettings = getUserSettings(uuid);
        if (userSettings == null) return false;
        return userSettings.verify();
    }

    public boolean isVerified(ServerPlayer player) {
        return isVerified(player.getUUID());
    }

    public boolean isVerified(UUID uuid) {
        UserSettings userSettings = getUserSettings(uuid);
        return userSettings != null && userSettings.isVerified();
    }

    public boolean isEnabled(ServerPlayer player) {
        return isEnabled(player.getUUID());
    }

    public boolean isEnabled(UUID uuid) {
        UserSettings userSettings = getUserSettings(uuid);
        return userSettings != null && userSettings.isEnabled();
    }

    public String getApiKey(ServerPlayer player) {
        return getApiKey(player.getUUID());
    }

    public String getApiKey(UUID uuid) {
        UserSettings userSettings = getUserSettings(uuid);
        if (userSettings == null) return null;
        return userSettings.getApiKey();
    }

    private boolean apiKeyInUse(String apiKey) {
        return userSettingsList.stream().anyMatch(us -> us.getApiKey().equals(apiKey));
    }

    public List<UserSettings> getUserSettingsList() {
        return userSettingsList;
    }

    public List<UserSettings> getReadyUserSettings() {
        return userSettingsList.stream().filter(UserSettings::ready).toList();
    }

    public UserSettings getUserSettings(ServerPlayer player) {
        return getUserSettings(player.getUUID());
    }

    public UserSettings getUserSettings(UUID uuid) {
        return userSettingsList.stream().filter(s -> s.uuid.equals(uuid)).findFirst().orElse(null);
    }

    public CompoundTag writeNbt(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        nbt.putInt("interval", interval);
        nbt.putString("mode", mode.name());

        ListTag userSettingList = new ListTag();
        for (UserSettings userSettings : userSettingsList) {
            CompoundTag userSettingCompound = new CompoundTag();
            userSettings.writeNbt(userSettingCompound, registryLookup);
            userSettingList.add(userSettingCompound);
        }
        nbt.put("userSettings", userSettingList);
        return nbt;
    }

    public void save(File settingsFile, RegistryAccess.Frozen registryManager) {
        // mirror the old PersistentState.toNbt wrapper so readOperationConfig can read "data"
        CompoundTag data = new CompoundTag();
        data.put("data", writeNbt(new CompoundTag(), registryManager));

        try {
            NbtIo.writeCompressed(data, settingsFile.toPath());
        } catch (IOException e) {
            TrakteerActionsMod.LOGGER.error("Could not save data {}", this, e);
        }
    }
}
