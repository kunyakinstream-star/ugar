package com.ugar.item;

import com.ugar.UgarManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Водка с Диева. Крепче вина: две бутылки — и ты в трипе. */
public class VodkaItem extends Item {
	public static final float UGAR_PER_BOTTLE = 50.0F;

	public VodkaItem(Properties properties) {
		super(properties);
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
