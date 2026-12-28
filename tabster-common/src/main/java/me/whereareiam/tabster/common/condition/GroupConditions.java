package me.whereareiam.tabster.common.condition;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.SettingsReader;
import me.whereareiam.conditia.adapter.configura.ConditiaFeature;
import me.whereareiam.conditia.adapter.configura.ConfiguraSettings;
import me.whereareiam.conditia.common.ConditionsOptions;
import me.whereareiam.conditia.common.DefaultConditions;
import me.whereareiam.conditia.exception.ConditionException;
import me.whereareiam.conditia.model.Node;
import me.whereareiam.conditia.model.Part;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.tabster.common.condition.place.ProxyCondition;
import me.whereareiam.tabster.common.condition.place.ServerCondition;
import me.whereareiam.tabster.common.condition.place.WorldCondition;
import me.whereareiam.tabster.common.settings.Installation;
import me.whereareiam.tabster.common.settings.ServerName;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * The conditions of one reading of the group files. A reload makes others, so files that cannot be used leave those in use
 * as they are.
 */
public final class GroupConditions {
	private static final Part<GroupHolder> PLAYER = Part.of("player", GroupHolder.class);
	private static final String NAMED = "condition";
	// Conditia's own type that gives another answer each time, which no list of commands can follow.
	private static final String CHANCE = "chance";

	private final Set<String> permissions = new TreeSet<>();
	private final ServerName name;
	private final Installation installation;
	private final Conditions conditions;

	GroupConditions(@NotNull ObjectMapper mapper, @NotNull ServerName name, @NotNull Installation installation) {
		this.name = name;
		this.installation = installation;
		this.conditions = new DefaultConditions(ConditionsOptions.builder()
				.reader(new NotingReader(new ConfiguraSettings(mapper)))
				.namedLists(Optional.of(NAMED))
				.build());

		conditions.register(new PermissionCondition());
		conditions.register(new WorldCondition());
		conditions.register(new ServerCondition());
		conditions.register(new ProxyCondition(installation == Installation.PROXY ? name.name() : Optional.empty()));
	}

	/**
	 * Gives a list of conditions a name, by which the others can ask for it.
	 *
	 * @param name     the name
	 * @param path     where it is written
	 * @param requires the list
	 * @throws GroupException when it is no list
	 */
	public void name(@NotNull String name, @NotNull String path, @Nullable JsonNode requires) {
		conditions.name(name, requirements(path, requires));
	}

	/**
	 * Reads the conditions of a group, once every list has its name.
	 *
	 * @param path     where they are written
	 * @param requires the conditions
	 * @return where they are asked
	 * @throws GroupException when they are missing or cannot be used
	 */
	public @NotNull GroupCondition of(@NotNull String path, @Nullable JsonNode requires) {
		try {
			Place place = conditions.place(path, requirements(path, requires), PLAYER);
			place.conditions().forEach(this::check);

			return new GroupCondition(place, PLAYER);
		} catch (ConditionException exception) {
			throw new GroupException(exception.getMessage(), exception);
		}
	}

	/**
	 * Lists the permissions the conditions read so far ask about.
	 *
	 * @return the permissions, sorted
	 */
	public @NotNull List<String> permissions() {
		return List.copyOf(permissions);
	}

	private void check(String path, String condition) {
		if (condition.equals(CHANCE)) throw new GroupException(path + ": a group cannot be left to chance");
		if (condition.equals(ownName()) && name.name().isEmpty())
			throw new GroupException(path + ": this " + ownName() + " has no name yet; set server in settings.yml, or "
					+ ServerName.VARIABLE);
	}

	// The condition that asks for the name in the settings. A proxy knows its servers' names itself.
	private String ownName() {
		return installation == Installation.PROXY ? ProxyCondition.NAME : ServerCondition.NAME;
	}

	// A list left blank would be everyone, though most likely its lines are only commented out.
	private static Requirements requirements(String path, JsonNode written) {
		if (written == null || written.isNull())
			throw new GroupException(path + ": there are no conditions; write [] when everyone is meant");

		try {
			return ConditiaFeature.requirements(written);
		} catch (IllegalArgumentException exception) {
			throw new GroupException(path + ": " + exception.getMessage(), exception);
		}
	}

	/**
	 * Reads the settings of every condition and keeps the permissions they name.
	 */
	@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
	private final class NotingReader implements SettingsReader {
		private final SettingsReader reader;

		@Override
		public <S> @NotNull S read(@NotNull Class<S> settings, @NotNull Node value, @NotNull Optional<String> main) {
			S read = reader.read(settings, value, main);
			if (read instanceof PermissionCondition.Settings named) permissions.addAll(named.permissions());

			return read;
		}
	}
}
