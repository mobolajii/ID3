package io.github.mobolajii.id3.tree;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;

@SuppressWarnings("rawtypes")
public class RandomForestTest {

	private ArrayList<CSVAttribute[]> dataset;

	// weather decides the label, wind has no influence
	@Before
	public void setUp() {
		Builder wetter = new Builder("Wetter");
		Builder wind = new Builder("Wind");
		Builder spielen = new Builder("Spielen");
		String[][] rows = {
				{ "sonnig", "ja", "1" },
				{ "regnerisch", "ja", "0" },
				{ "sonnig", "nein", "1" },
				{ "regnerisch", "nein", "0" },
				{ "sonnig", "ja", "1" },
				{ "regnerisch", "ja", "0" },
				{ "sonnig", "nein", "1" },
				{ "sonnig", "nein", "1" }
		};
		dataset = new ArrayList<>();
		for (String[] row : rows) {
			dataset.add(new CSVAttribute[] { wetter.catAtt(row[0]), wind.catAtt(row[1]), spielen.catAtt(row[2]) });
		}
	}

	@Test
	public void forestVotesLikeTheTree() {
		RandomForest forest = new RandomForest();
		forest.train(dataset, 2, 10);
		assertEquals(10, forest.getNumberOfTrees());
		assertEquals("1", forest.classify(dataset.get(0))); // sonnig
		assertEquals("0", forest.classify(dataset.get(1))); // regnerisch
	}

	@Test
	public void unknownValueTakesTheCurrentClassification() {
		RandomForest forest = new RandomForest();
		forest.train(dataset, 2, 5);
		Builder wetter = new Builder("Wetter");
		Builder wind = new Builder("Wind");
		Builder spielen = new Builder("Spielen");
		// schneien was never in the training data
		CSVAttribute[] example = { wetter.catAtt("schneien"), wind.catAtt("ja"), spielen.catAtt("0") };
		assertNotNull(forest.classify(example));
	}
}
