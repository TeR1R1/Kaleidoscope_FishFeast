package com.chinaex123.kaleidoscope_fish_feast.mixin;

import com.chinaex123.kaleidoscope_fish_feast.KaleidoscopeFishFeast;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableLayout;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableLogic;
import com.li64.tide.client.gui.screens.AnglingTableScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ItemCombinerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemCombinerScreen.class)
public abstract class ItemCombinerScreenMixin<T extends ItemCombinerMenu> extends AbstractContainerScreen<T> {

    protected ItemCombinerScreenMixin(T menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void KSFF$renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        if (!((Object) this instanceof AnglingTableScreen)) {
            return;
        }
        graphics.blit(KSFFAnglingTableLayout.BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        if (!KSFFAnglingTableLogic.getRod(this.menu).isEmpty()) {
            graphics.blit(KSFFAnglingTableLayout.ACCESSORY_PANEL,
                    this.leftPos + KSFFAnglingTableLayout.PANEL_U, this.topPos + KSFFAnglingTableLayout.PANEL_V,
                    KSFFAnglingTableLayout.PANEL_U, KSFFAnglingTableLayout.PANEL_V,
                    KSFFAnglingTableLayout.PANEL_W, KSFFAnglingTableLayout.PANEL_H);
        }
        ci.cancel();
    }

    @Inject(method = "renderFg", at = @At("TAIL"))
    private void KSFF$renderFg(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!((Object) this instanceof AnglingTableScreen)) {
            return;
        }
        if (this.hoveredSlot == null || this.hoveredSlot.hasItem() || !this.hoveredSlot.isActive()) {
            return;
        }
        MutableComponent label = null;
        switch (this.hoveredSlot.index) {
            case KSFFAnglingTableLayout.ROD_SLOT -> label = Component.translatable("gui." + KaleidoscopeFishFeast.MODID + ".slot.rod");
            case KSFFAnglingTableLayout.BAIT_SLOT -> label = Component.translatable("gui." + KaleidoscopeFishFeast.MODID + ".slot.bait");
            case KSFFAnglingTableLayout.LINE_SLOT -> label = Component.translatable("gui." + KaleidoscopeFishFeast.MODID + ".slot.line");
            case KSFFAnglingTableLayout.BOBBER_SLOT -> label = Component.translatable("gui." + KaleidoscopeFishFeast.MODID + ".slot.bobber");
            case KSFFAnglingTableLayout.HOOK_SLOT -> label = Component.translatable("gui." + KaleidoscopeFishFeast.MODID + ".slot.hook");
            default -> {
            }
        }
        if (label != null) {
            graphics.renderTooltip(this.font, label, mouseX, mouseY);
        }
    }
}
