package me.whereareiam.tabster.common.group;

import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * What the files give a name, one kind of it: each name stands for one thing across all of them.
 *
 * @param <T> what is named
 */
@RequiredArgsConstructor
final class Declarations<T> {
	private static final Pattern NAME = Pattern.compile("[a-z0-9-]+");

	// What is named, as an error calls it: set, condition or group.
	private final @NotNull String noun;
	private final Map<String, T> values = new TreeMap<>();
	private final Map<String, String> files = new HashMap<>();

	/**
	 * Takes a name.
	 *
	 * @param file  the file it is in
	 * @param name  the name
	 * @param value what it names
	 * @throws GroupException when the name cannot be one or is taken
	 */
	void add(@NotNull String file, @Nullable String name, @NotNull T value) {
		if (name == null) throw new GroupException(file + ": a " + noun + " has no id");
		if (!NAME.matcher(name).matches())
			throw new GroupException(file + ": the name of the " + noun + " " + name + " may have only small letters, digits and -");

		String first = files.putIfAbsent(name, file);
		if (first != null) throw new GroupException(file + ": there is a " + noun + " " + name + " already, in " + first);

		values.put(name, value);
	}

	@NotNull Optional<T> find(@NotNull String name) {
		return Optional.ofNullable(values.get(name));
	}

	/**
	 * Names something for an error, with the file it is in.
	 */
	@NotNull String place(@NotNull String name) {
		return files.get(name) + ": the " + noun + " " + name;
	}

	/**
	 * Returns everything by its name, sorted.
	 */
	@NotNull Map<String, T> all() {
		return values;
	}
}
