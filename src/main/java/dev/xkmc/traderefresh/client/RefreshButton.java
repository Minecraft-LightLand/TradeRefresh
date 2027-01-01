package dev.xkmc.traderefresh.client;

import dev.xkmc.traderefresh.init.Keys;
import dev.xkmc.traderefresh.init.TRConfig;
import dev.xkmc.traderefresh.init.TradeRefresh;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MerchantMenu;
import net.neoforged.fml.ModList;

public class RefreshButton extends Button {

	private static final ResourceLocation TEXTURE_NORMAL = ResourceLocation.fromNamespaceAndPath(TradeRefresh.MODID, "textures/gui/refresh_button.png");
	private static final ResourceLocation TEXTURE_DISABLED = ResourceLocation.fromNamespaceAndPath(TradeRefresh.MODID, "textures/gui/refresh_button_disabled.png");
	private static final ResourceLocation TEXTURE_HIGHLIGHTED = ResourceLocation.fromNamespaceAndPath(TradeRefresh.MODID, "textures/gui/refresh_button_highlighted.png");
	private static final ResourceLocation TEXTURE_PRESSED = ResourceLocation.fromNamespaceAndPath(TradeRefresh.MODID, "textures/gui/refresh_button_pressed.png");
	private static final ResourceLocation TEXTURE_PRESSED_HIGHLIGHTED = ResourceLocation.fromNamespaceAndPath(TradeRefresh.MODID, "textures/gui/refresh_button_pressed_highlighted.png");

	private final MerchantScreen parent;
	private boolean pressed;

	public RefreshButton(MerchantScreen parent) {
		super(getButtonX(parent), getButtonY(parent), 18, 18,
				Component.translatable("traderefresh.button.narration"),
				b -> {},
				DEFAULT_NARRATION);
		this.parent = parent;
		this.visible = false;
	}

	private static int getButtonX(MerchantScreen parent) {
		if (TRConfig.CLIENT.buttonSide.get() == TRConfig.ButtonSide.LEFT) {
			return parent.getGuiLeft() + 102;
		}
		return parent.getGuiLeft() + parent.getXSize() - 22;
	}

	private static int getButtonY(MerchantScreen parent) {
		if (TRConfig.CLIENT.buttonSide.get() == TRConfig.ButtonSide.LEFT) {
			return parent.getGuiTop() + 17;
		}
		return parent.getGuiTop() + 4;
	}

	static boolean isWanderingTrader(MerchantMenu menu) {
		return !menu.getOffers().isEmpty() && !menu.showProgressBar() && !menu.canRestock();
	}

	void updateVisibility() {
		MerchantMenu menu = parent.getMenu();
		this.visible = !menu.getOffers().isEmpty() && (!isWanderingTrader(menu)
				|| TRConfig.SERVER.allowWanderingTraderRefresh.get());
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (this.visible && this.active && this.isMouseOver(mouseX, mouseY)) {
			pressed = true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (this.visible && this.isHovered() && this.active) {
			TradeScreenEventHandler.tryRefresh(parent, false);
		}
		pressed = false;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		this.active = TRConfig.SERVER.alwaysAllowRefresh.get() || parent.getMenu().getTraderXp() == 0;

		if (this.active) {
			Component tooltip = Component.translatable("traderefresh.button.tooltip",
					Keys.REFRESH.map.getTranslatedKeyMessage());
			if (isWanderingTrader(parent.getMenu())) {
				tooltip = tooltip.copy().append("\n")
						.append(Component.translatable("traderefresh.button.tooltip.wandering_trader")
								.withStyle(ChatFormatting.GRAY));
			}
			String recipeViewerName = getRecipeViewerName();
			if (recipeViewerName != null) {
				tooltip = tooltip.copy().append("\n")
						.append(Component.translatable("traderefresh.tooltip_recipe_viewer", recipeViewerName)
								.withStyle(ChatFormatting.GRAY));
			}
			this.setTooltip(Tooltip.create(tooltip));
		} else {
			this.setTooltip(Tooltip.create(Component.translatable("traderefresh.button.disabled")));
		}

		ResourceLocation texture;
		if (!this.active) {
			texture = TEXTURE_DISABLED;
		} else if (pressed) {
			texture = this.isHovered() ? TEXTURE_PRESSED_HIGHLIGHTED : TEXTURE_PRESSED;
		} else if (this.isHovered()) {
			texture = TEXTURE_HIGHLIGHTED;
		} else {
			texture = TEXTURE_NORMAL;
		}

		g.blit(texture, this.getX(), this.getY(), 0, 0, 18, 18, 18, 18);
	}

	private static String getRecipeViewerName() {
		boolean jei = ModList.get().isLoaded("jei");
		boolean emi = ModList.get().isLoaded("emi");
		boolean rei = ModList.get().isLoaded("roughlyenoughitems");
		if (rei) return "REI";
		if (emi) return "EMI";
		if (jei) return "JEI";
		return null;
	}

}
