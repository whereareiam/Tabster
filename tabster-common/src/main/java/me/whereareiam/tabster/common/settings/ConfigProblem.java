package me.whereareiam.tabster.common.settings;

import com.fasterxml.jackson.databind.JsonMappingException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.configura.exception.ConfigException;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Says in an administrator's words why a file cannot be read.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConfigProblem {
	/**
	 * Describes what is wrong, with the place in the file where that is known.
	 *
	 * @param failure what reading it failed with
	 * @return the description, such as {@code groups[0].commands[1]: a command has no word}
	 */
	public static @NotNull String describe(@NotNull ConfigException failure) {
		if (!(failure.getCause() instanceof JsonMappingException binding)) return failure.getMessage();

		Throwable reason = binding;
		while (reason instanceof JsonMappingException && reason.getCause() != null) reason = reason.getCause();
		String said = reason instanceof JsonMappingException mapping ? mapping.getOriginalMessage() : reason.getMessage();

		return binding.getPath().isEmpty() ? said : place(binding.getPath()) + ": " + said;
	}

	private static String place(List<JsonMappingException.Reference> path) {
		StringBuilder place = new StringBuilder();
		for (JsonMappingException.Reference step : path) {
			if (step.getFieldName() == null) place.append('[').append(step.getIndex()).append(']');
			else place.append(place.isEmpty() ? "" : ".").append(step.getFieldName());
		}

		return place.toString();
	}
}
