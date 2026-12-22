package dev.chastiefol.network;

import dev.chastiefol.content.ChastiefolForms;
import dev.chastiefol.content.ModContent;
import dev.chastiefol.item.ChastiefolItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ChangeFormPacket(int formIndex) {
    public static void encode(ChangeFormPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.formIndex());
    }

    public static ChangeFormPacket decode(FriendlyByteBuf buffer) {
        return new ChangeFormPacket(buffer.readVarInt());
    }

    public static void handle(ChangeFormPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || message.formIndex() < 0 || message.formIndex() >= ChastiefolForms.ALL.size()) return;
            var stack = player.getMainHandItem();
            if (!stack.is(ModContent.CHASTIEFOL.get())) return;
            if (ChastiefolItem.getFormIndex(stack) == message.formIndex()) return;

            ChastiefolItem.setForm(stack, message.formIndex());
            player.getCooldowns().addCooldown(ModContent.CHASTIEFOL.get(), 4);
            long animatableId = software.bernie.geckolib.animatable.GeoItem.getOrAssignId(stack, player.serverLevel());
            ((ChastiefolItem) stack.getItem()).triggerAnim(player, animatableId, "main", "transform");
            player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                    net.minecraft.sounds.SoundSource.PLAYERS, 0.55f, 0.8f + player.level().random.nextFloat() * 0.35f);
        });
        context.setPacketHandled(true);
    }
}
