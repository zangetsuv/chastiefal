package dev.chastiefol.content;

import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.entity.SpiritBladeEntity;
import dev.chastiefol.item.ChastiefolItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModContent {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ChastiefolMod.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ChastiefolMod.MOD_ID);

    public static final RegistryObject<Item> CHASTIEFOL = ITEMS.register("chastiefol",
            () -> new ChastiefolItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SPIRIT_BLADE_ITEM = ITEMS.register("spirit_blade",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<EntityType<SpiritBladeEntity>> SPIRIT_BLADE = ENTITY_TYPES.register("spirit_blade",
            () -> EntityType.Builder.<SpiritBladeEntity>of(SpiritBladeEntity::new, MobCategory.MISC)
                    .sized(0.3f, 0.3f).noSummon().noSave().clientTrackingRange(8).updateInterval(1)
                    .build("spirit_blade"));

    private ModContent() {}

    @Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class CreativeTabs {
        private CreativeTabs() {}

        @SubscribeEvent
        public static void addToCombatTab(BuildCreativeModeTabContentsEvent event) {
            if (event.getTabKey() == CreativeModeTabs.COMBAT) event.accept(CHASTIEFOL);
        }
    }
}
