package dev.xkmc.traderefresh.init;

import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;
import org.apache.commons.lang3.tuple.Pair;

public class TRConfig {

	public static class Client {

		public final ModConfigSpec.BooleanValue showEnchProperties;
		public final ModConfigSpec.EnumValue<ButtonSide> buttonSide;

		Client(ModConfigSpec.Builder builder) {
			showEnchProperties = builder.comment("Show enchantment properties like tradeable and enchantable")
					.comment("Will not work when Apotheosis is installed")
					.define("showEnchProperties", false);
			buttonSide = builder.comment("Which side of the screen to place the refresh button")
					.defineEnum("buttonSide", ButtonSide.LEFT);
		}

	}

	public enum ButtonSide implements TranslatableEnum {
		LEFT, RIGHT;

		@Override
		public Component getTranslatedName() {
			return Component.translatable("traderefresh.configuration.enum.buttonSide." + name());
		}
	}

	public static class Server {

		public final ModConfigSpec.BooleanValue alwaysAllowRefresh;
		public final ModConfigSpec.BooleanValue allowEmeraldBlockForceRestock;
		public final ModConfigSpec.BooleanValue allowWanderingTraderRefresh;

		Server(ModConfigSpec.Builder builder) {
			alwaysAllowRefresh = builder.comment("Always allow refreshing trade.")
					.comment(" Only trades added at current villager level will be refreshed.")
					.define("alwaysAllowRefresh", false);
			allowEmeraldBlockForceRestock = builder.comment("Allow player to use emerald block to force restock")
					.define("allowEmeraldBlockForceRestock", true);
			allowWanderingTraderRefresh = builder.comment("Allow refreshing wandering trader trades.")
					.comment("All trades will be rerolled. The refresh button is hidden when disabled.")
					.define("allowWanderingTraderRefresh", false);
		}

	}

	public static final ModConfigSpec CLIENT_SPEC;
	public static final Client CLIENT;

	public static final ModConfigSpec SERVER_SPEC;
	public static final Server SERVER;

	static {
		final Pair<Client, ModConfigSpec> client = new ModConfigSpec.Builder().configure(Client::new);
		CLIENT_SPEC = client.getRight();
		CLIENT = client.getLeft();

		final Pair<Server, ModConfigSpec> common = new ModConfigSpec.Builder().configure(Server::new);
		SERVER_SPEC = common.getRight();
		SERVER = common.getLeft();
	}

	public static void init() {
		register(ModConfig.Type.CLIENT, CLIENT_SPEC);
		register(ModConfig.Type.SERVER, SERVER_SPEC);
	}

	private static void register(ModConfig.Type type, IConfigSpec spec) {
		var mod = ModLoadingContext.get().getActiveContainer();
		String path = "l2_configs/" + mod.getModId() + "-" + type.extension() + ".toml";
		ModLoadingContext.get().getActiveContainer().registerConfig(type, spec, path);
	}

}
