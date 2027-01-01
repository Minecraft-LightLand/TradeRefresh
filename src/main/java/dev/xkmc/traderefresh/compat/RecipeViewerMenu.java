package dev.xkmc.traderefresh.compat;

import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.fml.ModList;

public class RecipeViewerMenu {

	public static boolean anythingMatched(MerchantMenu menu) {
		ItemStack stack = getHoveredStack();
		return !stack.isEmpty() && matchesOffers(menu, stack);
	}

	public static ItemStack getHoveredStack() {
		if (ModList.get().isLoaded("jei")) {
			try {
				ItemStack stack = JeiImpl.getHoveredStack();
				if (!stack.isEmpty()) return stack;
			} catch (Throwable ignored) {
			}
		}
		return ItemStack.EMPTY;
	}

	public static boolean matchesOffers(MerchantMenu menu, ItemStack stack) {
		for (MerchantOffer e : menu.trader.getOffers()) {
			if (matchItem(e.getResult(), stack)) return true;
			if (matchItem(e.getCostA(), stack)) return true;
			if (matchItem(e.getCostB(), stack)) return true;
		}
		return false;
	}

	private static boolean matchItem(ItemStack avail, ItemStack chosen) {
		return chosen.getComponentsPatch().isEmpty() && chosen.getItem() == avail.getItem() ||
				ItemStack.isSameItemSameComponents(chosen, avail);
	}

	private static class JeiImpl {

		static ItemStack getHoveredStack() {
			var runtime = MyJeiPlugin.getRuntime();
			if (runtime == null) return ItemStack.EMPTY;
			var stack = runtime.getBookmarkOverlay().getItemStackUnderMouse();
			if (stack == null || stack.isEmpty()) {
				stack = runtime.getIngredientListOverlay().getIngredientUnderMouse(
						mezz.jei.api.constants.VanillaTypes.ITEM_STACK);
				if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
			}
			return stack;
		}
	}

}
