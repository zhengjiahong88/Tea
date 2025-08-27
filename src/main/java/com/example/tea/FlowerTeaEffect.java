package com.example.tea;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Tea.MODID)
public class FlowerTeaEffect extends MobEffect {
    
    public static final FlowerTeaEffect INSTANCE = new FlowerTeaEffect();
    
    private FlowerTeaEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF69B4); // 粉紅色
    }
    
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
    
    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // 這個效果主要通過事件處理器來實現傷害減免
    }
    
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        
        // 檢查實體是否有花茶效果
        if (entity.hasEffect(INSTANCE)) {
            // 減少50%的傷害
            float damage = event.getAmount();
            float reducedDamage = damage * 0.5f;
            event.setAmount(reducedDamage);
            
            // 可選：添加一些視覺效果
            if (entity.level().isClientSide) {
                // 客戶端視覺效果
                entity.level().addParticle(
                    net.minecraft.core.particles.ParticleTypes.END_ROD,
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                    0, 0.1, 0
                );
            }
        }
    }
}
