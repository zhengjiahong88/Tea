package com.example.tea;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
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
                            
                            // 在聊天室顯示三行訊息
                            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("沸"));
                            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("再加入boiling water"));
                            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("像這樣多多的boiling water哎滿了"));
                            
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
               stack.is(Tea.OOLONG_TEA_LEAVES.get());
    }
    
    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new TeapotBlockEntity(pos, state);
    }
}
