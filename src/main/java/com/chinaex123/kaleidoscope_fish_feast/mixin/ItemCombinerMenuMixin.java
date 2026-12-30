package com.chinaex123.kaleidoscope_fish_feast.mixin;

import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableChangeNotifier;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableLayout;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableLogic;
import com.li64.tide.client.gui.menus.AnglingTableMenu;
import com.li64.tide.data.TideTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemCombinerMenu.class)
public abstract class ItemCombinerMenuMixin extends AbstractContainerMenu {

    protected ItemCombinerMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void KSFF$quickMoveStack(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (!((Object) this instanceof AnglingTableMenu)) {
            return;
        }
        if (index < 0 || index >= this.slots.size()) {
            return;
        }
        if (index == KSFFAnglingTableLayout.BAIT_SLOT) {
            if (player.level().isClientSide) {
                cir.setReturnValue(ItemStack.EMPTY);
                return;
            }
            ItemStack taken = KSFFAnglingTableLogic.quickMoveBaitOut(this, moving -> this.moveItemStackTo(
                    moving,
                    KSFFAnglingTableLayout.INVENTORY_SLOT_START,
                    KSFFAnglingTableLayout.INVENTORY_SLOT_START + KSFFAnglingTableLayout.INVENTORY_SLOT_COUNT,
                    false
            ));
            cir.setReturnValue(taken);
            return;
        }
        boolean fromInventory = index >= KSFFAnglingTableLayout.INVENTORY_SLOT_START;
        boolean fromStorage = index < KSFFAnglingTableLayout.STORAGE_COUNT;
        if (fromInventory || fromStorage) {
            Slot slot = this.slots.get(index);
            if (slot != null && slot.hasItem()) {
                ItemStack stack = slot.getItem();
                ItemStack rod = KSFFAnglingTableLogic.getRod(this);
                if (!rod.isEmpty() && KSFFAnglingTableLogic.isBait(stack)
                        && KSFFAnglingTableLogic.canInsertBait(rod, stack)) {
                    if (player.level().isClientSide) {
                        cir.setReturnValue(ItemStack.EMPTY);
                        return;
                    }
                    ItemStack original = stack.copy();
                    int before = stack.getCount();
                    KSFFAnglingTableLogic.insertBait(rod, stack);
                    boolean changed = stack.getCount() < before;
                    if (!stack.isEmpty()) {
                        boolean movedRest = fromInventory
                                ? this.moveItemStackTo(stack, 0, KSFFAnglingTableLayout.STORAGE_COUNT, false)
                                : this.moveItemStackTo(
                                        stack,
                                        KSFFAnglingTableLayout.INVENTORY_SLOT_START,
                                        KSFFAnglingTableLayout.INVENTORY_SLOT_START + KSFFAnglingTableLayout.INVENTORY_SLOT_COUNT,
                                        false
                                );
                        if (movedRest) {
                            changed = true;
                        }
                    }
                    if (changed) {
                        if (stack.isEmpty()) {
                            slot.setByPlayer(ItemStack.EMPTY);
                        } else {
                            slot.setChanged();
                        }
                        if (this instanceof KSFFAnglingTableChangeNotifier notifier) {
                            notifier.ksff$markChanged();
                        }
                        this.broadcastChanges();
                        cir.setReturnValue(original);
                        return;
                    }
                    cir.setReturnValue(ItemStack.EMPTY);
                }
            }
        }
    }

    @Inject(method = "getSlotToQuickMoveTo", at = @At("HEAD"), cancellable = true)
    private void KSFF$getSlotToQuickMoveTo(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof AnglingTableMenu)) {
            return;
        }
        ItemStack rod = KSFFAnglingTableLogic.getRod(this);
        if (rod.isEmpty() && stack.is(TideTags.Items.FISHING_RODS)) {
            cir.setReturnValue(KSFFAnglingTableLayout.ROD_SLOT);
            return;
        }
        if (KSFFAnglingTableLogic.isBait(stack) && KSFFAnglingTableLogic.canInsertBait(rod, stack)) {
            cir.setReturnValue(KSFFAnglingTableLayout.BAIT_SLOT);
            return;
        }
        if (!rod.isEmpty() && this.slots.size() > KSFFAnglingTableLayout.HOOK_SLOT) {
            if (stack.is(TideTags.Items.LINES) && this.slots.get(KSFFAnglingTableLayout.LINE_SLOT).getItem().isEmpty()) {
                cir.setReturnValue(KSFFAnglingTableLayout.LINE_SLOT);
                return;
            }
            if (stack.is(TideTags.Items.BOBBERS) && this.slots.get(KSFFAnglingTableLayout.BOBBER_SLOT).getItem().isEmpty()) {
                cir.setReturnValue(KSFFAnglingTableLayout.BOBBER_SLOT);
                return;
            }
            if (stack.is(TideTags.Items.HOOKS) && this.slots.get(KSFFAnglingTableLayout.HOOK_SLOT).getItem().isEmpty()) {
                cir.setReturnValue(KSFFAnglingTableLayout.HOOK_SLOT);
                return;
            }
        }
        cir.setReturnValue(0);
    }
}
