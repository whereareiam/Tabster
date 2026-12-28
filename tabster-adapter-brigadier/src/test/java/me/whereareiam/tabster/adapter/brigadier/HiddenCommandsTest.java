package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.RootCommandNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class HiddenCommandsTest {
	@Test
	void whatTheServerAllowsAndNoGroupListsIsHidden() {
		assertEquals(List.of("crew admin", "execute", "mode", "msg", "tell"), hidden(false, "crew invite"));
		assertEquals(List.of("crew admin", "execute", "mode", "msg", "stop", "tell"), hidden(true, "crew invite"));
	}

	@Test
	void nothingIsHiddenFromWhoMayUseEverything() {
		assertEquals(List.of(), hidden(true, "*"));
	}

	@Test
	void theSecondNameOfACommandIsNotNamed() {
		RootCommandNode<Boolean> root = Trees.server().getRoot();
		root.addChild(LiteralArgumentBuilder.<Boolean>literal("minecraft:msg").build());

		assertFalse(HiddenCommands.of(root, node -> true, Trees.listing("crew")).contains("minecraft:msg"));
	}

	private static List<String> hidden(boolean operator, String... listed) {
		return HiddenCommands.of(Trees.server().getRoot(), node -> node.canUse(operator), Trees.listing(listed));
	}
}
