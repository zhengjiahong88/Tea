package com.example.tea;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;

public class FlowerTeaDrinkItem extends PotionItem {

    public FlowerTeaDrinkItem() {
        super(new Properties());
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, Level level, @NotNull LivingEntity entity) {
        Player player = entity instanceof Player ? (Player)entity : null;
        
        // 給花茶效果（只在伺服器端）
        if (!level.isClientSide && player != null) {
            // 檢查是否已有傷害減免效果
            MobEffectInstance current = player.getEffect(FlowerTeaEffect.INSTANCE);
            int duration = 2400; // 基礎2分鐘 = 2400 ticks
            
            if (current != null) {
                // 如果已有效果，延長持續時間而不是增強效果
                duration = current.getDuration() + 2400; // 額外增加2分鐘
            }
            
            // 應用傷害減免效果，固定為50%減免
            player.addEffect(new MobEffectInstance(FlowerTeaEffect.INSTANCE, duration, 0));
        }
        
        // 處理物品消耗和返回玻璃瓶
        if (player != null && !player.getAbilities().instabuild) {
            stack.shrink(1);
            player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
        }
        
        // 觸發喝飲料事件
        entity.gameEvent(GameEvent.DRINK);
        
        // 確保觸發 consume_item 進度
        if (player != null) {
            player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
        }
        
        return stack;
    }
}
