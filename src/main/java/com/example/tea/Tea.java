package com.example.tea;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.List;
import net.minecraft.world.item.BlockItem;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Tea.MODID)
public class Tea
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "tea";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "tea" namespace
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "tea" namespace
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "tea" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    // Create a Deferred Register to hold BlockEntityTypes which will all be registered under the "tea" namespace
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    
    // Create a Deferred Register to hold MobEffects which will all be registered under the "tea" namespace
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MODID);

    public static final RegistryObject<Item> BLACK_TEA_LEAVES = ITEMS.register("black_tea_leaves", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GREEN_TEA_LEAVES = ITEMS.register("green_tea_leaves", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> OOLONG_TEA_LEAVES = ITEMS.register("oolong_tea_leaves", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLOWER_TEA_LEAVES = ITEMS.register("flower_tea_leaves", FlowerTeaLeaves::new);

    public static final RegistryObject<Item> BLACK_TEA = ITEMS.register("black_tea", BlackTeaDrinkItem::new);
    public static final RegistryObject<Item> GREEN_TEA = ITEMS.register("green_tea", GreenTeaDrinkItem::new);
    public static final RegistryObject<Item> OOLONG_TEA = ITEMS.register("oolong_tea", OolongTeaDrinkItem::new);
    public static final RegistryObject<Item> FLOWER_TEA = ITEMS.register("flower_tea", FlowerTeaDrinkItem::new);

    // 燒水壺系列
    public static final RegistryObject<Item> KETTLE = ITEMS.register("kettle", KettleItem::new);
    public static final RegistryObject<Item> COLD_KETTLE = ITEMS.register("cold_kettle", ColdKettleItem::new);
    public static final RegistryObject<Item> HOT_KETTLE = ITEMS.register("hot_kettle", HotKettleItem::new);

    // 茶壺方塊
    public static final RegistryObject<Block> TEAPOT = BLOCKS.register("teapot", TeapotBlock::new);
    public static final RegistryObject<Item> TEAPOT_ITEM = ITEMS.register("teapot", () -> new BlockItem(TEAPOT.get(), new Item.Properties()));
    
    // 茶壺方塊實體
    public static final RegistryObject<BlockEntityType<TeapotBlockEntity>> TEAPOT_BLOCK_ENTITY = BLOCK_ENTITIES.register("teapot", 
        () -> BlockEntityType.Builder.of(TeapotBlockEntity::new, TEAPOT.get()).build(null));
    
    // 花茶效果
    public static final RegistryObject<MobEffect> FLOWER_TEA_EFFECT = MOB_EFFECTS.register("flower_tea_effect", () -> FlowerTeaEffect.INSTANCE);

    public Tea()
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so block entities get registered
        BLOCK_ENTITIES.register(modEventBus);
        // Register the Deferred Register to the mod event bus so mob effects get registered
        MOB_EFFECTS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so sound events get registered
        TeaSounds.SOUND_EVENTS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ForgeConfigSpec so that Forge can create and load the config file for us
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.logDirtBlock)
            LOGGER.info("DIRT BLOCK >> {}", ForgeRegistries.BLOCKS.getKey(Blocks.DIRT));

        LOGGER.info("{}{}", Config.magicNumberIntroduction, Config.magicNumber);

        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
        
        // 註冊茶葉釀造配方
        event.enqueueWork(() -> {
            net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(new BlackTeaBrewingRecipe());
            net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(new GreenTeaBrewingRecipe());
            net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(new OolongTeaBrewingRecipe());
            net.minecraftforge.common.brewing.BrewingRecipeRegistry.addRecipe(new FlowerTeaBrewingRecipe());
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(BLACK_TEA);
            event.accept(BLACK_TEA_LEAVES);
            event.accept(GREEN_TEA);
            event.accept(GREEN_TEA_LEAVES);
            event.accept(OOLONG_TEA);
            event.accept(OOLONG_TEA_LEAVES);
            event.accept(KETTLE);
            event.accept(COLD_KETTLE);
            event.accept(HOT_KETTLE);
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(TEAPOT_ITEM);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    // 添加農夫交易事件監聽器
    @SubscribeEvent
    public void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.FARMER) {
            List<RegistryObject<Item>> teaLeaves = List.of(Tea.BLACK_TEA_LEAVES, Tea.GREEN_TEA_LEAVES, Tea.OOLONG_TEA_LEAVES);
            event.getTrades().get(2).add((trader, rand) -> {
                RegistryObject<Item> randomTeaLeaves = teaLeaves.get(rand.nextInt(teaLeaves.size()));
                return new MerchantOffer(
                        new net.minecraft.world.item.ItemStack(Items.EMERALD, 1),
                        new net.minecraft.world.item.ItemStack(randomTeaLeaves.get(), 1),
                        10, 2, 0.05f
                );
            });
        }
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            // Some client setup code
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        }
        
        @SubscribeEvent
        public static void onRegisterLayerDefinitions(net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event)
        {
            // 註冊茶壺模型層 - 必須在渲染器之前
            LOGGER.info("Registering Teapot model layer definition");
            event.registerLayerDefinition(TeapotBlockModel.LAYER_LOCATION, TeapotBlockModel::createBodyLayer);
        }
        
        @SubscribeEvent
        public static void onRegisterRenderers(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event)
        {
            // 註冊茶壺方塊實體渲染器
            LOGGER.info("Registering Teapot block entity renderer");
            event.registerBlockEntityRenderer(Tea.TEAPOT_BLOCK_ENTITY.get(), TeapotBlockEntityRenderer::new);
        }
    }
}
