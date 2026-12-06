package io.github.frequin.respawnmemory.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class ChoiceTest {

	private static final Point A = bed(0);
	private static final Point B = bed(1000);
	private static final Point C = bed(2000);
	private static final Memory ABC = new Memory(List.of(C, B, A));

	private static Point bed(int x) {
		return new Point(new Place("minecraft:overworld", x, 64, 0), Kind.BED, 0F, 0F, false);
	}

	/** Every Point valid unless listed. */
	private static Choice choose(Memory memory, Map<Point, Validity> invalid) {
		return Choice.of(memory, point -> invalid.getOrDefault(point, Validity.VALID));
	}

	@Test
	void theMostRecentValidPointIsChosen() {
		Choice choice = choose(ABC, Map.of());

		assertEquals(Optional.of(C), choice.chosen());
		assertEquals(ABC, choice.memory());
		assertTrue(choice.skipped().isEmpty());
	}

	@Test
	void aPointWhoseBlockIsGoneIsSkippedAndRemoved() {
		Choice choice = choose(ABC, Map.of(C, Validity.GONE));

		assertEquals(Optional.of(B), choice.chosen());
		assertEquals(new Memory(List.of(B, A)), choice.memory());
		assertEquals(List.of(new Choice.Skip(C, Validity.GONE)), choice.skipped());
	}

	@Test
	void anObstructedOrEmptyPointIsSkippedButKept() {
		Choice choice = choose(ABC, Map.of(C, Validity.OBSTRUCTED, B, Validity.EMPTY));

		assertEquals(Optional.of(A), choice.chosen());
		assertEquals(ABC, choice.memory());
		assertEquals(List.of(new Choice.Skip(C, Validity.OBSTRUCTED), new Choice.Skip(B, Validity.EMPTY)), choice.skipped());
	}

	@Test
	void choosingAnOlderPointDoesNotReorderTheMemory() {
		Choice choice = choose(ABC, Map.of(C, Validity.OBSTRUCTED));

		assertEquals(Optional.of(B), choice.chosen());
		assertEquals(List.of(C, B, A), choice.memory().points());
	}

	@Test
	void pointsOlderThanTheChosenOneAreNotTested() {
		List<Point> tested = new java.util.ArrayList<>();

		Choice.of(ABC, point -> {
			tested.add(point);
			return point == C ? Validity.OBSTRUCTED : Validity.VALID;
		});

		assertEquals(List.of(C, B), tested);
	}

	@Test
	void withNoValidPointNothingIsChosenAndOnlyGonePointsAreRemoved() {
		Choice choice = choose(ABC, Map.of(C, Validity.GONE, B, Validity.OBSTRUCTED, A, Validity.GONE));

		assertEquals(Optional.empty(), choice.chosen());
		assertEquals(new Memory(List.of(B)), choice.memory());
		assertEquals(3, choice.skipped().size());
	}

	@Test
	void anEmptyMemoryChoosesNothing() {
		Choice choice = choose(Memory.EMPTY, Map.of());

		assertEquals(Optional.empty(), choice.chosen());
		assertEquals(Memory.EMPTY, choice.memory());
		assertTrue(choice.skipped().isEmpty());
	}
}
