package com.ugar.network;

import com.ugar.UgarMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Сервер -> клиент: текущий уровень Угара и прогресс трипа (tripAge = -1, если трипа нет). */
public record UgarSyncPayload(float level, int tripAge, int tripLength) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<UgarSyncPayload> TYPE = new CustomPacketPayload.Type<>(UgarMod.id("sync"));

	public static final StreamCodec<RegistryFriendlyByteBuf, UgarSyncPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT, UgarSyncPayload::level,
			ByteBufCodecs.VAR_INT, UgarSyncPayload::tripAge,
			ByteBufCodecs.VAR_INT, UgarSyncPayload::tripLength,
			UgarSyncPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
