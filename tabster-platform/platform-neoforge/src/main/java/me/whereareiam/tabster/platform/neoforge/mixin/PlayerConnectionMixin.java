package me.whereareiam.tabster.platform.neoforge.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestions;
import me.whereareiam.tabster.platform.neoforge.TabsterDoor;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.CompletableFuture;

/**
 * Asks Tabster about every command a player sends, typed or clicked, and every one their client wants completed. What the
 * server, a data pack or a command block runs does not come this way.
 */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class PlayerConnectionMixin {
	@Shadow
	public ServerPlayer player;

	@WrapWithCondition(
			method = {"performUnsignedChatCommand", "performSignedChatCommand"},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/commands/Commands;performCommand(Lcom/mojang/brigadier/ParseResults;Ljava/lang/String;)V"
			)
	)
	private boolean tabster$admits(Commands commands, ParseResults<CommandSourceStack> parsed, String command) {
		return TabsterDoor.commands().admits(player, parsed);
	}

	@WrapOperation(
			method = "handleCustomCommandSuggestions",
			at = @At(
					value = "INVOKE",
					target = "Lcom/mojang/brigadier/CommandDispatcher;getCompletionSuggestions(Lcom/mojang/brigadier/ParseResults;)"
							+ "Ljava/util/concurrent/CompletableFuture;",
					remap = false
			)
	)
	private CompletableFuture<Suggestions> tabster$suggest(
			CommandDispatcher<CommandSourceStack> dispatcher,
			ParseResults<CommandSourceStack> parsed,
			Operation<CompletableFuture<Suggestions>> original
	) {
		return TabsterDoor.commands().suggested(player, parsed);
	}
}
