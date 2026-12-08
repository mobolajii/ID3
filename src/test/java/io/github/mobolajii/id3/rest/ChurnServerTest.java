package io.github.mobolajii.id3.rest;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;

import org.junit.Test;

import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.tree.DecisionTreeNode;
import io.github.mobolajii.id3.util.ID3Utils;

@SuppressWarnings("rawtypes")
public class ChurnServerTest {

	@Test
	public void classifyRemembersThePath() {
		Builder wetter = new Builder("Wetter");
		Builder spielen = new Builder("Spielen");
		ArrayList<CSVAttribute[]> dataset = new ArrayList<>();
		dataset.add(new CSVAttribute[] { wetter.catAtt("sonnig"), spielen.catAtt("1") });
		dataset.add(new CSVAttribute[] { wetter.catAtt("regnerisch"), spielen.catAtt("0") });
		dataset.add(new CSVAttribute[] { wetter.catAtt("sonnig"), spielen.catAtt("1") });
		DecisionTreeNode tree = ID3Utils.generateTree(dataset, 1);

		CSVAttribute[] customer = { wetter.catAtt("sonnig"), spielen.catAtt("0") };
		ArrayList<String> path = new ArrayList<>();
		String result = ChurnServer.classify(tree, customer, path);

		assertEquals("1", result);
		assertEquals("Wetter = sonnig", path.get(0));
	}
}
