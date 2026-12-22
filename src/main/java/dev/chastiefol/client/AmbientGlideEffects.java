package dev.chastiefol.client;

import dev.chastiefol.ChastiefolMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Cosmetic ambient magic for ordinary elytra gliding.
 * This is deliberately visual-only: it does not change movement, damage,
 * collision, equipment, or any Chastiefol ability.
 */
@Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID, value = Dist.CLIENT)
public final class AmbientGlideEffects {
    private AmbientGlideEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Player player = event.player;
        if (!player.level().isClientSide || !player.isFallFlying() || player.isInvisible()) return;
        if (player.tickCount % 3 != 0) return;

        var random = player.getRandom();
        var look = player.getLookAngle();
        double backX = -look.x * 0.55;
        double backZ = -look.z * 0.55;
        double x = player.getX() + backX + (random.nextDouble() - 0.5) * 0.7;
        double y = player.getY() + 0.55 + random.nextDouble() * 0.8;
        double z = player.getZ() + backZ + (random.nextDouble() - 0.5) * 0.7;

        player.level().addParticle(ParticleTypes.COMPOSTER, x, y, z,
                -look.x * 0.025, 0.025 + random.nextDouble() * 0.025, -look.z * 0.025);

        if (random.nextBoolean()) {
            player.level().addParticle(ParticleTypes.WAX_ON, x, y, z,
                    (random.nextDouble() - 0.5) * 0.025, 0.015,
                    (random.nextDouble() - 0.5) * 0.025);
        }
    }
}
