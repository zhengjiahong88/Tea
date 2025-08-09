package com.example.tea;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class HotKettleItem extends Item {
    
    private static final int MAX_USES = 3;
    
    public HotKettleItem() {
        super(new Item.Properties());
    }
    
    @Override
    public boolean isDamageable(@NotNull ItemStack stack) {
        return true;
    }
    
    @Override
    public int getMaxDamage(@NotNull ItemStack stack) {
        return MAX_USES;
    }
    
    @Override
    public int getDamage(@NotNull ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getInt("Uses") : 0;
    }
    
    @Override
    public void setDamage(@NotNull ItemStack stack, int damage) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("Uses", Math.min(damage, MAX_USES));
    }
    
    public boolean canUse(ItemStack stack) {
        return getDamage(stack) < MAX_USES;
    }
    
    public void use(ItemStack stack) {
        setDamage(stack, getDamage(stack) + 1);
    }
    
    @Override
    public void onCraftedBy(@NotNull ItemStack stack, @NotNull Level level, @NotNull Player player) {
        super.onCraftedBy(stack, level, player);
        
        if (!level.isClientSide) {
            System.out.println("HotKettleItem crafted by: " + player.getName().getString());
            
            // 播放音效
            level.playSound(null, player.blockPosition(), 
                TeaSounds.HOT_KETTLE_TAKE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            
            // 發送聊天訊息
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("出不燙不燙"));
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("哦哦沸沸沸"));
        }
    }
}
