package me.whereareiam.tabster.platform.neoforge.player;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import io.netty.buffer.Unpooled;
import me.whereareiam.tabster.adapter.brigadier.CommandTree;
import me.whereareiam.tabster.common.reach.CommandRule;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlagSet;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PlayerFilterTest {
	private static final SuggestionProvider<SharedSuggestionProvider> ASK_SERVER =
			SuggestionProviders.getProvider(ResourceLocation.withDefaultNamespace("ask_server"));

	// What a client reads from the tree it is sent: it asks the server for an argument's values only when it is told to.
	@Test
	void aClientAsksTheServerForValuesThatAreListedApart() {
		assertSame(ASK_SERVER, received(rules("mode").blocked(CommandRule.of("mode creative"))).getCustomSuggestions());
		assertSame(ASK_SERVER, received(rules("mode").unlisted(CommandRule.of("mode <mode>"))).getCustomSuggestions());
		assertNull(received(rules("mode")).getCustomSuggestions());
	}

	private static ArgumentCommandNode<SharedSuggestionProvider, ?> received(CommandRules.CommandRulesBuilder rules) {
		RootCommandNode<SharedSuggestionProvider> server = new RootCommandNode<>();
		server.addChild(LiteralArgumentBuilder.<SharedSuggestionProvider>literal("mode")
				.then(RequiredArgumentBuilder.argument("mode", StringArgumentType.word()))
				.build());

		FriendlyByteBuf network = new FriendlyByteBuf(Unpooled.buffer());
		ClientboundCommandsPacket.STREAM_CODEC.encode(network,
				new ClientboundCommandsPacket(CommandTree.listed(server, DefaultCommandReach.into(List.of(rules.build())))));
		RootCommandNode<SharedSuggestionProvider> client = ClientboundCommandsPacket.STREAM_CODEC.decode(network)
				.getRoot(CommandBuildContext.simple(RegistryAccess.EMPTY, FeatureFlagSet.of()));

		return (ArgumentCommandNode<SharedSuggestionProvider, ?>) client.getChild("mode").getChild("mode");
	}

	private static CommandRules.CommandRulesBuilder rules(String command) {
		return CommandRules.builder().command(CommandRule.of(command));
	}
}
