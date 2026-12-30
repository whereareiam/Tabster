package me.whereareiam.tabster.platform.neoforge.network;

import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.reach.CommandRule;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import me.whereareiam.tabster.common.reach.WordPattern;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Carries a player's active Tabster command rules from the server to the client so client-side mod commands are filtered
 * by the same groups as server commands.
 */
public final class ClientCommandsPayload implements CustomPacketPayload {
	/** Channel identifier for Tabster's client command rules payload. */
	public static final Type<ClientCommandsPayload> TYPE =
			new Type<>(ResourceLocation.fromNamespaceAndPath("tabster", "client_commands"));

	/** Wire codec for {@link ClientCommandsPayload}. */
	public static final StreamCodec<FriendlyByteBuf, ClientCommandsPayload> STREAM_CODEC =
			StreamCodec.of(ClientCommandsPayload::encode, ClientCommandsPayload::decode);

	private final List<CommandRules> groups;

	/**
	 * Creates a payload carrying the given active group rules.
	 *
	 * @param groups the player's active groups
	 */
	public ClientCommandsPayload(@NotNull List<CommandRules> groups) {
		this.groups = List.copyOf(groups);
	}

	/**
	 * Returns the active group rules carried by this payload.
	 *
	 * @return the active groups
	 */
	public @NotNull List<CommandRules> groups() {
		return groups;
	}

	/**
	 * Reconstructs the combined {@link CommandReach} from the carried rules.
	 *
	 * @return the player's command reach
	 */
	public @NotNull CommandReach reach() {
		return DefaultCommandReach.into(groups);
	}

	@Override
	public @NotNull Type<ClientCommandsPayload> type() {
		return TYPE;
	}

	private static void encode(FriendlyByteBuf buffer, ClientCommandsPayload payload) {
		buffer.writeVarInt(payload.groups.size());
		for (CommandRules rules : payload.groups) {
			writeRules(buffer, rules.commands());
			writeRules(buffer, rules.except());
			writeRules(buffer, rules.unlisted());
			writeRules(buffer, rules.blocked());
		}
	}

	private static ClientCommandsPayload decode(FriendlyByteBuf buffer) {
		int count = buffer.readVarInt();
		List<CommandRules> groups = new ArrayList<>(count);
		for (int index = 0; index < count; index++) {
			groups.add(CommandRules.builder()
					.commands(readRules(buffer))
					.except(readRules(buffer))
					.unlisted(readRules(buffer))
					.blocked(readRules(buffer))
					.build());
		}

		return new ClientCommandsPayload(groups);
	}

	private static void writeRules(FriendlyByteBuf buffer, Set<CommandRule> rules) {
		buffer.writeVarInt(rules.size());
		for (CommandRule rule : rules) {
			List<WordPattern> words = rule.words();
			buffer.writeVarInt(words.size());
			for (WordPattern word : words) {
				buffer.writeUtf(word.written());
				buffer.writeBoolean(word.expression());
			}
		}
	}

	private static List<CommandRule> readRules(FriendlyByteBuf buffer) {
		int ruleCount = buffer.readVarInt();
		List<CommandRule> rules = new ArrayList<>(ruleCount);
		for (int ruleIndex = 0; ruleIndex < ruleCount; ruleIndex++) {
			int wordCount = buffer.readVarInt();
			List<WordPattern> words = new ArrayList<>(wordCount);
			for (int wordIndex = 0; wordIndex < wordCount; wordIndex++) {
				String written = buffer.readUtf();
				boolean expression = buffer.readBoolean();
				words.add(expression ? WordPattern.expression(written) : WordPattern.of(written));
			}
			rules.add(CommandRule.ofWords(words));
		}

		return rules;
	}
}
