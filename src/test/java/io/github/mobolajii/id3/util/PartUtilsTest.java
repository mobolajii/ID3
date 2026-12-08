package io.github.mobolajii.id3.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Collection;

import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;

@SuppressWarnings("rawtypes")
public class PartUtilsTest {

	// small dataset with one attribute, values a and b alternating
	private ArrayList<CSVAttribute[]> createDataset(int size) {
		Builder builder = new Builder("Test");
		ArrayList<CSVAttribute[]> dataset = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			dataset.add(new CSVAttribute[] { builder.catAtt(i % 2 == 0 ? "a" : "b") });
		}
		return dataset;
	}

	@Test
	public void partByNumberSplitsInEqualParts() {
		ArrayList<Collection<CSVAttribute[]>> parts = PartUtils.partByNumber(createDataset(10), 5);
		assertEquals(5, parts.size());
		for (Collection<CSVAttribute[]> part : parts) {
			assertEquals(2, part.size());
		}
	}

	@Test
	public void partByNumberPutsTheRestIntoTheLastPart() {
		ArrayList<Collection<CSVAttribute[]>> parts = PartUtils.partByNumber(createDataset(10), 3);
		assertEquals(3, parts.get(0).size());
		assertEquals(3, parts.get(1).size());
		assertEquals(4, parts.get(2).size());
	}

	@Test
	public void partByNumberNeedsAtLeastTwoParts() {
		assertNull(PartUtils.partByNumber(createDataset(10), 1));
		assertNull(PartUtils.partByNumber(createDataset(10), 11));
	}

	@Test
	public void partByPercentSplitsDataset() {
		ArrayList<Collection<CSVAttribute[]>> parts = PartUtils.partByPercent(createDataset(10), 40);
		assertEquals(4, parts.get(0).size());
		assertEquals(6, parts.get(1).size());
	}

	@Test
	public void partByPercentRejectsInvalidPercent() {
		assertNull(PartUtils.partByPercent(createDataset(10), 0));
		assertNull(PartUtils.partByPercent(createDataset(10), 100));
	}

	@Test
	public void partByValueGroupsEqualValues() {
		ArrayList<Collection<CSVAttribute[]>> parts = PartUtils.partByValue(createDataset(10), 0);
		assertEquals(2, parts.size());
		assertEquals(5, parts.get(0).size());
		assertEquals(5, parts.get(1).size());
	}

	@Test
	public void partByValueWithWrongIndexReturnsNull() {
		assertNull(PartUtils.partByValue(createDataset(10), 3));
	}

	@Test
	public void emptyDatasetReturnsNull() {
		assertNull(PartUtils.partByNumber(new ArrayList<>(), 2));
		assertNull(PartUtils.partByValue(new ArrayList<>(), 0));
	}
}

