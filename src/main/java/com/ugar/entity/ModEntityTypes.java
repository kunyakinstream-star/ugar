package com.ugar.entity;

import com.ugar.UgarMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

public final class ModEntityTypes {
	public static final ResourceKey<EntityType<?>> DIEV_KEY = key("diev");
	public static final ResourceKey<EntityType<?>> ANIME_GIRL_KEY = key("anime_girl");
	public static final ResourceKey<EntityType<?>> DRAGON_KEY = key("dragon");

	public static final EntityType<DievEntity> DIEV = register(
			DIEV_KEY,
			EntityType.Builder.<DievEntity>of(DievEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F),
			DievEntity.createDievAttributes()
	);

	public static final EntityType<AnimeGirlEntity> ANIME_GIRL = register(
			ANIME_GIRL_KEY,
			EntityType.Builder.<AnimeGirlEntity>of(AnimeGirlEntity::new, MobCategory.MONSTER).sized(0.6F, 1.8F),
			AnimeGirlEntity.createGirlAttributes()
	);

	public static final EntityType<DragonEntity> DRAGON = register(
			DRAGON_KEY,
			EntityType.Builder.<DragonEntity>of(DragonEntity::new, MobCategory.MONSTER).sized(1.1F, 0.9F),
			DragonEntity.createDragonAttributes()
	);

	private static ResourceKey<EntityType<?>> key(String name) {
		return ResourceKey.create(Registries.ENTITY_TYPE, UgarMod.id(name));
	}

	private static <T extends Entity> EntityType<T> register(ResourceKey<EntityType<?>> key, EntityType.Builder<T> builder) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static <T extends LivingEntity> EntityType<T> register(ResourceKey<EntityType<?>> key, EntityType.Builder<T> builder, AttributeSupplier.Builder attributes) {
		EntityType<T> type = register(key, builder);
		FabricDefaultAttributeRegistry.register(type, attributes);
		return type;
	}

	public static void initialize() {
	}

	private ModEntityTypes() {
	}
}
