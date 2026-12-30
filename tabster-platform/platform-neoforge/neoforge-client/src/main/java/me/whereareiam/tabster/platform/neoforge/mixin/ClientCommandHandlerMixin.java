package me.whereareiam.tabster.platform.neoforge.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.platform.neoforge.client.ClientCommandDoor;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.neoforged.neoforge.client.ClientCommandHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Filters NeoForge's client command tree before it is merged into tab-completion suggestions, and keeps the active client
 * dispatcher aligned with it.
 */
@Mixin(value = ClientCommandHandler.class, remap = false)
abstract class ClientCommandHandlerMixin {
	@Shadow
	private static CommandDispatcher<CommandSourceStack> commands;

	@ModifyArg(
			method = "mergeServerCommands",
			at = @At(
					value = "INVOKE",
					target = "Lnet/neoforged/neoforge/server/command/CommandHelper;mergeCommandNode("
							+ "Lcom/mojang/brigadier/tree/CommandNode;"
							+ "Lcom/mojang/brigadier/tree/CommandNode;"
							+ "Ljava/util/Map;"
							+ "Ljava/lang/Object;"
							+ "Lcom/mojang/brigadier/Command;"
							+ "Ljava/util/function/Function;)V"
			),
			index = 0
	)
	private static CommandNode<CommandSourceStack> tabster$filterClientCommands(
			CommandNode<CommandSourceStack> clientRoot,
			@Local(argsOnly = true) CommandDispatcher<SharedSuggestionProvider> serverCommands
	) {
		RootCommandNode<CommandSourceStack> filtered = ClientCommandDoor.filter().merge(
				(RootCommandNode<CommandSourceStack>) clientRoot,
				serverCommands.getRoot()
		);
		commands = new CommandDispatcher<>(filtered);

		return filtered;
	}
}
