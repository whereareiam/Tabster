package me.whereareiam.tabster.platform.neoforge.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.platform.neoforge.TabsterDoor;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Sends a player's client only the commands their groups list.
 */
@Mixin(Commands.class)
abstract class CommandsMixin {
	@ModifyArg(
			method = "sendCommands",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/network/protocol/game/ClientboundCommandsPacket;"
							+ "<init>(Lcom/mojang/brigadier/tree/RootCommandNode;)V"
			)
	)
	private RootCommandNode<SharedSuggestionProvider> tabster$listed(
			RootCommandNode<SharedSuggestionProvider> root,
			@Local(argsOnly = true) ServerPlayer player
	) {
		return TabsterDoor.commands().listed(player, root);
	}
}
