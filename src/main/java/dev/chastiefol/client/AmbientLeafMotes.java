package dev.chastiefol.client;

import dev.chastiefol.ChastiefolMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Small environmental leaf motes near foliage.
 * Cosmetic only; does not interact with items, abilities, or gameplay.
 */
@Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID, value = Dist.CLIENT)
public final class AmbientLeafMotes {
    private AmbientLeafMotes() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (!player.level().isClientSide || player.isInvisible() || player.tickCount % 10 != 0) return;

        var random = player.getRandom();
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < 5; attempt++) {
            BlockPos leaf = origin.offset(random.nextInt(13) - 6,
                    random.nextInt(7) - 2, random.nextInt(13) - 6);
            if (!player.level().getBlockState(leaf).is(BlockTags.LEAVES)) continue;

            double x = leaf.getX() + random.nextDouble();
            double y = leaf.getY() - 0.1 + random.nextDouble() * 0.25;
            double z = leaf.getZ() + random.nextDouble();
            player.level().addParticle(ParticleTypes.COMPOSTER, x, y, z,
                    (random.nextDouble() - 0.5) * 0.012, -0.015,
                    (random.nextDouble() - 0.5) * 0.012);
        }
    }
}
