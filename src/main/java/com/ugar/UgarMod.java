package com.ugar;

import com.ugar.block.ModBlocks;
import com.ugar.entity.ModEntityTypes;
import com.ugar.item.ModItems;
import com.ugar.network.UgarSyncPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UgarMod implements ModInitializer {
	public static final String MOD_ID = "ugar";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(UgarSyncPayload.TYPE, UgarSyncPayload.CODEC);

		ModBlocks.initialize();
		ModItems.initialize();
		ModEntityTypes.initialize();

		ServerTickEvents.END_SERVER_TICK.register(UgarManager::tick);
		LOGGER.info("UGAR загружен. Пей аккуратно.");
	}
}
