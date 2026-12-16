package com.ugar.item;

import com.ugar.UgarManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class MuscatBottleItem extends BlockItem {
	/** Сколько Угара даёт одна бутылка (5 бутылок = 100 = полный трип). */
	public static final float UGAR_PER_BOTTLE = 20.0F;

	public MuscatBottleItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player != null && player.isShiftKeyDown()) {
			return super.useOn(context); // Shift + ПКМ — поставить бутылку
		}
		return InteractionResult.PASS; // обычный ПКМ — выпить (use)
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		ItemStack result = super.finishUsingItem(stack, level, entity);
		if (!level.isClientSide() && entity instanceof ServerPlayer player) {
			UgarManager.addUgar(player, UGAR_PER_BOTTLE);
		}
		return result;
	}
}
