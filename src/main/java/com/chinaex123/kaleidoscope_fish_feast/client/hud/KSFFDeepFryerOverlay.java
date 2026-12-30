package com.chinaex123.kaleidoscope_fish_feast.client.hud;

import com.chinaex123.kaleidoscope_fish_feast.blockentity.DeepFryerBlockEntity;
import com.chinaex123.kaleidoscope_fish_feast.config.KSFFClientConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class KSFFDeepFryerOverlay {

    /** 面板宽度。 */
    private static final int PANEL_WIDTH = 116;
    /** 面板高度。 */
    private static final int PANEL_HEIGHT = 34;
    /** 半透明外框颜色。 */
    private static final int COLOR_FRAME = 0x90FFFFFF;
    /** 半透明面板底色。 */
    private static final int COLOR_BACKGROUND = 0x50000000;
    /** 油量条空槽颜色。 */
    private static final int COLOR_EMPTY = 0x40FFFFFF;
    /** 油量条填充颜色（与油脂颜色一致）。 */
    private static final int COLOR_OIL = 0xFFFFB74D;
    /** 每刻淡入淡出步长（约 0.2 秒完成完整淡入或淡出）。 */
    private static final float FADE_SPEED = 0.25F;

    private static float alpha;
    private static int cachedOil;
    private static boolean hasCachedTarget;

    private KSFFDeepFryerOverlay() {
    }

    private static void reset() {
        alpha = 0.0F;
        cachedOil = 0;
        hasCachedTarget = false;
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!KSFFClientConfig.HUD_ENABLED.get()) {
            reset();
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null
                || minecraft.options.hideGui || minecraft.getDebugOverlay().showDebugScreen()) {
            reset();
            return;
        }
        DeepFryerBlockEntity fryer = resolveTarget(minecraft);
        float step = Math.min(1.0F, FADE_SPEED * deltaTracker.getRealtimeDeltaTicks());
        if (fryer != null) {
            cachedOil = fryer.getOil();
            hasCachedTarget = true;
            alpha = Math.min(1.0F, alpha + step);
        } else {
            alpha = Math.max(0.0F, alpha - step);
        }
        if (alpha <= 0.01F || !hasCachedTarget) {
            if (fryer == null) {
                reset();
            }
            return;
        }
        draw(graphics, minecraft, cachedOil);
    }

    private static DeepFryerBlockEntity resolveTarget(Minecraft minecraft) {
        HitResult hit = minecraft.hitResult;
        if (!(hit instanceof BlockHitResult blockHit)) {
            return null;
        }
        if (minecraft.level != null && minecraft.level.getBlockEntity(blockHit.getBlockPos()) instanceof DeepFryerBlockEntity fryer) {
            return fryer;
        }
        return null;
    }

    private static void draw(GuiGraphics graphics, Minecraft minecraft, int oil) {
        int centerX = graphics.guiWidth() / 2;
        int centerY = graphics.guiHeight() / 2;
        int x = centerX + 10;
        if (x + PANEL_WIDTH > graphics.guiWidth() - 2) {
            x = centerX - PANEL_WIDTH - 10;
        }
        int y = centerY - PANEL_HEIGHT / 2 + 4;

        int frame = fade(COLOR_FRAME);
        int bg = fade(COLOR_BACKGROUND);
        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, frame);
        graphics.fill(x + 1, y + 1, x + PANEL_WIDTH - 1, y + PANEL_HEIGHT - 1, bg);

        int titleColor = fade(0xFFFFD479);
        int amountColor = fade(0xFFFFFFFF);
        // Minecraft Font 会将 alpha < 4（即 (color & 0xFC000000) == 0）视为完全不透明，此处跳过极低透明文字绘制以避免首末帧闪烁。
        if ((titleColor & 0xFC000000) != 0) {
            Component title = Component.translatable("message.kaleidoscope_fish_feast.deep_fryer.title");
            graphics.drawString(minecraft.font, title, x + 6, y + 5, titleColor, false);
        }
        if ((amountColor & 0xFC000000) != 0) {
            Component amount = Component.translatable("message.kaleidoscope_fish_feast.deep_fryer.oil_hud",
                    oil, DeepFryerBlockEntity.MAX_OIL);
            graphics.drawString(minecraft.font, amount, x + 6, y + 18, amountColor, false);
        }

        int barX = x + PANEL_WIDTH - 15;
        int barY = y + 5;
        int barWidth = 9;
        int barHeight = 24;
        int segments = DeepFryerBlockEntity.MAX_OIL / DeepFryerBlockEntity.OIL_PER_SERVING;
        int filled = Math.min(segments, (oil + DeepFryerBlockEntity.OIL_PER_SERVING - 1)
                / DeepFryerBlockEntity.OIL_PER_SERVING);
        int gap = 1;
        int segmentHeight = Math.max(1, (barHeight - gap * (segments - 1)) / segments);
        for (int i = 0; i < segments; i++) {
            int segY = barY + barHeight - (i + 1) * segmentHeight - i * gap;
            graphics.fill(barX, segY, barX + barWidth, segY + segmentHeight,
                    i < filled ? fade(COLOR_OIL) : fade(COLOR_EMPTY));
        }
    }

    private static int fade(int color) {
        int baseAlpha = (color >>> 24) & 0xFF;
        int newAlpha = Math.clamp(Math.round(baseAlpha * alpha), 0, 255);
        return (newAlpha << 24) | (color & 0x00FFFFFF);
    }
}
