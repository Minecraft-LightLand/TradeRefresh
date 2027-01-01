package dev.xkmc.traderefresh.network;

import dev.xkmc.l2serial.serialization.codec.CodecAdaptor;
import dev.xkmc.traderefresh.init.TradeRefresh;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class TradeRefreshPacketHandler {

	private static final CustomPacketPayload.Type<RefreshPayload> TYPE =
			new CustomPacketPayload.Type<>(TradeRefresh.loc("refreshtoserver"));

	private static final StreamCodec<RegistryFriendlyByteBuf, RefreshPayload> CODEC =
			new CodecAdaptor<>(RefreshToServer.class).toNetwork()
					.map(RefreshPayload::new, RefreshPayload::packet);

	public TradeRefreshPacketHandler(IEventBus bus) {
		bus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar(TradeRefresh.MODID)
				.versioned("1").playToServer(TYPE, CODEC,
						(payload, context) -> payload.packet().handle(context)));
	}

	public void toServer(RefreshToServer packet) {
		ClientPacketDistributor.sendToServer(new RefreshPayload(packet));
	}

	private record RefreshPayload(RefreshToServer packet) implements CustomPacketPayload {

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

	}

}
