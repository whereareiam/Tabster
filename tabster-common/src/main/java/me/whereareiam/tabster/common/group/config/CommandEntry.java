package me.whereareiam.tabster.common.group.config;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import me.whereareiam.configura.annotation.PreserveUnknownFields;
import me.whereareiam.tabster.common.reach.CommandRule;
import org.jetbrains.annotations.NotNull;

/**
 * An entry of a list of commands: {@code crew invite}, or {@code regex: "crew (invite|kick)"}.
 */
@PreserveUnknownFields
public final class CommandEntry {
	private static final String REGEX = "regex";

	/** The command it stands for. */
	@Getter
	private final @NotNull CommandRule rule;

	/**
	 * Reads an entry as an administrator wrote it.
	 *
	 * @param written a text, or a {@code regex} with one
	 * @throws IllegalArgumentException when it is neither, or no command
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public CommandEntry(@NotNull JsonNode written) {
		this.rule = read(written);
	}

	private static CommandRule read(JsonNode written) {
		if (written.isValueNode()) return CommandRule.of(written.asText());
		if (written.size() == 1 && written.path(REGEX).isTextual()) return CommandRule.expression(written.path(REGEX).textValue());

		throw new IllegalArgumentException("a command is a text or a regex: " + written);
	}
}
