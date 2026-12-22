package dev.chastiefol.network;

import dev.chastiefol.ChastiefolMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ChastiefolMod.MOD_ID, "main"),
            () -> VERSION,
            VERSION::equals,
            VERSION::equals
    );

    private static boolean registered;

    private ModNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, ChangeFormPacket.class, ChangeFormPacket::encode, ChangeFormPacket::decode, ChangeFormPacket::handle);
        CHANNEL.registerMessage(1, ToggleFlightPacket.class, ToggleFlightPacket::encode, ToggleFlightPacket::decode, ToggleFlightPacket::handle);
    }
}
