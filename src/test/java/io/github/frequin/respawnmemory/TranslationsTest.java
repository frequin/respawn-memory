package io.github.frequin.respawnmemory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.junit.jupiter.api.Test;

/** Both languages ship every text, and the French texts are those of the spec (section 5). */
class TranslationsTest {

	private static Map<String, String> lang(String code) throws Exception {
		String path = "/assets/respawn_memory/lang/" + code + ".json";
		try (Reader reader = new InputStreamReader(TranslationsTest.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
			return new Gson().fromJson(reader, new TypeToken<Map<String, String>>() { }.getType());
		}
	}

	@Test
	void englishAndFrenchHaveTheSameKeys() throws Exception {
		assertEquals(lang("en_us").keySet(), lang("fr_fr").keySet());
	}

	@Test
	void frenchTextsAreThoseOfTheSpec() throws Exception {
		Map<String, String> fr = lang("fr_fr");

		assertEquals("Point de réapparition mémorisé (2/3)", String.format(fr.get("respawn_memory.point.memorized"), 2, 3));
		assertEquals("Point oublié : lit à 10 64 -20 (Overworld)", String.format(fr.get("respawn_memory.point.forgotten"),
			fr.get("respawn_memory.kind.bed"), 10, 64, -20, fr.get("respawn_memory.dimension.minecraft.overworld")));
		assertEquals("Point de réapparition déplacé (remplace le lit à 10, -20)", String.format(fr.get("respawn_memory.point.replaced.bed"), 10, -20));
		assertEquals("Point de réapparition déplacé (remplace l'ancre à 10, -20)", String.format(fr.get("respawn_memory.point.replaced.anchor"), 10, -20));
		assertEquals("Point de réapparition déplacé (remplace le point fixé par commande à 10, -20)",
			String.format(fr.get("respawn_memory.point.replaced.command"), 10, -20));
		assertEquals("ancre", fr.get("respawn_memory.kind.anchor"));
		assertEquals("point fixé par commande", fr.get("respawn_memory.kind.command"));
		assertEquals("Nether", fr.get("respawn_memory.dimension.minecraft.the_nether"));
		assertEquals("End", fr.get("respawn_memory.dimension.minecraft.the_end"));
	}

	/** The world creation screen and {@code /gamerule} show the name and the description of each gamerule. */
	@Test
	void gamerulesHaveANameAndADescriptionInBothLanguages() throws Exception {
		for (String code : new String[] {"en_us", "fr_fr"}) {
			Map<String, String> lang = lang(code);
			for (String rule : new String[] {"memory_size", "replace_radius"}) {
				String key = "gamerule.respawn_memory." + rule;
				assertFalse(lang.getOrDefault(key, "").isBlank(), code + " " + key);
				assertFalse(lang.getOrDefault(key + ".description", "").isBlank(), code + " " + key + ".description");
			}
		}
		assertEquals("Taille de la Mémoire de réapparition", lang("fr_fr").get("gamerule.respawn_memory.memory_size"));
		assertEquals("Rayon de remplacement", lang("fr_fr").get("gamerule.respawn_memory.replace_radius"));
		assertEquals("Respawn memory size", lang("en_us").get("gamerule.respawn_memory.memory_size"));
		assertEquals("Replacement radius", lang("en_us").get("gamerule.respawn_memory.replace_radius"));
	}

	@Test
	void frenchSkippedPointTextsAreThoseOfTheSpec() throws Exception {
		Map<String, String> fr = lang("fr_fr");

		assertEquals("Lit à 10 64 -20 obstrué : réapparition au point suivant", String.format(fr.get("respawn_memory.skipped.bed.obstructed"), 10, 64, -20));
		assertEquals("Lit à 10 64 -20 détruit : réapparition au point suivant", String.format(fr.get("respawn_memory.skipped.bed.gone"), 10, 64, -20));
		assertEquals("Ancre à 10 64 -20 vide : réapparition au point suivant", String.format(fr.get("respawn_memory.skipped.anchor.empty"), 10, 64, -20));
		assertEquals("Ancre à 10 64 -20 obstruée : réapparition au point suivant", String.format(fr.get("respawn_memory.skipped.anchor.obstructed"), 10, 64, -20));
		assertEquals("Ancre à 10 64 -20 détruite : réapparition au point suivant", String.format(fr.get("respawn_memory.skipped.anchor.gone"), 10, 64, -20));
		assertEquals("Point fixé par commande à 10 64 -20 obstrué : réapparition au point suivant", String.format(fr.get("respawn_memory.skipped.command.obstructed"), 10, 64, -20));
		assertEquals("Point fixé par commande à 10 64 -20 introuvable : réapparition au point suivant", String.format(fr.get("respawn_memory.skipped.command.gone"), 10, 64, -20));
	}

	@Test
	void englishSkippedPointTextsAreTheDirectTranslation() throws Exception {
		Map<String, String> en = lang("en_us");

		assertEquals("Bed at 10 64 -20 obstructed: respawning at the next point", String.format(en.get("respawn_memory.skipped.bed.obstructed"), 10, 64, -20));
		assertEquals("Bed at 10 64 -20 destroyed: respawning at the next point", String.format(en.get("respawn_memory.skipped.bed.gone"), 10, 64, -20));
		assertEquals("Anchor at 10 64 -20 empty: respawning at the next point", String.format(en.get("respawn_memory.skipped.anchor.empty"), 10, 64, -20));
	}

	@Test
	void englishTextsAreTheDirectTranslation() throws Exception {
		Map<String, String> en = lang("en_us");

		assertEquals("Respawn point memorized (2/3)", String.format(en.get("respawn_memory.point.memorized"), 2, 3));
		assertEquals("Forgotten point: bed at 10 64 -20 (Overworld)", String.format(en.get("respawn_memory.point.forgotten"),
			en.get("respawn_memory.kind.bed"), 10, 64, -20, en.get("respawn_memory.dimension.minecraft.overworld")));
		assertEquals("Respawn point moved (replaces the bed at 10, -20)", String.format(en.get("respawn_memory.point.replaced.bed"), 10, -20));
		assertEquals("Respawn point moved (replaces the anchor at 10, -20)", String.format(en.get("respawn_memory.point.replaced.anchor"), 10, -20));
		assertEquals("Respawn point moved (replaces the point set by command at 10, -20)",
			String.format(en.get("respawn_memory.point.replaced.command"), 10, -20));
		assertNotNull(en.get("respawn_memory.kind.anchor"));
		assertNotNull(en.get("respawn_memory.kind.command"));
	}
}
