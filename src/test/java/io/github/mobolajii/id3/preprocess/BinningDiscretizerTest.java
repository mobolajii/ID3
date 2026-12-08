package io.github.mobolajii.id3.preprocess;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.io.attr.CatAtt;

@SuppressWarnings("rawtypes")
public class BinningDiscretizerTest {

	// Minimum = 1, Maximum = 10 -> 4 bins with interval size 2.25 -> bounds at 3.25, 5.5 and 7.75
	private List<CSVAttribute[]> createDataset() {
		Builder builder = new Builder("Zahl");
		List<CSVAttribute[]> dataset = new ArrayList<>();
		for (String value : new String[] { "10", "1", "5", "2", "8", "4", "7", "3", "9", "6" }) {
			dataset.add(new CSVAttribute[] { builder.conAtt(value) });
		}
		return dataset;
	}

	@Test
	public void valuesBecomeCategorical() {
		List<CSVAttribute[]> result = new BinningDiscretizer().discretize(4, createDataset(), 0);
		for (CSVAttribute[] row : result) {
			assertEquals(CatAtt.class, row[0].getClass());
		}
	}

	@Test
	public void smallestValueLandsInFirstBin() {
		List<CSVAttribute[]> result = new BinningDiscretizer().discretize(4, createDataset(), 0);
		assertEquals("kleiner oder gleich 3.25", result.get(1)[0].getValue());
	}

	@Test
	public void biggestValueLandsInLastBin() {
		List<CSVAttribute[]> result = new BinningDiscretizer().discretize(4, createDataset(), 0);
		assertEquals("mehr als 7.75", result.get(0)[0].getValue());
	}

	@Test
	public void middleValueLandsInMiddleBin() {
		List<CSVAttribute[]> result = new BinningDiscretizer().discretize(4, createDataset(), 0);
		// 5 lies between 3.25 and 5.5
		assertTrue(((String) result.get(2)[0].getValue()).startsWith("zwischen 3.25"));
	}

	@Test
	public void wrongAttributeIdReturnsNull() {
		assertNull(new BinningDiscretizer().discretize(4, createDataset(), 5));
		assertNull(new BinningDiscretizer().discretize(4, createDataset(), -1));
	}

	@Test
	public void emptyDatasetReturnsNull() {
		assertNull(new BinningDiscretizer().discretize(4, new ArrayList<>(), 0));
	}

	@Test
	public void singleValueCanBeBinnedAfterwards() {
		BinningDiscretizer discretizer = new BinningDiscretizer();
		discretizer.discretize(4, createDataset(), 0);
		// the intervals from above are used again for new values
		assertEquals("kleiner oder gleich 3.25", discretizer.getBin(1.0, 0));
		assertEquals("mehr als 7.75", discretizer.getBin(11.0, 0));
	}

	@Test
	public void sortedValuesFindTheMinimumToo() {
		// ascending order used to break the minimum search
		Builder builder = new Builder("Zahl");
		List<CSVAttribute[]> dataset = new ArrayList<>();
		for (String value : new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10" }) {
			dataset.add(new CSVAttribute[] { builder.conAtt(value) });
		}
		List<CSVAttribute[]> result = new BinningDiscretizer().discretize(4, dataset, 0);
		assertEquals("kleiner oder gleich 3.25", result.get(0)[0].getValue());
		assertEquals("mehr als 7.75", result.get(9)[0].getValue());
	}
}

