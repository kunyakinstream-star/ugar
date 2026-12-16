package com.ugar.client;

import com.ugar.UgarMod;
import com.ugar.entity.DragonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class DragonRenderer extends MobRenderer<DragonEntity, DragonRenderState, DragonModel> {
	private static final Identifier[] TEXTURES = {
			UgarMod.id("textures/entity/dragon_fire.png"),
			UgarMod.id("textures/entity/dragon_ice.png"),
			UgarMod.id("textures/entity/dragon_void.png"),
	};

	public DragonRenderer(EntityRendererProvider.Context context) {
		super(context, new DragonModel(context.bakeLayer(ModModelLayers.DRAGON)), 0.5F);
	}

	@Override
	public DragonRenderState createRenderState() {
		return new DragonRenderState();
	}

	@Override
	public Identifier getTextureLocation(DragonRenderState state) {
		return TEXTURES[clampVariant(state.variant)];
	}

	private static int clampVariant(int v) {
		return Math.max(0, Math.min(TEXTURES.length - 1, v));
	}

	@Override
	public void extractRenderState(DragonEntity entity, DragonRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.variant = entity.getVariant();
	}
}
