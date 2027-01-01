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
		if (ModList.get().isLoaded("emi")) {
			try {
				ItemStack stack = EmiImpl.getHoveredStack();
				if (!stack.isEmpty()) return stack;
			} catch (Throwable ignored) {
			}
		}
		if (ModList.get().isLoaded("roughlyenoughitems")) {
			try {
				ItemStack stack = ReiImpl.getHoveredStack();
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

	private static class EmiImpl {

		static ItemStack getHoveredStack() {
			var interaction = dev.emi.emi.api.EmiApi.getHoveredStack(true);
			if (interaction == null || interaction.isEmpty()) return ItemStack.EMPTY;
			var emiIngredient = interaction.getStack();
			if (emiIngredient == null || emiIngredient.isEmpty()) return ItemStack.EMPTY;
			var stacks = emiIngredient.getEmiStacks();
			if (stacks.isEmpty()) return ItemStack.EMPTY;
			ItemStack stack = stacks.get(0).getItemStack();
			return stack == null ? ItemStack.EMPTY : stack;
		}
	}

	private static class ReiImpl {

		static ItemStack getHoveredStack() {
			var overlay = me.shedaniel.rei.api.client.REIRuntime.getInstance().getOverlay();
			if (overlay.isEmpty()) return ItemStack.EMPTY;
			var screenOverlay = overlay.get();
			var focusedStack = screenOverlay.getEntryList().getFocusedStack();
			ItemStack stack = getItemStack(focusedStack);
			if (!stack.isEmpty()) return stack;
			var favoritesList = screenOverlay.getFavoritesList();
			if (favoritesList.isPresent()) {
				focusedStack = favoritesList.get().getFocusedStack();
				stack = getItemStack(focusedStack);
				if (!stack.isEmpty()) return stack;
			}
			return ItemStack.EMPTY;
		}

		private static ItemStack getItemStack(me.shedaniel.rei.api.common.entry.EntryStack<?> focusedStack) {
			Object value = focusedStack.getValue();
			if (value instanceof ItemStack itemStack && !itemStack.isEmpty()) {
				return itemStack;
			}
			return ItemStack.EMPTY;
		}

	}

}
