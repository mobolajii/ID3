package io.github.mobolajii.id3.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;

@SuppressWarnings("rawtypes")
public class EntropyUtilsTest {

	private static final double DELTA = 0.0001;

	// column 0 = attribute, column 1 = label
	private ArrayList<CSVAttribute[]> createDataset(String[][] rows) {
		Builder attribute = new Builder("Attribut");
		Builder label = new Builder("Label");
		ArrayList<CSVAttribute[]> dataset = new ArrayList<>();
		for (String[] row : rows) {
			dataset.add(new CSVAttribute[] { attribute.catAtt(row[0]), label.catAtt(row[1]) });
		}
		return dataset;
	}

	@Test
	public void lgOfPowersOfTwo() {
		assertEquals(0, EntropyUtils.lg(1), DELTA);
		assertEquals(1, EntropyUtils.lg(2), DELTA);
		assertEquals(3, EntropyUtils.lg(8), DELTA);
	}

	@Test
	public void gainIsOneIfAttributeSplitsLabelPerfectly() {
		// label is half 0 and half 1 -> entropy 1, after the split everything is pure -> rest 0
		String[][] rows = { { "a", "0" }, { "b", "1" }, { "a", "0" }, { "b", "1" } };
		List<Double> gain = EntropyUtils.calcInformationGain(createDataset(rows), 1);
		assertEquals(1.0, gain.get(0), DELTA);
	}

	@Test
	public void gainIsZeroIfAttributeSaysNothingAboutLabel() {
		String[][] rows = { { "a", "0" }, { "a", "1" }, { "b", "0" }, { "b", "1" } };
		List<Double> gain = EntropyUtils.calcInformationGain(createDataset(rows), 1);
		assertEquals(0.0, gain.get(0), DELTA);
	}

	@Test
	public void labelAttributeGetsMinusOne() {
		String[][] rows = { { "a", "0" }, { "b", "1" }, { "a", "0" }, { "b", "1" } };
		List<Double> gain = EntropyUtils.calcInformationGain(createDataset(rows), 1);
		assertEquals(-1.0, gain.get(1), DELTA);
	}

	@Test
	public void gainOfEmptyDatasetIsNull() {
		assertNull(EntropyUtils.calcInformationGain(new ArrayList<>(), 1));
		assertNull(EntropyUtils.calcInformationGain(null, 1));
	}
}

