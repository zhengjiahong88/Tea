package com.example.tea;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class TeaSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Tea.MODID);
    
    public static final RegistryObject<SoundEvent> TEA_POURING = SOUND_EVENTS.register("tea_pouring", 
        () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Tea.MODID, "tea_pouring")));
    
    public static final RegistryObject<SoundEvent> HOT_KETTLE_TAKE = SOUND_EVENTS.register("hot_kettle_take", 
        () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Tea.MODID, "hot_kettle_take")));
}
