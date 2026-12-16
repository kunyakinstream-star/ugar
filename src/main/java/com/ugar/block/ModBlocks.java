package com.ugar.block;

import com.ugar.UgarMod;
import com.ugar.item.MuscatBottleItem;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
	public static final ResourceKey<Block> MUSCAT_BOTTLE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, UgarMod.id("muscat_bottle"));
	public static final ResourceKey<Item> MUSCAT_BOTTLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, UgarMod.id("muscat_bottle"));

	public static final Block MUSCAT_BOTTLE = Registry.register(
			BuiltInRegistries.BLOCK,
			MUSCAT_BOTTLE_BLOCK_KEY,
			new MuscatBottleBlock(BlockBehaviour.Properties.of()
					.sound(SoundType.GLASS)
					.instabreak()
					.noOcclusion()
					.setId(MUSCAT_BOTTLE_BLOCK_KEY))
	);

	/** Предмет-бутылка: ПКМ — выпить, Shift+ПКМ по блоку — поставить. */
	public static final Item MUSCAT_BOTTLE_ITEM = Registry.register(
			BuiltInRegistries.ITEM,
			MUSCAT_BOTTLE_ITEM_KEY,
			new MuscatBottleItem(MUSCAT_BOTTLE, new Item.Properties()
					.setId(MUSCAT_BOTTLE_ITEM_KEY)
					.useBlockDescriptionPrefix()
					.stacksTo(16)
					.component(DataComponents.CONSUMABLE, Consumables.defaultDrink().consumeSeconds(2.0F).build())
					.usingConvertsTo(Items.GLASS_BOTTLE))
	);

	public static void initialize() {
	}

	private ModBlocks() {
	}
}
