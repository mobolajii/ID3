package io.github.mobolajii.id3.util;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.util.List;

import org.junit.Test;

import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.io.attr.CatAtt;
import io.github.mobolajii.id3.preprocess.BinningDiscretizer;

@SuppressWarnings("rawtypes")
public class DatasetUtilsTest {

	@Test
	public void loadsAndBinsTheSample() throws IOException {
		// runs from the project root, so the relative path works
		List<CSVAttribute[]> dataset = DatasetUtils.loadChurnDataset("src/main/resources/churn_sample.csv", new BinningDiscretizer());
		assertEquals(400, dataset.size());
		// after binning every column is categorical
		for (CSVAttribute[] row : dataset) {
			for (CSVAttribute att : row) {
				assertEquals(CatAtt.class, att.getClass());
			}
		}
	}
}
