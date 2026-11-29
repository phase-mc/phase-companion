package app.phase.companion.game;

import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;

/**
 * Score of a name-only holder. Before 1.20.3 a holder is a plain name and the score is a {@code Score}
 * set with {@code setScore}. The same scoreboard rewrite brought the {@code Tab} number format; the mod
 * does not use it on any version (the room label is part of the team prefix), so 1.20.1 loses nothing.
 */
final class Scores {
	private Scores() {}

	static void set(Scoreboard scoreboard, String holder, Objective objective, int value) {
		scoreboard.getOrCreatePlayerScore(holder, objective).setScore(value);
	}
}
