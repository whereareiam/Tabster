package me.whereareiam.tabster.platform.neoforge.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.client.ClientCommandHandler;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Gives {@code ClientCommandFilter} write access to NeoForge's client command dispatcher without reflection.
 */
@Mixin(value = ClientCommandHandler.class, remap = false)
public interface ClientCommandHandlerAccessor {
	/**
	 * Replaces NeoForge's active client command dispatcher.
	 *
	 * @param commands the filtered dispatcher
	 */
	@Accessor("commands")
	@Mutable
	static void tabster$setCommands(@NotNull CommandDispatcher<CommandSourceStack> commands) {
		throw new AssertionError();
	}
}
