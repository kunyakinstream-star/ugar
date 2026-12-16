package com.ugar.item;

import com.ugar.UgarMod;
import com.ugar.block.ModBlocks;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;

public final class ModItems {
	public static final ResourceKey<Item> VODKA_KEY = ResourceKey.create(Registries.ITEM, UgarMod.id("vodka"));

	public static final Item VODKA = Registry.register(
			BuiltInRegistries.ITEM,
			VODKA_KEY,
			new VodkaItem(new Item.Properties()
					.setId(VODKA_KEY)
					.stacksTo(16)
					.component(DataComponents.CONSUMABLE, Consumables.defaultDrink().consumeSeconds(2.0F).build())
					.usingConvertsTo(Items.GLASS_BOTTLE))
	);

	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(tab -> {
			tab.accept(ModBlocks.MUSCAT_BOTTLE_ITEM);
			tab.accept(VODKA);
		});
	}

	private ModItems() {
	}
}
