package dev.chastiefol.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.content.ModContent;
import dev.chastiefol.network.ModNetwork;
import dev.chastiefol.network.ToggleFlightPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModKeybinds {
    private static final String CATEGORY = "key.categories.chastiefol";
    public static final KeyMapping OPEN_WHEEL = new KeyMapping(
            "key.chastiefol.open_wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);

    private ModKeybinds() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_WHEEL);
    }

    @Mod.EventBusSubscriber(modid = ChastiefolMod.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private static boolean wasJumpDown;
        private static int lastJumpTapTick = -1000;

        private ClientEvents() {}

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player == null || minecraft.screen != null) {
                wasJumpDown = false;
                lastJumpTapTick = -1000;
                return;
            }

            if (OPEN_WHEEL.consumeClick()
                    && (player.getMainHandItem().is(ModContent.CHASTIEFOL.get())
                    || player.getOffhandItem().is(ModContent.CHASTIEFOL.get()))) {
                minecraft.setScreen(new FormWheelScreen());
            }

            boolean holdingChastiefol = player.getMainHandItem().is(ModContent.CHASTIEFOL.get())
                    || player.getOffhandItem().is(ModContent.CHASTIEFOL.get());
            boolean jumpDown = minecraft.options.keyJump.isDown();

            if (!holdingChastiefol) {
                wasJumpDown = jumpDown;
                lastJumpTapTick = -1000;
                return;
            }

            if (jumpDown && !wasJumpDown) {
                int now = player.tickCount;
                if (now - lastJumpTapTick <= 8) {
                    ModNetwork.CHANNEL.send(PacketDistributor.SERVER.noArg(), new ToggleFlightPacket());
                    lastJumpTapTick = -1000;
                } else {
                    lastJumpTapTick = now;
                }
            }
            wasJumpDown = jumpDown;
        }
    }
}
