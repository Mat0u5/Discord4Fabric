package me.reimnop.d4f.utils;

import net.minecraft.server.network.ServerPlayerEntity;

public final class Compatibility {
    private Compatibility() {}

    public static final String DREXHD_VANISH_ID = "vanish";

    public static boolean isPlayerVanished(ServerPlayerEntity player) {
        return (Utils.isModLoaded(DREXHD_VANISH_ID) && me.drex.vanish.api.VanishAPI.isVanished(player));
    }
    public static boolean isVanishModLoaded() {
        return Utils.isModLoaded(DREXHD_VANISH_ID);
    }
}
