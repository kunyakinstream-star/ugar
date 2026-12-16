package com.ugar.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class DragonModel extends EntityModel<DragonRenderState> {
	private final ModelPart head;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart tail;
	private final ModelPart tailTip;

	public DragonModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.leftWing = root.getChild("left_wing");
		this.rightWing = root.getChild("right_wing");
		this.tail = root.getChild("tail");
		this.tailTip = this.tail.getChild("tail_tip");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.0F, -8.0F, 8.0F, 6.0F, 16.0F),
				PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 22).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 5.0F, 6.0F),
				PartPose.offset(0.0F, 17.0F, -8.0F));
		head.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(24, 45).addBox(1.5F, -5.0F, -3.0F, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(24, 45).addBox(-2.5F, -5.0F, -3.0F, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
		root.addOrReplaceChild("left_wing",
				CubeListBuilder.create().texOffs(0, 34).addBox(0.0F, -0.5F, -4.0F, 14.0F, 1.0F, 10.0F),
				PartPose.offset(4.0F, 15.0F, -2.0F));
		root.addOrReplaceChild("right_wing",
				CubeListBuilder.create().texOffs(0, 34).addBox(-14.0F, -0.5F, -4.0F, 14.0F, 1.0F, 10.0F),
				PartPose.offset(-4.0F, 15.0F, -2.0F));
		PartDefinition tail = root.addOrReplaceChild("tail",
				CubeListBuilder.create().texOffs(24, 22).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 8.0F),
				PartPose.offset(0.0F, 18.0F, 8.0F));
		tail.addOrReplaceChild("tail_tip",
				CubeListBuilder.create().texOffs(0, 45).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 8.0F),
				PartPose.offset(0.0F, 0.0F, 8.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(DragonRenderState state) {
		super.setupAnim(state);
		float deg = (float) Math.PI / 180.0F;
		this.head.xRot = Mth.clamp(state.xRot, -45.0F, 45.0F) * deg;
		this.head.yRot = Mth.clamp(state.yRot, -45.0F, 45.0F) * deg;
		float flap = Mth.cos(state.ageInTicks * 0.7F) * 0.7F;
		this.leftWing.zRot = flap;
		this.rightWing.zRot = -flap;
		this.tail.yRot = Mth.cos(state.ageInTicks * 0.2F) * 0.3F;
		this.tailTip.yRot = Mth.cos(state.ageInTicks * 0.2F + 0.8F) * 0.4F;
	}
}
