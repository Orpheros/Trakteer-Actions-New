package dev.keesmand.trakteeractions.config;

import dev.keesmand.trakteeractions.util.Web;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;

import java.util.UUID;

public class UserSettings {
    public final UUID uuid;
    private String apiKey;
    private boolean enabled;
    private boolean verified;

    public UserSettings(UUID uuid, String apiKey) {
        this.uuid = uuid;
        this.apiKey = apiKey;
        this.verified = false;
    }

    public static UserSettings fromNbt(CompoundTag nbt) {
        UUID uuid = UUID.fromString(nbt.getStringOr("uuid", ""));
        String apiKey = nbt.getStringOr("apiKey", "");
        boolean enabled = nbt.getBooleanOr("enabled", false);
        UserSettings setting = new UserSettings(uuid, apiKey);
        setting.setEnabled(enabled);
        return setting;
    }

    public String getApiKey() {
        return this.apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
        verified = false;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isVerified() {
        return this.verified;
    }

    public boolean verify() {
        if (this.apiKey == null || this.apiKey.isEmpty()) return false;
        this.verified = Web.verifyApiKey(this);
        return this.verified;
    }

    public boolean ready() {
        return enabled && verified;
    }

    public CompoundTag writeNbt(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        nbt.putString("uuid", this.uuid.toString());
        nbt.putString("apiKey", this.apiKey);
        nbt.putBoolean("enabled", this.enabled);
        return nbt;
    }
}
