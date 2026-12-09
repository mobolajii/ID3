package io.github.mobolajii.id3.util;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;

import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.tree.DecisionTreeNode;

@SuppressWarnings("rawtypes")
public class TreePrinterTest {

	// weather decides the label, wind has no influence
	@Test
	public void printsTheTreeAsText() throws Exception {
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
		ArrayList<CSVAttribute[]> dataset = new ArrayList<>();
		for (String[] row : rows) {
			dataset.add(new CSVAttribute[] { wetter.catAtt(row[0]), wind.catAtt(row[1]), spielen.catAtt(row[2]) });
		}

		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 2);

		String expected = "Wetter?\n"
				+ "├─ regnerisch → Spielen = 0\n"
				+ "└─ sonnig → Spielen = 1\n";
		assertEquals(expected, TreePrinter.print(tree, "Spielen"));
	}
}
