package dev.chastiefol.common;

import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.content.ModContent;
import dev.chastiefol.item.ChastiefolItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID)
public final class SpearFlightEvents {
    private static final String FLIGHT_TAG = ChastiefolMod.MOD_ID + ".spear_flight";
    private static final String PREVIOUS_MAY_FLY_TAG = ChastiefolMod.MOD_ID + ".previous_may_fly";

    private SpearFlightEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (!player.getPersistentData().getBoolean(FLIGHT_TAG)) return;

        boolean validFlight = player.getMainHandItem().is(ModContent.CHASTIEFOL.get())
                && ChastiefolItem.getFormIndex(player.getMainHandItem()) == 0
                && player.isAlive() && !player.isPassenger() && !player.isFallFlying()
                && !player.isCreative() && !player.isSpectator();
        if (!validFlight) {
            stopFlight(player);
            return;
        }

        if (!player.isNoGravity()) player.setNoGravity(true);
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
        player.getAbilities().setFlyingSpeed(0.08f);
        if (player.tickCount % 10 == 0) player.onUpdateAbilities();
        player.fallDistance = 0;

        if (player.tickCount % 2 == 0) {
            player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                    player.getX(), player.getY() - 0.35, player.getZ(), 2, 0.2, 0.04, 0.2, 0.005);
            player.serverLevel().sendParticles(ParticleTypes.WAX_ON,
                    player.getX(), player.getY() - 0.45, player.getZ(), 1, 0.18, 0.05, 0.18, 0.01);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getPersistentData().getBoolean(FLIGHT_TAG)) {
            stopFlight(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer original && original.getPersistentData().getBoolean(FLIGHT_TAG)) {
            original.getPersistentData().putBoolean(FLIGHT_TAG, false);
            original.setNoGravity(false);
            original.getAbilities().flying = false;
            original.getAbilities().mayfly = original.getPersistentData().getBoolean(PREVIOUS_MAY_FLY_TAG);
            original.getAbilities().setFlyingSpeed(0.05f);
            original.onUpdateAbilities();
        }
        if (event.getEntity() instanceof ServerPlayer player && player.getPersistentData().getBoolean(FLIGHT_TAG)) {
            stopFlight(player);
        }
    }

    private static void stopFlight(ServerPlayer player) {
        player.getPersistentData().putBoolean(FLIGHT_TAG, false);
        player.setNoGravity(false);
        player.getAbilities().flying = false;
        player.getAbilities().mayfly = player.getPersistentData().getBoolean(PREVIOUS_MAY_FLY_TAG);
        player.getAbilities().setFlyingSpeed(0.05f);
        player.onUpdateAbilities();
    }
}
