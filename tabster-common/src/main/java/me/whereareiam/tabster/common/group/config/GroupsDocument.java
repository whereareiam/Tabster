package me.whereareiam.tabster.common.group.config;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * A file of {@code groups/}. All of them are read together, so any may hold any of the three, and what one names the
 * others can use.
 */
@Getter
@NoArgsConstructor
public class GroupsDocument {
	/** Lists of commands several groups share, by name. */
	private @NotNull Map<String, CommandLists> sets = Map.of();
	/** Lists of conditions several groups share, by name; as they are written, so an empty one can be told. */
	private @NotNull Map<String, JsonNode> conditions = Map.of();
	private @NotNull List<GroupEntry> groups = List.of();
}
