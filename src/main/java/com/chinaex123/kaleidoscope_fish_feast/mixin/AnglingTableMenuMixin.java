package com.chinaex123.kaleidoscope_fish_feast.mixin;

import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableChangeNotifier;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableLayout;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableLogic;
import com.chinaex123.kaleidoscope_fish_feast.util.KSFFAnglingTableSlots;
import com.li64.tide.client.gui.menus.AnglingTableMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(AnglingTableMenu.class)
public abstract class AnglingTableMenuMixin extends ItemCombinerMenu implements KSFFAnglingTableChangeNotifier {

    @Unique
    private Runnable tideAnglingTable$onChange;

    protected AnglingTableMenuMixin(MenuType<?> type, int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(type, containerId, inventory, access);
    }

    @Inject(method = "createInputSlotDefinitions", at = @At("HEAD"), cancellable = true)
    private void KSFF$slotDefinitions(CallbackInfoReturnable<ItemCombinerMenuSlotDefinition> cir) {
        cir.setReturnValue(KSFFAnglingTableLogic.createSlotDefinition());
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("TAIL"))
    private void KSFF$init(int containerId, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        boolean clientSide = inventory.player.level().isClientSide;
        KSFFAnglingTableLogic.bindStorage((AbstractContainerMenu) this, access, clientSide);
        Supplier<ItemStack> rod = KSFFAnglingTableLogic.rodSupplier((AbstractContainerMenu) this);
        this.tideAnglingTable$onChange = () -> access.execute((level, pos) -> {
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                be.setChanged();
            }
        });
        KSFFAnglingTableSlots.BaitPreviewSlot bait = new KSFFAnglingTableSlots.BaitPreviewSlot(
                this.inputSlots, KSFFAnglingTableLayout.BAIT_SLOT, KSFFAnglingTableLayout.BAIT_X, KSFFAnglingTableLayout.BAIT_Y,
                rod, this.tideAnglingTable$onChange, clientSide);
        bait.index = KSFFAnglingTableLayout.BAIT_SLOT;
        this.slots.set(KSFFAnglingTableLayout.BAIT_SLOT, bait);
        this.KSFF$replaceAccessory(KSFFAnglingTableLayout.LINE_SLOT, KSFFAnglingTableLayout.LINE_X, KSFFAnglingTableLayout.LINE_Y,
                rod, KSFFAnglingTableSlots.AccessoryType.LINE);
        this.KSFF$replaceAccessory(KSFFAnglingTableLayout.BOBBER_SLOT, KSFFAnglingTableLayout.BOBBER_X, KSFFAnglingTableLayout.BOBBER_Y,
                rod, KSFFAnglingTableSlots.AccessoryType.BOBBER);
        this.KSFF$replaceAccessory(KSFFAnglingTableLayout.HOOK_SLOT, KSFFAnglingTableLayout.HOOK_X, KSFFAnglingTableLayout.HOOK_Y,
                rod, KSFFAnglingTableSlots.AccessoryType.HOOK);
        Slot hidden = new KSFFAnglingTableSlots.HiddenResultSlot(this.resultSlots, KSFFAnglingTableLayout.RESULT_SLOT);
        hidden.index = KSFFAnglingTableLayout.RESULT_SLOT;
        this.slots.set(KSFFAnglingTableLayout.RESULT_SLOT, hidden);
        KSFFAnglingTableLogic.alignInventorySlots((AbstractContainerMenu) this);
    }

    @Unique
    private void KSFF$replaceAccessory(int index, int x, int y, Supplier<ItemStack> rod, KSFFAnglingTableSlots.AccessoryType type) {
        KSFFAnglingTableSlots.RodAccessorySlot slot = new KSFFAnglingTableSlots.RodAccessorySlot(
                this.inputSlots, index, x, y, rod, type, this.tideAnglingTable$onChange);
        slot.index = index;
        this.slots.set(index, slot);
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void KSFF$createResult(CallbackInfo ci) {
        ci.cancel();
    }

    @Override
    public void ksff$markChanged() {
        if (this.tideAnglingTable$onChange != null) {
            this.tideAnglingTable$onChange.run();
        }
    }
}
