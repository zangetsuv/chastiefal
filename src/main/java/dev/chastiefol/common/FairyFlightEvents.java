package dev.chastiefol.common;

import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.content.ModContent;
import dev.chastiefol.network.ToggleFlightPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID)
public final class FairyFlightEvents {
    private FairyFlightEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player)) return;

        if (!ToggleFlightPacket.isFlightActive(player)) return;

        boolean holdingChastiefol = player.getMainHandItem().is(ModContent.CHASTIEFOL.get())
                || player.getOffhandItem().is(ModContent.CHASTIEFOL.get());
        if (!holdingChastiefol || player.isPassenger() || player.isSpectator() || player.isCreative()) {
            ToggleFlightPacket.disableFlight(player);
        }
    }
}
