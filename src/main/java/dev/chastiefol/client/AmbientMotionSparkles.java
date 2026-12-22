package dev.chastiefol.client;

import dev.chastiefol.ChastiefolMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Ambient, non-interactive sparkles around the player.
 * The effect is purely cosmetic and is not tied to abilities or equipment.
 */
@Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID, value = Dist.CLIENT)
public final class AmbientMotionSparkles {
    private AmbientMotionSparkles() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Player player = event.player;
        if (!player.level().isClientSide || player.isInvisible() || player.isSpectator()) return;

        var random = player.getRandom();
        double horizontalSpeed = player.getDeltaMovement().horizontalDistanceSqr();

        if (player.onGround() && horizontalSpeed > 0.0025 && player.tickCount % 6 == 0) {
            for (int i = 0; i < 2; i++) {
                double x = player.getX() + (random.nextDouble() - 0.5) * 0.8;
                double y = player.getY() + 0.12 + random.nextDouble() * 0.65;
                double z = player.getZ() + (random.nextDouble() - 0.5) * 0.8;
                player.level().addParticle(ParticleTypes.WAX_ON, x, y, z,
                        (random.nextDouble() - 0.5) * 0.012,
                        0.012 + random.nextDouble() * 0.012,
                        (random.nextDouble() - 0.5) * 0.012);
            }
        }

        // A sparse idle sparkle keeps the effect subtle when standing still.
        if (horizontalSpeed <= 0.0025 && player.tickCount % 22 == 0 && random.nextBoolean()) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = 0.35 + random.nextDouble() * 0.35;
            double x = player.getX() + Math.cos(angle) * radius;
            double y = player.getY() + 0.45 + random.nextDouble() * 1.0;
            double z = player.getZ() + Math.sin(angle) * radius;
            player.level().addParticle(ParticleTypes.ENCHANT, x, y, z,
                    0.0, 0.025, 0.0);
        }
    }
}
