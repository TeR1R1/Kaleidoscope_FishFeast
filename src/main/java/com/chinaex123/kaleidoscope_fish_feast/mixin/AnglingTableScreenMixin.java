package com.chinaex123.kaleidoscope_fish_feast.mixin;

import com.li64.tide.client.gui.menus.AnglingTableMenu;
import com.li64.tide.client.gui.screens.AnglingTableScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnglingTableScreen.class)
public abstract class AnglingTableScreenMixin extends ItemCombinerScreen<AnglingTableMenu> {

    protected AnglingTableScreenMixin(AnglingTableMenu menu, Inventory inventory, Component title, ResourceLocation resource) {
        super(menu, inventory, title, resource);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void KSFF$init(AnglingTableMenu menu, Inventory inventory, Component title, CallbackInfo ci) {
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
        this.imageWidth = 198;
        this.imageHeight = 167;
    }
}
