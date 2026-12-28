package me.whereareiam.tabster.common.condition;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.model.Part;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;

/**
 * The conditions of one group.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class GroupCondition {
	private final @NotNull Place place;
	private final @NotNull Part<GroupHolder> player;

	/**
	 * Tells whether the group counts for someone now.
	 *
	 * @param holder whoever it is
	 * @return whether they meet every condition
	 * @throws GroupException when a condition has no answer
	 */
	public boolean holds(@NotNull GroupHolder holder) {
		Verdict verdict = place.check(Situation.of(player, holder));
		if (verdict instanceof Verdict.Broken broken) throw new GroupException(broken.condition() + " has no answer", broken.error());

		return verdict.passed();
	}
}
