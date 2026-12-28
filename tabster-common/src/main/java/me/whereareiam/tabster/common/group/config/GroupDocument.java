package me.whereareiam.tabster.common.group.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A group's file, {@code groups/<id>.yml}.
 */
@Getter
@NoArgsConstructor
public class GroupDocument {
	private boolean everyone = false;
	private @NotNull List<String> includes = List.of();
	private @NotNull List<String> commands = List.of();
	private @NotNull List<String> except = List.of();

	/**
	 * Returns the group a new installation starts with: everyone's, with every command, so nothing is hidden until an
	 * administrator says what is.
	 *
	 * @return the document
	 */
	public static @NotNull GroupDocument everything() {
		GroupDocument document = new GroupDocument();
		document.everyone = true;
		document.commands = List.of("*");

		return document;
	}

	/**
	 * Returns the group the file describes.
	 *
	 * @param id the file's name without its extension
	 * @return the group
	 */
	public @NotNull CommandGroup toGroup(@NotNull String id) {
		return CommandGroup.builder()
				.id(id)
				.everyone(everyone)
				.includes(includes)
				.commands(commands)
				.except(except)
				.build();
	}
}
