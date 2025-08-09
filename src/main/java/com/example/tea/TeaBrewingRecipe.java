package com.example.tea;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public class TeaBrewingRecipe implements IBrewingRecipe {

    protected final RegistryObject<Item> tea_leaves, tea;

    public TeaBrewingRecipe(RegistryObject<Item> tea_leaves, RegistryObject<Item> tea) {
        this.tea_leaves = tea_leaves;
        this.tea = tea;
    }
    
    @Override
    public boolean isInput(ItemStack input) {
        // 檢查輸入是否為水瓶
        return input.is(Items.POTION) && PotionUtils.getPotion(input) == Potions.WATER;
    }
    
    @Override
    public boolean isIngredient(ItemStack ingredient) {
        // 檢查配料是否為茶葉
        return ingredient.is(tea_leaves.get());
    }
    
    @Override
    public @NotNull ItemStack getOutput(@NotNull ItemStack input, @NotNull ItemStack ingredient) {
        // 如果輸入是水瓶且配料是茶葉，返回茶飲品
        if (isInput(input) && isIngredient(ingredient)) {
            return new ItemStack(tea.get());
        }
        return ItemStack.EMPTY;
    }
} 