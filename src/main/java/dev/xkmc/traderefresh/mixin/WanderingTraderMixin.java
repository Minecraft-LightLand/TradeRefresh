package dev.xkmc.traderefresh.mixin;

import dev.xkmc.traderefresh.common.WanderingTraderAccess;
import net.minecraft.world.entity.npc.WanderingTrader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin implements WanderingTraderAccess {

	@Invoker("updateTrades")
	public abstract void callUpdateTrades();

}
