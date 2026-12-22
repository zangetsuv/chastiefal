package dev.chastiefol.network;

import dev.chastiefol.content.ModContent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ToggleFlightPacket() {
    private static final String FLIGHT_TAG = "ChastiefolFairyFlight";

    public static void encode(ToggleFlightPacket message, FriendlyByteBuf buffer) {
    }

    public static ToggleFlightPacket decode(FriendlyByteBuf buffer) {
        return new ToggleFlightPacket();
    }

    public static void handle(ToggleFlightPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.isCreative() || player.isSpectator()) return;

            boolean active = player.getPersistentData().getBoolean(FLIGHT_TAG);
            if (active) {
                disableFlight(player);
                return;
            }

            boolean holdingChastiefol = player.getMainHandItem().is(ModContent.CHASTIEFOL.get())
                    || player.getOffhandItem().is(ModContent.CHASTIEFOL.get());
            if (!holdingChastiefol || player.isPassenger()) return;

            player.getPersistentData().putBoolean(FLIGHT_TAG, true);
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
        });
        context.setPacketHandled(true);
    }

    public static void disableFlight(ServerPlayer player) {
        if (!player.getPersistentData().getBoolean(FLIGHT_TAG)) return;
        player.getPersistentData().remove(FLIGHT_TAG);
        player.getAbilities().flying = false;
        player.getAbilities().mayfly = false;
        player.onUpdateAbilities();
    }

    public static boolean isFlightActive(ServerPlayer player) {
        return player.getPersistentData().getBoolean(FLIGHT_TAG);
    }
}
