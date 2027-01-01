package dev.xkmc.traderefresh.client;

import dev.xkmc.traderefresh.compat.RecipeViewerMenu;
import dev.xkmc.traderefresh.init.Keys;
import dev.xkmc.traderefresh.init.TRConfig;
import dev.xkmc.traderefresh.init.TradeRefresh;
import dev.xkmc.traderefresh.network.RefreshToServer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(value = Dist.CLIENT, modid = TradeRefresh.MODID, bus = EventBusSubscriber.Bus.GAME)
public class TradeScreenEventHandler {

	private static int pendingRecipeViewerCheck = 0;
	private static MerchantMenu previousMenu = null;
	private static ItemStack pendingStack = ItemStack.EMPTY;

	@SubscribeEvent
	public static void onInventoryGuiInit(ScreenEvent.Init.Post evt) {
		if (evt.getScreen() instanceof MerchantScreen gui) {
			evt.addListener(new RefreshButton(gui));
		}
	}

	@SubscribeEvent
	public static void onRender(ScreenEvent.Render.Pre evt) {
		if (!(evt.getScreen() instanceof MerchantScreen gui)) return;
		for (var child : gui.children()) {
			if (child instanceof RefreshButton button) {
				button.updateVisibility();
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onKeyPressed(ScreenEvent.KeyPressed.Pre evt) {
		if (evt.getScreen() instanceof MerchantScreen gui) {
			if (Keys.REFRESH.map.matches(evt.getKeyCode(), evt.getScanCode())) {
				tryRefresh(gui, true);
			}
		}
	}

	public static void tryRefresh(MerchantScreen gui, boolean playSound) {
		if (pendingRecipeViewerCheck > 0) return;
		if (RefreshButton.isWanderingTrader(gui.getMenu())
				&& !TRConfig.SERVER.allowWanderingTraderRefresh.get()) {
			return;
		}
		if (RecipeViewerMenu.anythingMatched(gui.getMenu())) {
			return;
		}
		if (!TRConfig.SERVER.alwaysAllowRefresh.get() && gui.getMenu().getTraderXp() > 0) {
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
	public static void onClientTick(ClientTickEvent.Post evt) {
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
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.0F));
		}
		clearPendingCheck();
	}

	private static void clearPendingCheck() {
		pendingRecipeViewerCheck = 0;
		previousMenu = null;
		pendingStack = ItemStack.EMPTY;
	}

}
