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

public abstract class TeaDrinkItem extends PotionItem {

    protected final MobEffect effect;

    public TeaDrinkItem(MobEffect effect) {
        super(new Properties());
        this.effect = effect;
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, Level level, @NotNull LivingEntity entity) {
        Player player = entity instanceof Player ? (Player)entity : null;
        
        // 給茶飲效果（只在伺服器端）
        if (!level.isClientSide && player != null) {
            int amplifier = 0;
            MobEffectInstance current = player.getEffect(effect);
            if (current != null) {
                amplifier = current.getAmplifier() + 1; // 疊加
            }
            // 2分鐘 = 2400 ticks
            player.addEffect(new MobEffectInstance(effect, 2400, amplifier));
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