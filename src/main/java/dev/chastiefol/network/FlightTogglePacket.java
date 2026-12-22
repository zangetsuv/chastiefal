package dev.chastiefol.network;

import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.content.ModContent;
import dev.chastiefol.item.ChastiefolItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record FlightTogglePacket() {
    private static final String FLIGHT_TAG = ChastiefolMod.MOD_ID + ".spear_flight";
    private static final String PREVIOUS_MAY_FLY_TAG = ChastiefolMod.MOD_ID + ".previous_may_fly";

    public static void encode(FlightTogglePacket message, FriendlyByteBuf buffer) {}

    public static FlightTogglePacket decode(FriendlyByteBuf buffer) {
        return new FlightTogglePacket();
    }

    public static void handle(FlightTogglePacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.getMainHandItem().is(ModContent.CHASTIEFOL.get())
                    || ChastiefolItem.getFormIndex(player.getMainHandItem()) != 0
                    || player.isCreative() || player.isSpectator() || player.isPassenger() || player.isFallFlying()
                    || player.getCooldowns().isOnCooldown(ModContent.CHASTIEFOL.get())) return;

            player.getCooldowns().addCooldown(ModContent.CHASTIEFOL.get(), 8);
            boolean enabled = !player.getPersistentData().getBoolean(FLIGHT_TAG);
            if (enabled) {
                player.getPersistentData().putBoolean(PREVIOUS_MAY_FLY_TAG, player.getAbilities().mayfly);
            }
            player.getPersistentData().putBoolean(FLIGHT_TAG, enabled);
            player.setNoGravity(enabled);
            if (enabled) {
                player.setOnGround(false);
                player.getAbilities().mayfly = true;
                player.getAbilities().flying = true;
                player.getAbilities().setFlyingSpeed(0.08f);
                player.onUpdateAbilities();
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.chastiefol.flight_on"), true);
            } else {
                player.getAbilities().flying = false;
                player.getAbilities().mayfly = player.getPersistentData().getBoolean(PREVIOUS_MAY_FLY_TAG);
                player.getAbilities().setFlyingSpeed(0.05f);
                player.onUpdateAbilities();
                player.setDeltaMovement(player.getDeltaMovement().multiply(1.0, 0.35, 1.0));
                player.hurtMarked = true;
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.chastiefol.flight_off"), true);
            }
        });
        context.setPacketHandled(true);
    }
}
