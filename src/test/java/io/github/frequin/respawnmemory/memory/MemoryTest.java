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
}
