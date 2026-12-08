package io.github.mobolajii.id3.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.tree.DecisionTreeNode;

@SuppressWarnings("rawtypes")
public class ID3UtilsTest {

	private ArrayList<CSVAttribute[]> dataset;

	// weather decides the label, wind has no influence
	// Label: 1 = play, 0 = don't play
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
	public void generateTreeUsesAttributeWithHighestGainAsRoot() {
		DecisionTreeNode root = ID3Utils.generateTree(dataset, 2);
		assertEquals("Wetter", root.getAttribute());
		assertEquals(0, root.getAttIndex());
	}

	@Test
	public void generateTreeClassifiesLeaves() {
		DecisionTreeNode root = ID3Utils.generateTree(dataset, 2);
		DecisionTreeNode sonnig = root.getNext("sonnig");
		DecisionTreeNode regnerisch = root.getNext("regnerisch");
		assertTrue(sonnig.isLeaf());
		assertTrue(regnerisch.isLeaf());
		assertEquals("1", sonnig.getClassification());
		assertEquals("0", regnerisch.getClassification());
	}

	@Test
	public void generateTreeHasThreeNodes() {
		DecisionTreeNode root = ID3Utils.generateTree(dataset, 2);
		assertEquals(3, ID3Utils.getTSize(root));
	}

	@Test
	public void generateTreeWithWrongLabelIndexReturnsNull() {
		assertNull(ID3Utils.generateTree(dataset, 3));
		assertNull(ID3Utils.generateTree(dataset, -1));
	}

	@Test
	public void generateTreeWithEmptyDatasetReturnsNull() {
		assertNull(ID3Utils.generateTree(new ArrayList<>(), 2));
		assertNull(ID3Utils.generateTree(null, 2));
	}

	@Test
	public void generateTreeWithTiedLabelsInTheRoot() {
		// exactly as many 0 as 1 labels, the root has no parent to fall back on
		Builder wetter = new Builder("Wetter");
		Builder spielen = new Builder("Spielen");
		ArrayList<CSVAttribute[]> tied = new ArrayList<>();
		tied.add(new CSVAttribute[] { wetter.catAtt("sonnig"), spielen.catAtt("1") });
		tied.add(new CSVAttribute[] { wetter.catAtt("regnerisch"), spielen.catAtt("0") });
		DecisionTreeNode root = ID3Utils.generateTree(tied, 1);
		assertEquals("1", root.getClassification());
	}

	@Test
	public void getTSizeOfLeafAndNull() {
		DecisionTreeNode leaf = new DecisionTreeNode();
		leaf.makeLeaf();
		assertEquals(1, ID3Utils.getTSize(leaf));
		assertEquals(0, ID3Utils.getTSize(null));
	}

	@Test
	public void sameValueReturnsValueIfAllEqual() {
		ArrayList<CSVAttribute[]> sonnig = new ArrayList<>();
		sonnig.add(dataset.get(0));
		sonnig.add(dataset.get(2));
		assertEquals("sonnig", ID3Utils.sameValue(sonnig, 0));
	}

	@Test
	public void sameValueReturnsNullIfValuesDiffer() {
		assertNull(ID3Utils.sameValue(dataset, 0));
	}

	@Test
	public void getMaxElementsInListFindsIndexOfMaximum() {
		List<Double> gains = new ArrayList<>(Arrays.asList(0.1, 0.7, 0.3));
		assertEquals(1, ID3Utils.getMaxElementsInList(gains));
	}

	@Test
	public void getMaxElementsInListIgnoresZeroAndNegativeGain() {
		List<Double> gains = new ArrayList<>(Arrays.asList(0.0, -1.0, 0.0));
		assertEquals(-1, ID3Utils.getMaxElementsInList(gains));
	}
}

