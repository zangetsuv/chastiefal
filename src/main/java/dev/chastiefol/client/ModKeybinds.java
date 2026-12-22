package dev.chastiefol.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.content.ModContent;
import dev.chastiefol.item.ChastiefolItem;
import dev.chastiefol.network.FlightTogglePacket;
import dev.chastiefol.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModKeybinds {
    private static final String CATEGORY = "key.categories.chastiefol";
    public static final KeyMapping OPEN_WHEEL = new KeyMapping("key.chastiefol.open_wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    private static boolean suppressWheelKey;
    private static boolean wheelKeyHeld;

    public static void beginWheelHold() {
        wheelKeyHeld = true;
        suppressWheelKey = true;
        OPEN_WHEEL.setDown(false);
    }

    public static void endWheelHold() {
        wheelKeyHeld = false;
        suppressWheelKey = false;
        OPEN_WHEEL.setDown(false);
    }
    private static boolean wasSpaceDown;
    private static long lastSpacePress;
    private static long lastFlightToggle;
    private static boolean localFlightActive;

    private ModKeybinds() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_WHEEL);
    }

    @Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() {}

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player == null) return;

            if (OPEN_WHEEL.consumeClick() && player.getMainHandItem().is(ModContent.CHASTIEFOL.get()) && minecraft.screen == null) {
                minecraft.setScreen(new FormWheelScreen());
            }

            boolean holdingSpear = player.getMainHandItem().is(ModContent.CHASTIEFOL.get());
            boolean flightForm = holdingSpear && ChastiefolItem.getFormIndex(player.getMainHandItem()) == 0;
            long now = System.currentTimeMillis();
            if (!flightForm) {
                wasSpaceDown = minecraft.options.keyJump.isDown();
                lastSpacePress = 0;
                lastFlightToggle = 0;
                if (localFlightActive) {
                    localFlightActive = false;
                    ModNetwork.CHANNEL.sendToServer(new FlightTogglePacket());
                }
                return;
            }

            boolean spaceDown = minecraft.options.keyJump.isDown();
            if (spaceDown && !wasSpaceDown && minecraft.screen == null) {
                boolean doubleTap = lastSpacePress != 0 && now - lastSpacePress < 300;
                if (doubleTap && !player.onGround() && now - lastFlightToggle > 500) {
                    localFlightActive = !localFlightActive;
                    lastFlightToggle = now;
                    lastSpacePress = 0;
                    ModNetwork.CHANNEL.sendToServer(new FlightTogglePacket());
                } else {
                    lastSpacePress = now;
                }
            }
            wasSpaceDown = spaceDown;

            if (localFlightActive && !player.getAbilities().flying && now - lastFlightToggle > 1200) {
                localFlightActive = false;
                lastSpacePress = 0;
            } else if (!localFlightActive && holdingSpear && player.getAbilities().flying && !player.isCreative() && !player.isSpectator()) {
                localFlightActive = true;
            }
        }
    }
}
