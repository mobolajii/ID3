package io.github.mobolajii.id3.util;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;

import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.tree.DecisionTreeNode;

@SuppressWarnings("rawtypes")
public class TreePerformanceUtilsTest {

	private static final double DELTA = 0.0001;

	private ArrayList<CSVAttribute[]> createDataset(String[][] rows) {
		Builder wetter = new Builder("Wetter");
		Builder spielen = new Builder("Spielen");
		ArrayList<CSVAttribute[]> dataset = new ArrayList<>();
		for (String[] row : rows) {
			dataset.add(new CSVAttribute[] { wetter.catAtt(row[0]), spielen.catAtt(row[1]) });
		}
		return dataset;
	}

	@Test
	public void perfectTreeHasPerfectPerformance() {
		String[][] rows = { { "sonnig", "1" }, { "regnerisch", "0" }, { "sonnig", "1" }, { "sonnig", "1" } };
		ArrayList<CSVAttribute[]> dataset = createDataset(rows);
		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 1);

		double[] performance = TreePerformanceUtils.getTreePerformance(dataset, 1, "1", tree);
		assertEquals(1.0, performance[0], DELTA); // accuracy
		assertEquals(1.0, performance[1], DELTA); // Precision
		assertEquals(1.0, performance[2], DELTA); // Recall
	}

	@Test
	public void treeThatAlwaysSaysZeroHasNoRecall() {
		// tree with only one leaf that always says 0
		DecisionTreeNode leaf = new DecisionTreeNode();
		leaf.setClassification("0");
		leaf.makeLeaf();

		String[][] rows = { { "sonnig", "1" }, { "regnerisch", "0" }, { "sonnig", "1" }, { "sonnig", "1" } };
		double[] performance = TreePerformanceUtils.getTreePerformance(createDataset(rows), 1, "1", leaf);
		assertEquals(0.25, performance[0], DELTA);
		assertEquals(0.0, performance[2], DELTA);
	}

	@Test
	public void perfectTreeHasPerfectF1() {
		String[][] rows = { { "sonnig", "1" }, { "regnerisch", "0" }, { "sonnig", "1" }, { "sonnig", "1" } };
		ArrayList<CSVAttribute[]> dataset = createDataset(rows);
		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 1);
		assertEquals(1.0, TreePerformanceUtils.getClassF1(dataset, 1, "1", tree), DELTA);
	}

	@Test
	public void getClassAccuracyReturnsAccuracy() {
		String[][] rows = { { "sonnig", "1" }, { "regnerisch", "0" }, { "sonnig", "1" }, { "sonnig", "1" } };
		ArrayList<CSVAttribute[]> dataset = createDataset(rows);
		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 1);
		assertEquals(1.0, TreePerformanceUtils.getClassAccuracy(dataset, 1, tree), DELTA);
	}
}

