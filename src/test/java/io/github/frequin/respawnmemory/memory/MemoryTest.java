package io.github.frequin.respawnmemory.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class MemoryTest {

	private static final Rules RULES = new Rules(3, 256);

	private static Point bed(int x, int y, int z) {
		return new Point(new Place("minecraft:overworld", x, y, z), Kind.BED, 0F, 0F, false);
	}

	@Test
	void aFirstPointGoesIntoAnEmptyMemory() {
		Definition definition = Memory.EMPTY.define(bed(0, 64, 0), RULES);

		assertEquals(List.of(bed(0, 64, 0)), definition.memory().points());
		assertTrue(definition.forgotten().isEmpty());
	}

	@Test
	void redefiningARememberedPlaceMovesItToTheHeadWithoutDuplicate() {
		Memory memory = new Memory(List.of(bed(2000, 64, 0), bed(1000, 64, 0), bed(0, 64, 0)));

		Definition definition = memory.define(bed(0, 64, 0), RULES);

		assertEquals(List.of(bed(0, 64, 0), bed(2000, 64, 0), bed(1000, 64, 0)), definition.memory().points());
		assertTrue(definition.forgotten().isEmpty());
	}

	@Test
	void aPointBeyondTheSizeForgetsTheOldest() {
		Memory memory = new Memory(List.of(bed(2000, 64, 0), bed(1000, 64, 0), bed(0, 64, 0)));

		Definition definition = memory.define(bed(3000, 64, 0), RULES);

		assertEquals(List.of(bed(3000, 64, 0), bed(2000, 64, 0), bed(1000, 64, 0)), definition.memory().points());
		assertEquals(List.of(bed(0, 64, 0)), definition.forgotten());
	}

	@Test
	void aMemoryAboveASmallerSizeForgetsEveryExtraPointOldestFirst() {
		Memory memory = new Memory(List.of(bed(2000, 64, 0), bed(1000, 64, 0), bed(0, 64, 0)));

		Definition definition = memory.define(bed(3000, 64, 0), new Rules(1, 256));

		assertEquals(List.of(bed(3000, 64, 0)), definition.memory().points());
		assertEquals(List.of(bed(0, 64, 0), bed(1000, 64, 0), bed(2000, 64, 0)), definition.forgotten());
	}

	private static Point anchor(int x, int y, int z) {
		return new Point(new Place("minecraft:the_nether", x, y, z), Kind.ANCHOR, 0F, 0F, false);
	}

	@Test
	void aPointWithinTheRadiusReplacesARememberedPointWhateverItsPlace() {
		Memory memory = new Memory(List.of(bed(2000, 64, 0), bed(1000, 64, 0), bed(0, 64, 0)));

		Definition definition = memory.define(bed(1100, 70, 0), RULES);

		assertEquals(List.of(bed(1100, 70, 0), bed(2000, 64, 0), bed(0, 64, 0)), definition.memory().points());
		assertEquals(List.of(bed(1000, 64, 0)), definition.replaced());
		assertTrue(definition.forgotten().isEmpty());
	}

	@Test
	void pointsInOtherDimensionsAreNotReplacedEvenAtTheSameCoordinates() {
		Memory memory = new Memory(List.of(anchor(100, 64, 0)));

		Definition definition = memory.define(bed(100, 64, 0), RULES);

		assertEquals(List.of(bed(100, 64, 0), anchor(100, 64, 0)), definition.memory().points());
		assertTrue(definition.replaced().isEmpty());
	}

	@Test
	void aPointCanReplaceSeveralPointsOfAnyKindAtOnce() {
		Point command = new Point(new Place("minecraft:overworld", 0, 64, -200), Kind.COMMAND, 0F, 0F, true);
		Memory memory = new Memory(List.of(bed(0, 64, 200), bed(5000, 64, 0), command));

		Definition definition = memory.define(bed(0, 64, 0), RULES);

		assertEquals(List.of(bed(0, 64, 0), bed(5000, 64, 0)), definition.memory().points());
		assertEquals(List.of(bed(0, 64, 200), command), definition.replaced());
		assertTrue(definition.forgotten().isEmpty());
	}

	@Test
	void theRadiusIsAStrictHorizontalDistance() {
		// 150, 200 is exactly 250 blocks away (3-4-5 triangle): kept. 140, 200 is about 244: replaced, height ignored.
		Memory memory = new Memory(List.of(bed(150, 64, 200), bed(140, 300, 200)));

		Definition definition = memory.define(bed(0, 64, 0), new Rules(3, 250));

		assertEquals(List.of(bed(0, 64, 0), bed(150, 64, 200)), definition.memory().points());
		assertEquals(List.of(bed(140, 300, 200)), definition.replaced());
	}

	@Test
	void aZeroRadiusReplacesNothingButStillReusesTheSamePlace() {
		Memory memory = new Memory(List.of(bed(1, 64, 0), bed(0, 64, 0)));

		Definition definition = memory.define(bed(0, 64, 0), new Rules(3, 0));

		assertEquals(List.of(bed(0, 64, 0), bed(1, 64, 0)), definition.memory().points());
		assertTrue(definition.replaced().isEmpty());
	}

	@Test
	void reusingAPlaceIsNotAReplacementEvenWithNeighboursReplaced() {
		Memory memory = new Memory(List.of(bed(10, 64, 0), bed(0, 64, 0)));

		Definition definition = memory.define(bed(0, 64, 0), RULES);

		assertEquals(List.of(bed(0, 64, 0)), definition.memory().points());
		assertEquals(List.of(bed(10, 64, 0)), definition.replaced());
	}
}
