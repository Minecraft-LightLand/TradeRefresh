package dev.xkmc.traderefresh.init;

import dev.xkmc.l2serial.serialization.custom_handler.Handlers;
import dev.xkmc.traderefresh.network.RefreshToServer;
import dev.xkmc.traderefresh.network.TradeRefreshPacketHandler;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(TradeRefresh.MODID)
@EventBusSubscriber(modid = TradeRefresh.MODID)
public class TradeRefresh {

	public static final String MODID = "traderefresh";
	public static final Logger LOGGER = LogManager.getLogger();

	public static TradeRefreshPacketHandler HANDLER;

	public TradeRefresh(IEventBus bus) {
		Handlers.register();
		TRConfig.init();
		HANDLER = new TradeRefreshPacketHandler(bus);
	}

	@SubscribeEvent
	public static void onCommonInit(FMLCommonSetupEvent event) {
	}

	public static Identifier loc(String id) {
		return Identifier.fromNamespaceAndPath(MODID, id);
	}

}
