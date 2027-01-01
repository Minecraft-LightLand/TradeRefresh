package dev.xkmc.traderefresh.client;

import dev.xkmc.traderefresh.compat.RecipeViewerMenu;
import dev.xkmc.traderefresh.init.Keys;
import dev.xkmc.traderefresh.init.TRConfig;
import dev.xkmc.traderefresh.init.TradeRefresh;
import dev.xkmc.traderefresh.network.RefreshToServer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class TradeScreenEventHandler {

	private static int pendingRecipeViewerCheck = 0;
	private static MerchantMenu previousMenu = null;
	private static ItemStack pendingStack = ItemStack.EMPTY;

	@SubscribeEvent
	public static void onInventoryGuiInit(ScreenEvent.Init.Post evt) {
		if (evt.getScreen() instanceof MerchantScreen gui)
			evt.addListener(new RefreshButton(gui));
	}

	@SubscribeEvent
	public static void onKeyPressed(ScreenEvent.KeyPressed.Pre evt) {
		if (evt.getScreen() instanceof MerchantScreen gui) {
			if (Keys.REFRESH.map.matches(evt.getKeyCode(), evt.getScanCode())) {
				tryRefresh(gui, true);
			}
		}
	}

	private static void tryRefresh(MerchantScreen gui, boolean playSound) {
		if (pendingRecipeViewerCheck > 0) return;
		if (RefreshButton.isWanderingTrader(gui.getMenu())
				&& !TRConfig.COMMON.allowWanderingTraderRefresh.get()) {
			return;
		}
		if (RecipeViewerMenu.anythingMatched(gui.getMenu())) {
			return;
		}
		if (!TRConfig.COMMON.alwaysAllowRefresh.get() && gui.getMenu().getTraderXp() > 0) {
			return;
		}
		if (playSound) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		}
		previousMenu = gui.getMenu();
		pendingStack = RecipeViewerMenu.getHoveredStack().copy();
		pendingRecipeViewerCheck = 40;
		TradeRefresh.HANDLER.toServer(new RefreshToServer());
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent evt) {
		if (evt.phase != TickEvent.Phase.END) return;
		if (pendingRecipeViewerCheck <= 0) return;
		pendingRecipeViewerCheck--;
		if (pendingRecipeViewerCheck == 0) {
			clearPendingCheck();
			return;
		}
		if (!(Minecraft.getInstance().screen instanceof MerchantScreen gui)) return;
		MerchantMenu menu = gui.getMenu();
		if (menu == previousMenu || menu.getOffers().isEmpty()) return;
		if (!pendingStack.isEmpty() && RecipeViewerMenu.matchesOffers(menu, pendingStack)) {
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.0F));
		}
		clearPendingCheck();
	}

	private static void clearPendingCheck() {
		pendingRecipeViewerCheck = 0;
		previousMenu = null;
		pendingStack = ItemStack.EMPTY;
	}

	@SubscribeEvent
	public static void onMouseReleased(ScreenEvent.MouseButtonReleased.Post evt) {
		if (!(evt.getScreen() instanceof MerchantScreen)) return;
		if (RefreshButton.staticPressed == null) return;
		GuiEventListener hovered = findHovered(evt.getScreen(), evt.getMouseX(), evt.getMouseY());
		if (hovered == RefreshButton.staticPressed
				&& RefreshButton.staticPressed.active
				&& RefreshButton.staticPressed.visible) {
			tryRefresh((MerchantScreen) evt.getScreen(), false);
		}
		RefreshButton.staticPressed = null;
	}

	@SubscribeEvent
	public static void onMouseClicked(ScreenEvent.MouseButtonPressed.Post evt) {
		if (!(evt.getScreen() instanceof MerchantScreen)) return;
		GuiEventListener hovered = findHovered(evt.getScreen(), evt.getMouseX(), evt.getMouseY());
		if (hovered instanceof RefreshButton btn && btn.active && btn.visible) {
			RefreshButton.staticPressed = btn;
		}
	}

	private static GuiEventListener findHovered(net.minecraft.client.gui.screens.Screen screen, double mouseX, double mouseY) {
		for (GuiEventListener child : screen.children()) {
			if (child.isMouseOver(mouseX, mouseY)) {
				return child;
			}
		}
		return null;
	}

}
