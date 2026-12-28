package me.whereareiam.tabster.common.group.config;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A group: what it lists and whom it counts for.
 */
@Getter
@NoArgsConstructor
public class GroupEntry extends CommandLists {
	private @Nullable String id = null;
	/** Groups that count only while this one does. */
	private @NotNull List<GroupEntry> groups = List.of();
	/** Its conditions as they are written, so that none at all can be told from an empty list, which is everyone. */
	private @Nullable JsonNode requires = null;
}
