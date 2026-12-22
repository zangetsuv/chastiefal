package dev.chastiefol;

import dev.chastiefol.content.ModContent;
import dev.chastiefol.network.ModNetwork;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ChastiefolMod.MOD_ID)
public final class ChastiefolMod {
    public static final String MOD_ID = "chastiefol";

    public ChastiefolMod() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModContent.ITEMS.register(modBus);
        ModContent.ENTITY_TYPES.register(modBus);
        ModNetwork.register();
    }
}
