package com.chinaex123.kaleidoscope_fish_feast.compat.jade.block;

import com.chinaex123.kaleidoscope_fish_feast.KaleidoscopeFishFeast;
import com.chinaex123.kaleidoscope_fish_feast.blockentity.DeepFryerBlockEntity;
import com.chinaex123.kaleidoscope_fish_feast.crafting.recipe.KSFFFryingRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.Locale;

public enum KSFFDeepFryerOilProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    INSTANCE;

    private static final String KEY_OIL = "KSFFDeepFryerOil";
    private static final String KEY_REQUIRED_OIL = "KSFFDeepFryerRequiredOil";
    private static final String KEY_INGREDIENTS = "KSFFDeepFryerIngredients";
    private static final String KEY_PROGRESS = "KSFFDeepFryerProgress";
    private static final String KEY_DURATION = "KSFFDeepFryerDuration";
    private static final String KEY_HAS_RESULT = "KSFFDeepFryerHasResult";
    private static final String KEY_RESULT = "KSFFDeepFryerResult";
    private static final String KEY_REQUIRES_CONTAINER = "KSFFDeepFryerRequiresContainer";
    private static final ResourceLocation UID = KaleidoscopeFishFeast.id("deep_fryer_oil");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof DeepFryerBlockEntity fryer) {
            data.putInt(KEY_OIL, fryer.getOil());
            data.putInt(KEY_REQUIRED_OIL, fryer.getRequiredOil());
            data.putInt(KEY_INGREDIENTS, fryer.getIngredientCount());
            data.putInt(KEY_PROGRESS, fryer.getProgress());
            data.putInt(KEY_DURATION, fryer.getDuration());
            boolean hasResult = fryer.hasResult();
            data.putBoolean(KEY_HAS_RESULT, hasResult);
            if (hasResult) {
                data.put(KEY_RESULT, fryer.getResult().saveOptional(accessor.getLevel().registryAccess()));
                data.putBoolean(KEY_REQUIRES_CONTAINER, fryer.isResultRequiresContainer());
            }
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(KEY_OIL)) {
            return;
        }
        int oil = data.getInt(KEY_OIL);
        tooltip.add(Component.translatable("jade.kaleidoscope_fish_feast.deep_fryer.oil",
                oil, DeepFryerBlockEntity.MAX_OIL));

        if (data.getBoolean(KEY_HAS_RESULT)) {
            ItemStack result = data.contains(KEY_RESULT, Tag.TAG_COMPOUND)
                    ? ItemStack.parseOptional(accessor.getLevel().registryAccess(), data.getCompound(KEY_RESULT))
                    : ItemStack.EMPTY;
            if (!result.isEmpty()) {
                tooltip.add(Component.translatable("jade.kaleidoscope_fish_feast.deep_fryer.result",
                        result.getHoverName()).withStyle(ChatFormatting.GREEN));
            }
            if (data.getBoolean(KEY_REQUIRES_CONTAINER)) {
                tooltip.add(Component.translatable("jade.kaleidoscope_fish_feast.deep_fryer.need_container")
                        .withStyle(ChatFormatting.GOLD));
            } else {
                tooltip.add(Component.translatable("jade.kaleidoscope_fish_feast.deep_fryer.ready_take")
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        int ingredients = data.getInt(KEY_INGREDIENTS);
        if (ingredients > 0) {
            tooltip.add(Component.translatable("jade.kaleidoscope_fish_feast.deep_fryer.ingredients",
                    ingredients, KSFFFryingRecipe.MAX_INGREDIENTS));

            int requiredOil = data.getInt(KEY_REQUIRED_OIL);
            int duration = data.getInt(KEY_DURATION);
            int progress = data.getInt(KEY_PROGRESS);

            if (requiredOil > 0 && oil < requiredOil) {
                tooltip.add(Component.translatable("jade.kaleidoscope_fish_feast.deep_fryer.no_oil", requiredOil)
                        .withStyle(ChatFormatting.RED));
            } else if (oil <= 0) {
                tooltip.add(Component.translatable("jade.kaleidoscope_fish_feast.deep_fryer.empty_oil")
                        .withStyle(ChatFormatting.GOLD));
            } else if (duration > 0) {
                int percent = Math.clamp(Math.round(progress * 100.0F / duration), 0, 100);
                int remainingTicks = Math.max(0, duration - progress);
                String seconds = remainingTicks % 20 == 0
                        ? Integer.toString(remainingTicks / 20)
                        : String.format(Locale.ROOT, "%.1f", remainingTicks / 20.0F);
                tooltip.add(Component.translatable("jade.kaleidoscope_fish_feast.deep_fryer.progress",
                        percent, seconds).withStyle(ChatFormatting.YELLOW));
            }
        }
    }
}
