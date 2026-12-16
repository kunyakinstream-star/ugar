package com.ugar.client;

import com.ugar.UgarMod;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;

public final class ModModelLayers {
	public static final ModelLayerLocation DIEV = new ModelLayerLocation(UgarMod.id("diev"), "main");
	public static final ModelLayerLocation ANIME_GIRL = new ModelLayerLocation(UgarMod.id("anime_girl"), "main");
	public static final ModelLayerLocation DRAGON = new ModelLayerLocation(UgarMod.id("dragon"), "main");

	public static void register() {
		ModelLayerRegistry.registerModelLayer(DIEV, UgarHumanoidModel::createDievLayer);
		ModelLayerRegistry.registerModelLayer(ANIME_GIRL, UgarHumanoidModel::createGirlLayer);
		ModelLayerRegistry.registerModelLayer(DRAGON, DragonModel::createLayer);
	}

	private ModModelLayers() {
	}
}
