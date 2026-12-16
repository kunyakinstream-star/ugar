package com.ugar.client;

import com.ugar.UgarMod;
import com.ugar.entity.AnimeGirlEntity;
import com.ugar.entity.DievEntity;
import com.ugar.entity.ModEntityTypes;
import com.ugar.network.UgarSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class UgarClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModModelLayers.register();

		EntityRenderers.register(ModEntityTypes.DIEV,
				context -> new UgarHumanoidRenderer<DievEntity>(context, ModModelLayers.DIEV, true, UgarMod.id("textures/entity/diev.png"), 0.5F));
		EntityRenderers.register(ModEntityTypes.ANIME_GIRL,
				context -> new UgarHumanoidRenderer<AnimeGirlEntity>(context, ModModelLayers.ANIME_GIRL, false, UgarMod.id("textures/entity/anime_girl.png"), 0.4F));
		EntityRenderers.register(ModEntityTypes.DRAGON, DragonRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(UgarSyncPayload.TYPE, (payload, context) -> UgarClientState.apply(payload));
		ClientTickEvents.END_CLIENT_TICK.register(UgarClientState::tick);
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, UgarMod.id("ugar_hud"), UgarHud::extract);
	}
}
