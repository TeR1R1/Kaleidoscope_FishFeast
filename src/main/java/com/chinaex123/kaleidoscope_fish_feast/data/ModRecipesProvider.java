package com.chinaex123.kaleidoscope_fish_feast.data;

import com.chinaex123.kaleidoscope_fish_feast.KaleidoscopeFishFeast;
import com.chinaex123.kaleidoscope_fish_feast.data.builder.KSFFFryingRecipeBuilder;
import com.chinaex123.kaleidoscope_fish_feast.init.KSFFItemTags;
import com.github.ysbbbbbb.kaleidoscopecookery.init.tag.TagCommon;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.concurrent.CompletableFuture;

public class ModRecipesProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(RecipeOutput output) {
//        modRecipes(output);
        FryingRecipes(output);
    }

    /** 油炸配方 */
    private void FryingRecipes(RecipeOutput output) {
        KSFFFryingRecipeBuilder.builder()
                .addIngredient(KSFFItemTags.C_FISH_SKIN)
                .addIngredient(KSFFItemTags.C_FISH_SKIN)
                .addIngredient(KSFFItemTags.C_FISH_SKIN)
                .addIngredient(KSFFItemTags.C_FISH_SKIN)
                .addIngredient(TagCommon.FLOUR)
                .addIngredient(TagCommon.CROPS_CHILI_PEPPER)
                .setResult(KaleidoscopeFishFeast.id("crispy_fish_skin"))
                .setOilCost(100)
                .setDuration(40)
                .setRequiresContainer(true)
                .setContainer(Ingredient.of(Items.BOWL))
                .addExtraOutput(KaleidoscopeFishFeast.id("fish_bone"), 0.25F)
                .save(output, KaleidoscopeFishFeast.id("frying/crispy_fish_skin"));

        KSFFFryingRecipeBuilder.builder()
                .addIngredient(KaleidoscopeFishFeast.id("fish_ball"))
                .addIngredient(KaleidoscopeFishFeast.id("fish_ball"))
                .addIngredient(KaleidoscopeFishFeast.id("fish_ball"))
                .addIngredient(KaleidoscopeFishFeast.id("fish_ball"))
                .addIngredient(TagCommon.FLOUR)
                .addIngredient(TagCommon.VEGETABLES_LETTUCE)
                .setResult(KaleidoscopeFishFeast.id("golden_fish_balls"))
                .setOilCost(100)
                .setDuration(40)
                .setRequiresContainer(true)
                .setContainer(Ingredient.of(Items.BOWL))
                .save(output, KaleidoscopeFishFeast.id("frying/golden_fish_balls"));

        KSFFFryingRecipeBuilder.builder()
                .addIngredient(KSFFItemTags.C_FISH_BONE)
                .addIngredient(KSFFItemTags.C_FISH_BONE)
                .addIngredient(KSFFItemTags.C_FISH_BONE)
                .addIngredient(KSFFItemTags.C_FISH_BONE)
                .addIngredient(TagCommon.FLOUR)
                .addIngredient(TagCommon.CROPS_CHILI_PEPPER)
                .addIngredient(TagCommon.CROPS_CHILI_PEPPER)
                .setResult(KaleidoscopeFishFeast.id("salt_pepper_fish_bones"))
                .setOilCost(100)
                .setDuration(40)
                .setRequiresContainer(true)
                .setContainer(Ingredient.of(Items.BOWL))
                .save(output, KaleidoscopeFishFeast.id("frying/salt_pepper_fish_bones"));

        KSFFFryingRecipeBuilder.builder()
                .addIngredient(Ingredient.of(Items.POTATO))
                .addIngredient(Ingredient.of(Items.POTATO))
                .addIngredient(KSFFItemTags.C_FISH_MEAT)
                .addIngredient(KSFFItemTags.C_FISH_MEAT)
                .addIngredient(TagCommon.FLOUR)
                .addIngredient(Ingredient.of(Items.EGG))
                .setResult(KaleidoscopeFishFeast.id("potato_fish_cakes"))
                .setOilCost(100)
                .setDuration(40)
                .setRequiresContainer(true)
                .setContainer(Ingredient.of(Items.BOWL))
                .save(output, KaleidoscopeFishFeast.id("frying/potato_fish_cakes"));

        KSFFFryingRecipeBuilder.builder()
                .addIngredient(Ingredient.of(Items.CARROT))
                .addIngredient(Ingredient.of(Items.CARROT))
                .addIngredient(KSFFItemTags.C_FISH_MEAT)
                .addIngredient(KSFFItemTags.C_FISH_MEAT)
                .addIngredient(TagCommon.FLOUR)
                .addIngredient(Ingredient.of(Items.EGG))
                .setResult(KaleidoscopeFishFeast.id("fish_tempura"))
                .setOilCost(100)
                .setDuration(40)
                .setRequiresContainer(true)
                .setContainer(Ingredient.of(Items.BOWL))
                .save(output, KaleidoscopeFishFeast.id("frying/fish_tempura"));
    }
}
