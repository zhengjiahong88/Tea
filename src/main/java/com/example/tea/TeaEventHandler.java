package com.example.tea;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Tea.MODID)
public class TeaEventHandler {
    
    @SubscribeEvent
    public static void onItemPickup(PlayerEvent.ItemPickupEvent event) {
        ItemStack itemStack = event.getStack();
        
        // 檢查是否是燒水壺（沸水）
        if (itemStack.is(Tea.HOT_KETTLE.get())) {
            ServerPlayer player = (ServerPlayer) event.getEntity();
            
            System.out.println("Hot kettle picked up by: " + player.getName().getString());
            
            // 播放音效
            player.level().playSound(null, player.blockPosition(), 
                TeaSounds.HOT_KETTLE_TAKE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            
            // 發送聊天訊息
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("出不燙不燙"));
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("哦哦沸沸沸"));
        }
    }
    
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack itemStack = event.getCrafting();
        
        // 檢查是否是燒水壺（沸水）- 這包括熔爐燒製
        if (itemStack.is(Tea.HOT_KETTLE.get())) {
            ServerPlayer player = (ServerPlayer) event.getEntity();
            
            System.out.println("Hot kettle crafted/smelted by: " + player.getName().getString());
            
            // 播放音效
            player.level().playSound(null, player.blockPosition(), 
                TeaSounds.HOT_KETTLE_TAKE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            
            // 發送聊天訊息
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("出不燙不燙"));
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("哦哦沸沸沸"));
        }
    }
}
