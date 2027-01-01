package dev.xkmc.traderefresh.mixin;

import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(Villager.class)
public interface VillagerAccessor {

	@Invoker
	void callUpdateTrades();

}
