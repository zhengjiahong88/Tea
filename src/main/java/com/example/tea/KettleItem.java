package com.example.tea;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;

public class KettleItem extends Item {
    
    public KettleItem() {
        super(new Item.Properties());
    }
    
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        
        // 檢查玩家是否對著水
        BlockPos blockpos = player.blockPosition();
        BlockState blockstate = level.getBlockState(blockpos);
        
        // 檢查是否在水源方塊附近
        if (isNearWater(level, player.blockPosition())) {
            if (!level.isClientSide) {
                // 將燒水壺轉換為燒水壺（冷水）
                ItemStack coldKettle = new ItemStack(Tea.COLD_KETTLE.get());
                itemstack.shrink(1);
                
                if (itemstack.isEmpty()) {
                    return InteractionResultHolder.success(coldKettle);
                } else {
                    if (!player.getInventory().add(coldKettle)) {
                        player.drop(coldKettle, false);
                    }
                    return InteractionResultHolder.success(itemstack);
                }
            }
            return InteractionResultHolder.success(itemstack);
        }
        
        return InteractionResultHolder.pass(itemstack);
    }
    
    private boolean isNearWater(Level level, BlockPos pos) {
        // 檢查周圍的水源方塊
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState state = level.getBlockState(checkPos);
                    if (state.is(Blocks.WATER) || state.getFluidState().is(Fluids.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}

