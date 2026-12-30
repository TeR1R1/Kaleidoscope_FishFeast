package com.chinaex123.kaleidoscope_fish_feast.item;

import com.chinaex123.kaleidoscope_fish_feast.block.DeepFryerBlock;
import com.chinaex123.kaleidoscope_fish_feast.blockentity.DeepFryerBlockEntity;
import com.chinaex123.kaleidoscope_fish_feast.init.KSFFBlocks;
import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IStockpot;
import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.StockpotBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.minecraft.core.Holder;

public class FryingSkimmerItem extends BlockItem implements IItemExtension, Equipable {

    public FryingSkimmerItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public Holder<SoundEvent> getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_CHAIN;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return this.swapWithEquipmentSlot(this, level, player, hand);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        // 只对“厨锅”生效，且不能已经是油炸锅
        if (!(state.getBlock() instanceof StockpotBlock) || state.getBlock() instanceof DeepFryerBlock) {
            return InteractionResult.PASS;
        }

        if (!isEmptyStockpot(level, pos, state)) {
            if (!level.isClientSide && player != null) {
                player.displayClientMessage(Component.translatableWithFallback(
                        "message.kaleidoscope_fish_feast.deep_fryer.stockpot_not_empty",
                        "请先清空厨锅并取下锅盖后再组装油炸锅"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            ItemStack skimmerCopy = stack.copyWithCount(1);
            BlockState newState = KSFFBlocks.DEEP_FRYER.get().defaultBlockState()
                    .setValue(StockpotBlock.FACING, state.getValue(StockpotBlock.FACING))
                    .setValue(StockpotBlock.WATERLOGGED, state.getValue(StockpotBlock.WATERLOGGED));

            level.setBlock(pos, newState, Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof DeepFryerBlockEntity fryer) {
                fryer.setSkimmerStack(skimmerCopy);
            }

            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 1.0F);

            if (player != null && !player.isCreative()) {
                stack.shrink(1);
            }
        }

        return InteractionResult.SUCCESS;
    }

    private static boolean isEmptyStockpot(Level level, BlockPos pos, BlockState state) {
        if (state.hasProperty(StockpotBlock.HAS_LID) && state.getValue(StockpotBlock.HAS_LID)) {
            return false;
        }
        if (level.getBlockEntity(pos) instanceof StockpotBlockEntity stockpot) {
            return !stockpot.hasLid()
                    && stockpot.getLidItem().isEmpty()
                    && stockpot.getStatus() == IStockpot.PUT_SOUP_BASE
                    && stockpot.isEmpty()
                    && stockpot.getResult().isEmpty()
                    && stockpot.getTakeoutCount() <= 0;
        }
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            return super.useOn(context);
        }
        return InteractionResult.PASS;
    }
}
