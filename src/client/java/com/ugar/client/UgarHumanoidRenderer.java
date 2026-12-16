package com.ugar.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class UgarHumanoidRenderer<T extends Mob> extends MobRenderer<T, UgarHumanoidRenderState, UgarHumanoidModel> {
	private final Identifier texture;

	public UgarHumanoidRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, boolean armed, Identifier texture, float shadow) {
		super(context, new UgarHumanoidModel(context.bakeLayer(layer), armed), shadow);
		this.texture = texture;
	}

	@Override
	public UgarHumanoidRenderState createRenderState() {
		return new UgarHumanoidRenderState();
	}

	@Override
	public Identifier getTextureLocation(UgarHumanoidRenderState state) {
		return this.texture;
	}

	@Override
	public void extractRenderState(T entity, UgarHumanoidRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.attackAnim = entity.getAttackAnim(partialTick);
	}
}
