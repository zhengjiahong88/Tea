package com.example.tea;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

public class TeapotBlockEntity extends BlockEntity {
    
    private NonNullList<ItemStack> teaLeaves = NonNullList.withSize(3, ItemStack.EMPTY);
    private int hotWaterUses = 0;
    private int teaExtractCount = 0; // 追蹤茶葉已經提取了多少次
    private boolean hasUnusedHotWater = false; // 追蹤是否有未使用的熱水
    private static final int MAX_USES = 3;
    
    public TeapotBlockEntity(BlockPos pos, BlockState state) {
        super(Tea.TEAPOT_BLOCK_ENTITY.get(), pos, state);
    }
    
    public boolean addTeaLeaves(ItemStack teaLeavesStack) {
        // 檢查是否已經有茶葉
        if (hasTeaLeaves()) {
            return false; // 已經有茶葉了，不能再添加
        }
        
        // 添加茶葉到第一個位置，重置所有狀態
        teaLeaves.set(0, teaLeavesStack.copy().split(1));
        teaExtractCount = 0;
        hotWaterUses = 0;
        hasUnusedHotWater = false;
        setChanged();
        return true;
    }
    
    public boolean addHotWater() {
        if (hotWaterUses < MAX_USES && hasTeaLeaves() && !hasUnusedHotWater) {
            hotWaterUses++;
            hasUnusedHotWater = true; // 標記有未使用的熱水
            setChanged();
            return true;
        }
        return false;
    }
    
    public ItemStack extractTea() {
        if (hasTeaLeaves() && hasUnusedHotWater) {
            teaExtractCount++;
            hasUnusedHotWater = false; // 使用了熱水
            
            // 先獲取茶葉類型，再決定是否清除
            ItemStack teaLeavesStack = teaLeaves.get(0);
            ItemStack result = ItemStack.EMPTY;
            
            // 根據茶葉類型返回對應的茶
            if (teaLeavesStack.is(Tea.BLACK_TEA_LEAVES.get())) {
                result = new ItemStack(Tea.BLACK_TEA.get());
            } else if (teaLeavesStack.is(Tea.GREEN_TEA_LEAVES.get())) {
                result = new ItemStack(Tea.GREEN_TEA.get());
            } else if (teaLeavesStack.is(Tea.OOLONG_TEA_LEAVES.get())) {
                result = new ItemStack(Tea.OOLONG_TEA.get());
            } else if (teaLeavesStack.is(Tea.FLOWER_TEA_LEAVES.get())) {
                result = new ItemStack(Tea.FLOWER_TEA.get());
            }
            
            // 如果茶葉已經用了3次，清除茶葉
            if (teaExtractCount >= MAX_USES) {
                teaLeaves.set(0, ItemStack.EMPTY);
                teaExtractCount = 0;
                hasUnusedHotWater = false; // 重置狀態
            }
            
            setChanged();
            return result;
        }
        return ItemStack.EMPTY;
    }
    
    public boolean hasTeaLeaves() {
        return !teaLeaves.get(0).isEmpty();
    }
    
    public boolean hasHotWater() {
        return hotWaterUses > 0;
    }
    
    public boolean canAddTeaLeaves() {
        return teaLeaves.get(0).isEmpty();
    }
    
    public boolean canAddHotWater() {
        return hotWaterUses < MAX_USES && hasTeaLeaves() && !hasUnusedHotWater;
    }
    
    public boolean canExtractTea() {
        return hasTeaLeaves() && hasUnusedHotWater;
    }
    
    public int getHotWaterUses() {
        return hotWaterUses;
    }
    
    public NonNullList<ItemStack> getTeaLeaves() {
        return teaLeaves;
    }
    
    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        teaLeaves = NonNullList.withSize(3, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, teaLeaves);
        hotWaterUses = tag.getInt("HotWaterUses");
        teaExtractCount = tag.getInt("TeaExtractCount");
        hasUnusedHotWater = tag.getBoolean("HasUnusedHotWater");
    }
    
    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, teaLeaves);
        tag.putInt("HotWaterUses", hotWaterUses);
        tag.putInt("TeaExtractCount", teaExtractCount);
        tag.putBoolean("HasUnusedHotWater", hasUnusedHotWater);
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }
}
