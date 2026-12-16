package com.ugar.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Гуманоидная модель (раскладка скина 64x64 как у Стива).
 * У Диева в руках, прямо в модели, нож (правая рука) и «розочка» (левая рука).
 */
public class UgarHumanoidModel extends EntityModel<UgarHumanoidRenderState> {
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final boolean armed;

	public UgarHumanoidModel(ModelPart root, boolean armed) {
		super(root);
		this.head = root.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.armed = armed;
	}

	private static PartDefinition[] baseBody(MeshDefinition mesh, boolean girl) {
		PartDefinition root = mesh.getRoot();
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		if (girl) {
			head.addOrReplaceChild("tail_r", CubeListBuilder.create().texOffs(0, 32).addBox(-6.0F, -6.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.ZERO);
			head.addOrReplaceChild("tail_l", CubeListBuilder.create().texOffs(0, 32).addBox(4.0F, -6.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.ZERO);
		}
		root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition rArm = root.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		PartDefinition lArm = root.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		return new PartDefinition[] {rArm, lArm};
	}

	public static LayerDefinition createDievLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition[] arms = baseBody(mesh, false);
		PartDefinition rArm = arms[0];
		PartDefinition lArm = arms[1];
		// нож в правой руке (лезвие смотрит вперёд)
		rArm.addOrReplaceChild("knife_blade", CubeListBuilder.create().texOffs(0, 34).addBox(-0.5F, -1.0F, -9.0F, 1.0F, 2.0F, 8.0F), PartPose.offset(-1.0F, 10.0F, 0.0F));
		rArm.addOrReplaceChild("knife_handle", CubeListBuilder.create().texOffs(20, 34).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 3.0F), PartPose.offset(-1.0F, 10.0F, 0.0F));
		// «розочка» в левой руке: горлышко в кулаке, зубчатое разбитое донышко вперёд
		lArm.addOrReplaceChild("bottle_body", CubeListBuilder.create().texOffs(48, 48).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 5.0F), PartPose.offset(1.0F, 10.0F, 0.0F));
		lArm.addOrReplaceChild("bottle_neck", CubeListBuilder.create().texOffs(32, 34).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 3.0F), PartPose.offset(1.0F, 10.0F, 0.0F));
		lArm.addOrReplaceChild("bottle_spikes", CubeListBuilder.create().texOffs(44, 34)
				.addBox(-1.5F, -1.5F, -8.0F, 1.0F, 1.0F, 2.0F)
				.addBox(0.5F, -1.5F, -8.0F, 1.0F, 1.0F, 2.0F)
				.addBox(-1.5F, 0.5F, -8.0F, 1.0F, 1.0F, 2.0F)
				.addBox(0.5F, 0.5F, -8.0F, 1.0F, 1.0F, 2.0F), PartPose.offset(1.0F, 10.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createGirlLayer() {
		MeshDefinition mesh = new MeshDefinition();
		baseBody(mesh, true);
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(UgarHumanoidRenderState state) {
		super.setupAnim(state);
		float deg = (float) Math.PI / 180.0F;
		this.head.xRot = Mth.clamp(state.xRot, -60.0F, 60.0F) * deg;
		this.head.yRot = Mth.clamp(state.yRot, -50.0F, 50.0F) * deg;

		float pos = state.walkAnimationPos * 0.6662F;
		float amp = state.walkAnimationSpeed;
		this.rightLeg.xRot = Mth.cos(pos) * 1.4F * amp;
		this.leftLeg.xRot = Mth.cos(pos + Mth.PI) * 1.4F * amp;

		float bob = Mth.cos(state.ageInTicks * 0.09F) * 0.05F + 0.05F;
		float swing = state.attackAnim > 0.0F ? Mth.sin(state.attackAnim * Mth.PI) : 0.0F;

		if (this.armed) {
			// угрожающая стойка: обе руки вперёд, нож рубит при ударе
			this.rightArm.xRot = -1.2F + Mth.cos(pos) * 0.25F * amp - swing * 1.1F;
			this.rightArm.yRot = -0.2F + swing * 0.7F;
			this.leftArm.xRot = -1.0F - Mth.cos(pos) * 0.25F * amp - swing * 0.6F;
			this.leftArm.yRot = 0.2F;
		} else {
			this.rightArm.xRot = Mth.cos(pos + Mth.PI) * 1.0F * amp - swing * 1.4F;
			this.leftArm.xRot = Mth.cos(pos) * 1.0F * amp - swing * 1.4F;
			this.rightArm.yRot = 0.0F;
			this.leftArm.yRot = 0.0F;
		}
		this.rightArm.zRot = bob;
		this.leftArm.zRot = -bob;
	}
}
