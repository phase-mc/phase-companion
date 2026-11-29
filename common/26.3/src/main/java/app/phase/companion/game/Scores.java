package app.phase.companion.game;

import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

/** Score of a name-only holder. Since 1.20.3 holders are {@code ScoreHolder} and a score is set through {@code ScoreAccess}. */
final class Scores {
	private Scores() {}

	static void set(Scoreboard scoreboard, String holder, Objective objective, int value) {
		scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(holder), objective).set(value);
	}
}
