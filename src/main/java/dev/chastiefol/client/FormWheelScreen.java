package dev.chastiefol.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.chastiefol.ChastiefolMod;
import dev.chastiefol.content.ChastiefolForms;
import dev.chastiefol.content.ModContent;
import dev.chastiefol.item.ChastiefolItem;
import dev.chastiefol.network.ChangeFormPacket;
import dev.chastiefol.network.ModNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class FormWheelScreen extends Screen {
    private static final int SLOTS = ChastiefolForms.ALL.size();
    private static final ResourceLocation WHEEL = new ResourceLocation(ChastiefolMod.MOD_ID, "textures/gui/form_wheel.png");

    private int hovered = -1;
    private int currentForm;
    private boolean committed;
    private boolean captureMouseOnClose;

    public FormWheelScreen() {
        super(Component.translatable("screen.chastiefol.wheel"));
    }

    @Override
    protected void init() {
        super.init();
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = minecraft.player == null ? ItemStack.EMPTY : minecraft.player.getMainHandItem();
        currentForm = held.is(ModContent.CHASTIEFOL.get()) ? ChastiefolItem.getFormIndex(held) : 0;
        captureMouseOnClose = minecraft.mouseHandler.isMouseGrabbed();
        minecraft.mouseHandler.releaseMouse();
        double mouseX = minecraft.mouseHandler.xpos() * width / minecraft.getWindow().getScreenWidth();
        double mouseY = minecraft.mouseHandler.ypos() * height / minecraft.getWindow().getScreenHeight();
        if (mouseX < 0 || mouseX > width || mouseY < 0 || mouseY > height) {
            mouseX = width / 2.0;
            mouseY = height / 2.0;
        }
        updateHover(mouseX, mouseY);
    }

    @Override
    public void tick() {
        super.tick();
        Minecraft minecraft = Minecraft.getInstance();
        ItemStack held = minecraft.player == null ? ItemStack.EMPTY : minecraft.player.getMainHandItem();
        if (minecraft.player == null || !held.is(ModContent.CHASTIEFOL.get())) {
            onClose();
            return;
        }
        // Keep the wheel open until the configured key is actually released.
        // keyReleased() commits the hovered form and closes the screen.
    }

    private void commitSelection() {
        if (committed) return;
        committed = true;
        if (hovered >= 0 && hovered != currentForm) {
            ModNetwork.CHANNEL.sendToServer(new ChangeFormPacket(hovered));
        }
    }

    private void updateHover(double mouseX, double mouseY) {
        double dx = mouseX - width / 2.0;
        double dy = height / 2.0 - mouseY;
        if (Math.sqrt(dx * dx + dy * dy) < 42) {
            hovered = -1;
            return;
        }
        double angle = Math.atan2(dx, dy);
        if (angle < 0) angle += Math.PI * 2.0;
        hovered = Mth.floor((angle + Math.PI / SLOTS) / (Math.PI * 2.0 / SLOTS)) % SLOTS;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        updateHover(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            updateHover(mouseX, mouseY);
            commitSelection();
            onClose();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            committed = true;
            onClose();
        }
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (keyCode == ModKeybinds.OPEN_WHEEL.getKey().getValue()) {
            commitSelection();
            onClose();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        if (captureMouseOnClose) Minecraft.getInstance().mouseHandler.grabMouse();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x9907100d);
        updateHover(mouseX, mouseY);
        int size = Math.min(268, Math.min(width - 24, height - 58));
        int x = (width - size) / 2;
        int y = (height - size) / 2 - 8;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(WHEEL, x, y, 0, 0, size, size, 512, 512);
        RenderSystem.disableBlend();

        float centerX = width / 2.0f;
        float centerY = (height - 16) / 2.0f - 8;
        for (int slot = 0; slot < SLOTS; slot++) {
            double angle = -Math.PI / 2.0 + slot * Math.PI / 4.0;
            int labelX = Math.round(centerX + (float) Math.cos(angle) * size * 0.32f);
            int labelY = Math.round(centerY + (float) Math.sin(angle) * size * 0.32f);
            Component label = Component.translatable("form.chastiefol." + ChastiefolForms.get(slot).id());
            Component clippedLabel = Component.literal(font.substrByWidth(label, Math.max(34, size / 4)).getString());
            graphics.drawCenteredString(font, clippedLabel, labelX, labelY, slot == hovered ? 0xffffffff : 0xffe8efda);
        }
        float slotAngle = (float) (-Math.PI / 2.0 + Math.max(0, hovered) * Math.PI / 4.0);
        int markerX = Math.round(centerX + (float) Math.cos(slotAngle) * size * 0.435f);
        int markerY = Math.round(centerY + (float) Math.sin(slotAngle) * size * 0.435f);
        if (hovered >= 0) {
            graphics.fill(markerX - 6, markerY - 6, markerX + 7, markerY + 7, 0xaafff0b0);
            graphics.fill(markerX - 3, markerY - 3, markerX + 4, markerY + 4, 0xffffefad);
        }

        String title = hovered >= 0
                ? Component.translatable("form.chastiefol." + ChastiefolForms.get(hovered).id()).getString()
                : Component.translatable("screen.chastiefol.select").getString();
        graphics.drawCenteredString(font, Component.literal(title).withStyle(ChatFormatting.BOLD), Math.round(centerX), Math.round(centerY) - 4, 0xfff6f1d9);
        graphics.drawCenteredString(font, Component.translatable("screen.chastiefol.current",
                Component.translatable("form.chastiefol." + ChastiefolForms.get(currentForm).id())),
                Math.round(centerX), Math.round(centerY) + 11, 0xffc6d8c8);
        graphics.drawCenteredString(font, Component.translatable("screen.chastiefol.hint"), width / 2, height - 22, 0xffd2dfd5);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
