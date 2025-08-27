package com.example.tea;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TeapotBlock extends Block implements EntityBlock {
    
    private static final VoxelShape SHAPE = Block.box(6, 0, 7, 11, 2, 10);
    
    public TeapotBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(2.0f, 6.0f)
                .requiresCorrectToolForDrops()
                .noOcclusion());
    }
    
    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }
    
    @Override
    public boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, @NotNull BlockPos pos) {
        // 檢查茶壺下方是否有方塊支撐
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        return belowState.isSolidRender(level, belowPos);
    }
    
    @Override
    public @NotNull BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        
        // 檢查放置位置下方是否有方塊支撐
        if (!canSurvive(level.getBlockState(pos), level, pos)) {
            return null; // 返回 null 表示無法放置
        }
        
        return this.defaultBlockState();
    }
    
    @Override
    public void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, 
                              @NotNull Block neighborBlock, @NotNull BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        
        // 檢查下方方塊是否被破壞
        if (neighborPos.equals(pos.below())) {
            if (!canSurvive(state, level, pos)) {
                // 如果下方方塊被破壞，茶壺也會被破壞
                // 先掉落茶壺物品，再破壞方塊
                level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(
                    level, 
                    pos.getX() + 0.5, 
                    pos.getY() + 0.5, 
                    pos.getZ() + 0.5, 
                    new net.minecraft.world.item.ItemStack(Tea.TEAPOT_ITEM.get())
                ));
                
                // 然後破壞茶壺方塊
                level.destroyBlock(pos, false);
            }
        }
    }
    
    @Override
    public @NotNull InteractionResult use(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TeapotBlockEntity teapotEntity) {
            ItemStack itemStack = player.getItemInHand(hand);
            
            // 第一步：添加茶葉
            if (isTeaLeaves(itemStack) && teapotEntity.canAddTeaLeaves()) {
                if (!level.isClientSide) {
                    if (teapotEntity.addTeaLeaves(itemStack)) {
                        if (!player.getAbilities().instabuild) {
                            itemStack.shrink(1);
                        }
                        
                        // 全服廣播添加茶葉的訊息
                        String teaType = "茶葉";
                        if (itemStack.is(Tea.BLACK_TEA_LEAVES.get())) {
                            teaType = "紅茶葉";
                        } else if (itemStack.is(Tea.GREEN_TEA_LEAVES.get())) {
                            teaType = "綠茶葉";
                        } else if (itemStack.is(Tea.OOLONG_TEA_LEAVES.get())) {
                            teaType = "烏龍茶葉";
                        } else if (itemStack.is(Tea.FLOWER_TEA_LEAVES.get())) {
                            teaType = "花茶葉";
                        }
                        
                        // 使用 tellraw 風格的格式，讓訊息看起來像系統訊息
                        net.minecraft.network.chat.Component message = net.minecraft.network.chat.Component.literal(
                            "[" + player.getName().getString() + "] 在茶壺中加入了 " + teaType
                        );
                        level.getServer().getPlayerList().broadcastSystemMessage(message, false);
                        
                        return InteractionResult.SUCCESS;
                    }
                }
                return InteractionResult.SUCCESS;
            }
            
            // 第二步：添加熱水
            if (itemStack.is(Tea.HOT_KETTLE.get()) && teapotEntity.canAddHotWater()) {
                HotKettleItem hotKettle = (HotKettleItem) itemStack.getItem();
                if (hotKettle.canUse(itemStack)) {
                    if (!level.isClientSide) {
                        // 先獲取當前熱水次數（添加前）
                        int waterUsesBeforeAdd = teapotEntity.getHotWaterUses();
                        
                        if (teapotEntity.addHotWater()) {
                            hotKettle.use(itemStack);
                            if (!player.getAbilities().instabuild) {
                                if (hotKettle.getDamage(itemStack) >= hotKettle.getMaxDamage(itemStack)) {
                                    itemStack.shrink(1);
                                    // 返回空燒水壺
                                    player.addItem(new ItemStack(Tea.KETTLE.get()));
                                }
                            }
                            
                            // 全服廣播訊息，讓所有玩家都能看到
                            net.minecraft.network.chat.Component message1 = net.minecraft.network.chat.Component.literal("[" + player.getName().getString() + "] 沸");
                            net.minecraft.network.chat.Component message2 = net.minecraft.network.chat.Component.literal("[" + player.getName().getString() + "] 再加入boiling water");
                            net.minecraft.network.chat.Component message3 = net.minecraft.network.chat.Component.literal("[" + player.getName().getString() + "] 像這樣多多的boiling water哎滿了");
                            
                            // 使用 tellraw 風格的格式，讓所有玩家都能看到
                            level.getServer().getPlayerList().broadcastSystemMessage(message1, false);
                            level.getServer().getPlayerList().broadcastSystemMessage(message2, false);
                            level.getServer().getPlayerList().broadcastSystemMessage(message3, false);
                            
                            // 播放音效給所有附近的玩家（包括操作者）
                            level.playSound(null, pos, TeaSounds.TEA_POURING.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                            
                            return InteractionResult.SUCCESS;
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            
            // 第三步：提取茶
            if (itemStack.is(Items.GLASS_BOTTLE) && teapotEntity.canExtractTea()) {
                if (!level.isClientSide) {
                    ItemStack teaStack = teapotEntity.extractTea();
                    if (!teaStack.isEmpty()) {
                        if (!player.getAbilities().instabuild) {
                            itemStack.shrink(1);
                        }
                        player.addItem(teaStack);
                        
                        // 全服廣播提取茶的訊息
                        String teaType = "茶";
                        if (teaStack.is(Tea.BLACK_TEA.get())) {
                            teaType = "紅茶";
                        } else if (teaStack.is(Tea.GREEN_TEA.get())) {
                            teaType = "綠茶";
                        } else if (teaStack.is(Tea.OOLONG_TEA.get())) {
                            teaType = "烏龍茶";
                        } else if (teaStack.is(Tea.FLOWER_TEA.get())) {
                            teaType = "花茶";
                        }
                        
                        // 使用 tellraw 風格的格式，讓訊息看起來像系統訊息
                        net.minecraft.network.chat.Component message = net.minecraft.network.chat.Component.literal(
                            "[" + player.getName().getString() + "] 從茶壺中提取了 " + teaType
                        );
                        level.getServer().getPlayerList().broadcastSystemMessage(message, false);
                        
                        return InteractionResult.SUCCESS;
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        
        return InteractionResult.PASS;
    }
    
    private boolean isTeaLeaves(ItemStack stack) {
        return stack.is(Tea.BLACK_TEA_LEAVES.get()) || 
               stack.is(Tea.GREEN_TEA_LEAVES.get()) || 
               stack.is(Tea.OOLONG_TEA_LEAVES.get()) ||
               stack.is(Tea.FLOWER_TEA_LEAVES.get());
    }
    
    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new TeapotBlockEntity(pos, state);
    }
}
