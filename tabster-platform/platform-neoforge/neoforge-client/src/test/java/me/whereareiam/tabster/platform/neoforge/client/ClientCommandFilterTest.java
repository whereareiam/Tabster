package me.whereareiam.tabster.platform.neoforge.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.common.reach.CommandRule;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import net.minecraft.commands.CommandSourceStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClientCommandFilterTest {
	private final ClientCommandFilter filter = new ClientCommandFilter();

	@AfterEach
	void clear() {
		filter.clear();
	}

	@Test
	void leavesClientCommandsUnfilteredWhenNoReachIsSet() {
		RootCommandNode<CommandSourceStack> filtered = filter.filter(clientTree());

		assertNotNull(filtered.getChild("flywheel"));
		assertNotNull(filtered.getChild("fzzy_config_restart"));
		assertNotNull(filtered.getChild("allowed"));
	}

	@Test
	void hidesUnlistedClientCommandsWhenReachIsSet() {
		CommandRules rules = CommandRules.builder()
				.command(CommandRule.of("allowed"))
				.build();
		filter.update(DefaultCommandReach.into(List.of(rules)));

		RootCommandNode<CommandSourceStack> filtered = filter.filter(clientTree());

		assertNotNull(filtered.getChild("allowed"));
		assertNull(filtered.getChild("flywheel"));
		assertNull(filtered.getChild("fzzy_config_restart"));
	}

	private static RootCommandNode<CommandSourceStack> clientTree() {
		RootCommandNode<CommandSourceStack> root = new RootCommandNode<>();
		root.addChild(LiteralArgumentBuilder.<CommandSourceStack>literal("allowed").executes(context -> 1).build());
		root.addChild(LiteralArgumentBuilder.<CommandSourceStack>literal("flywheel").executes(context -> 1).build());
		root.addChild(LiteralArgumentBuilder.<CommandSourceStack>literal("fzzy_config_restart").executes(context -> 1).build());

		return root;
	}
}
