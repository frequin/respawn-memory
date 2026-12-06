package io.github.frequin.respawnmemory.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Out-of-bounds values are brought back to the nearest bound (spec section 4). */
class RulesTest {

	@Test
	void valuesWithinBoundsAreKept() {
		assertEquals(new Rules(5, 100), Rules.clamped(5, 100));
		assertEquals(new Rules(1, 0), Rules.clamped(1, 0));
		assertEquals(new Rules(9, 4096), Rules.clamped(9, 4096));
	}

	@Test
	void valuesBelowTheBoundsAreRaisedToTheLowerBound() {
		assertEquals(new Rules(1, 0), Rules.clamped(0, -5));
		assertEquals(new Rules(1, 0), Rules.clamped(Integer.MIN_VALUE, Integer.MIN_VALUE));
	}

	@Test
	void valuesAboveTheBoundsAreLoweredToTheUpperBound() {
		assertEquals(new Rules(9, 4096), Rules.clamped(10, 4097));
		assertEquals(new Rules(9, 4096), Rules.clamped(Integer.MAX_VALUE, Integer.MAX_VALUE));
	}
}
