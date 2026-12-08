package io.github.mobolajii.id3.postprocess;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.tree.DecisionTreeNode;
import io.github.mobolajii.id3.util.ID3Utils;

@SuppressWarnings("rawtypes")
public class ReducedErrorPrunerTest {

	private ArrayList<CSVAttribute[]> dataset;

	// weather decides the label, one row says the opposite so the tree can overfit
	@Before
	public void setUp() {
		Builder wetter = new Builder("Wetter");
		Builder spielen = new Builder("Spielen");
		String[][] rows = {
				{ "sonnig", "1" }, { "regnerisch", "0" }, { "sonnig", "1" }, { "regnerisch", "0" },
				{ "sonnig", "1" }, { "regnerisch", "0" }, { "sonnig", "1" }, { "regnerisch", "0" },
				{ "sonnig", "1" }, { "regnerisch", "0" }, { "sonnig", "1" }, { "regnerisch", "1" }
		};
		dataset = new ArrayList<>();
		for (String[] row : rows) {
			dataset.add(new CSVAttribute[] { wetter.catAtt(row[0]), spielen.catAtt(row[1]) });
		}
	}

	@Test
	public void pruneOnAccuracyKeepsAtLeastTheRoot() {
		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 1);
		new ReducedErrorPruner().prune(tree, dataset, 1);
		assertTrue(ID3Utils.getTSize(tree) >= 1);
		assertNotNull(tree.getClassification());
	}

	@Test
	public void pruneOnF1KeepsAtLeastTheRoot() {
		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 1);
		new ReducedErrorPruner().prune(tree, dataset, 1, "f1", "1");
		assertTrue(ID3Utils.getTSize(tree) >= 1);
		assertNotNull(tree.getClassification());
	}

	@Test
	public void pruneOnRecallKeepsAtLeastTheRoot() {
		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 1);
		new ReducedErrorPruner().prune(tree, dataset, 1, "recall", "1");
		assertTrue(ID3Utils.getTSize(tree) >= 1);
		assertNotNull(tree.getClassification());
	}
}
