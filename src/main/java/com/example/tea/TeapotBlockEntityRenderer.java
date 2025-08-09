package com.example.tea;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class TeapotBlockEntityRenderer implements BlockEntityRenderer<TeapotBlockEntity> {
    
    private final TeapotBlockModel model;
    // 測試用內建材質
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/stone");
    
    public TeapotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        System.out.println("Creating TeapotBlockEntityRenderer - TEXTURE path: " + TEXTURE);
        this.model = new TeapotBlockModel(context.bakeLayer(TeapotBlockModel.LAYER_LOCATION));
        System.out.println("TeapotBlockEntityRenderer created successfully");
    }
    
    @Override
    public void render(@NotNull TeapotBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, 
                      @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        
        // 檢查模型是否為空
        if (this.model == null) {
            System.out.println("Teapot model is NULL!");
            return;
        }
        
        poseStack.pushPose();
        
        // 調整位置和縮放
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        
        // 渲染模型
        System.out.println("Rendering teapot with texture: " + TEXTURE);
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entitySolid(TEXTURE));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        
        poseStack.popPose();
    }
}
