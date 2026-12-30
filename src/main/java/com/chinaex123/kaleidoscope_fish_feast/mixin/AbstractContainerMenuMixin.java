package com.chinaex123.kaleidoscope_fish_feast.mixin;

import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableChangeNotifier;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableLayout;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableLogic;
import com.li64.tide.client.gui.menus.AnglingTableMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {

    @Shadow
    public abstract ItemStack getCarried();

    @Shadow
    public abstract void setCarried(ItemStack stack);

    @Shadow
    protected abstract boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection);

    @Shadow
    public abstract void broadcastChanges();

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void KSFF$clicked(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        if (!((Object) this instanceof AnglingTableMenu)) {
            return;
        }
        if (slotId != KSFFAnglingTableLayout.BAIT_SLOT || player == null) {
            return;
        }
        boolean isPickup = clickType == ClickType.PICKUP && (button == 0 || button == 1);
        boolean isSwap = clickType == ClickType.SWAP && ((button >= 0 && button < 9) || button == 40);
        boolean isQuickMove = clickType == ClickType.QUICK_MOVE;
        if (!isPickup && !isSwap && !isQuickMove) {
            return;
        }
        ci.cancel();
        if (player.level().isClientSide) {
            return;
        }
        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        if (isQuickMove) {
            KSFFAnglingTableLogic.quickMoveBaitOut(self, moving -> this.moveItemStackTo(
                    moving,
                    KSFFAnglingTableLayout.INVENTORY_SLOT_START,
                    KSFFAnglingTableLayout.INVENTORY_SLOT_START + KSFFAnglingTableLayout.INVENTORY_SLOT_COUNT,
                    false
            ));
            return;
        }
        if (isPickup) {
            ItemStack rod = KSFFAnglingTableLogic.getRod(self);
            if (!rod.isEmpty()) {
                ItemStack carried = this.getCarried();
                if (!carried.isEmpty()) {
                    if (KSFFAnglingTableLogic.isBait(carried)) {
                        int want = button == 0 ? carried.getCount() : 1;
                        ItemStack insert = carried.copyWithCount(want);
                        KSFFAnglingTableLogic.insertBait(rod, insert);
                        int inserted = want - insert.getCount();
                        if (inserted > 0) {
                            this.setCarried(inserted >= carried.getCount()
                                    ? ItemStack.EMPTY : carried.copyWithCount(carried.getCount() - inserted));
                            if (this instanceof KSFFAnglingTableChangeNotifier notifier) {
                                notifier.ksff$markChanged();
                            }
                            this.broadcastChanges();
                        }
                    }
                } else {
                    ItemStack top = KSFFAnglingTableLogic.lastBait(rod);
                    if (!top.isEmpty()) {
                        int amount = button == 0 ? top.getCount() : (top.getCount() + 1) / 2;
                        ItemStack taken = KSFFAnglingTableLogic.popBait(rod, amount);
                        if (!taken.isEmpty()) {
                            this.setCarried(taken);
                            if (this instanceof KSFFAnglingTableChangeNotifier notifier) {
                                notifier.ksff$markChanged();
                            }
                            this.broadcastChanges();
                        }
                    }
                }
            }
            return;
        }
        if (isSwap) {
            Inventory inv = player.getInventory();
            ItemStack hotbar = inv.getItem(button);
            if (!hotbar.isEmpty() && KSFFAnglingTableLogic.isBait(hotbar)) {
                ItemStack rod = KSFFAnglingTableLogic.getRod(self);
                if (!rod.isEmpty()) {
                    ItemStack rest = hotbar.copy();
                    KSFFAnglingTableLogic.insertBait(rod, rest);
                    int inserted = hotbar.getCount() - rest.getCount();
                    if (inserted > 0) {
                        inv.setItem(button, rest.isEmpty() ? ItemStack.EMPTY : rest);
                        if (this instanceof KSFFAnglingTableChangeNotifier notifier) {
                            notifier.ksff$markChanged();
                        }
                        this.broadcastChanges();
                    }
                }
            }
        }
    }
}
