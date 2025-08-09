package com.example.tea;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class TeapotBlockModel extends Model {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("tea", "teapot"), "main");
    private final ModelPart body;
    private final ModelPart spout;
    private final ModelPart handle;

    public TeapotBlockModel(ModelPart root) {
        super(RenderType::entitySolid);
        this.body = root.getChild("body");
        this.spout = root.getChild("spout");
        this.handle = root.getChild("handle");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // 茶壺主體 - 使用紋理的上半部分 (0,0 到 3,2)
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -1.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        // 茶壺嘴 - 使用紋理的下半部分 (0,3 到 2,4)
        partdefinition.addOrReplaceChild("spout", CubeListBuilder.create().texOffs(0, 3).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        // 茶壺把手 - 使用紋理的右側部分 (3,0 到 4,2)
        partdefinition.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(3, 0).addBox(1.0F, -1.5F, 0.0F, 1.0F, 0.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(3, 0).addBox(2.0F, -1.5F, 0.0F, 0.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(3, 0).addBox(1.0F, -0.5F, 0.0F, 1.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 16, 16);
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        System.out.println("TeapotBlockModel.renderToBuffer called");
        body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        spout.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        handle.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
