package io.github.mobolajii.id3.tree;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.util.ID3Utils;

@SuppressWarnings("rawtypes")
public class RandomForest {

	private final ArrayList<DecisionTreeNode> trees = new ArrayList<>();

	/**
	 * Trains the given number of trees, each on a random sample with replacement (bootstrap sample).
	 *
	 * @param examples      the examples to train with
	 * @param labelIndex    the index of the label attribute
	 * @param numberOfTrees how many trees the forest gets
	 */
	public void train(List<CSVAttribute[]> examples, int labelIndex, int numberOfTrees) {
		ArrayList<CSVAttribute[]> dataset = (ArrayList<CSVAttribute[]>) examples;
		// fixed seed, so the results stay reproducible
		Random random = new Random(42);

		for (int i = 0; i < numberOfTrees; i++) {
			DecisionTreeNode tree = null;
			// a sample can be unlucky and contain only one label, then draw a new one
			for (int attempt = 0; attempt < 10 && tree == null; attempt++) {
				ArrayList<CSVAttribute[]> sample = new ArrayList<>();
				for (int j = 0; j < dataset.size(); j++) {
					sample.add(dataset.get(random.nextInt(dataset.size())));
				}
				try {
					tree = ID3Utils.generateTree(sample, labelIndex);
				} catch (Exception e) {
					tree = null;
				}
			}
			if (tree != null) {
				trees.add(tree);
			}
		}
	}

	/**
	 * Every tree votes, the majority wins.
	 *
	 * @param example the example to classify
	 * @return the classification most trees voted for
	 */
	public String classify(CSVAttribute[] example) {
		HashMap<String, Integer> votes = new HashMap<>();
		ArrayList<String> order = new ArrayList<>();

		for (DecisionTreeNode tree : trees) {
			DecisionTreeNode currentNode = tree;
			while (!currentNode.isLeaf()) {
				String value = (String) example[currentNode.getAttIndex()].getValue();
				DecisionTreeNode next = currentNode.getNext(value);
				// a value this tree has never seen -> stop and take the current classification
				if (next == null) {
					break;
				}
				currentNode = next;
			}
			String vote = currentNode.getClassification();
			if (!votes.containsKey(vote)) {
				order.add(vote);
			}
			votes.put(vote, votes.getOrDefault(vote, 0) + 1);
		}

		String best = null;
		for (String vote : order) {
			if (best == null || votes.get(vote) > votes.get(best)) {
				best = vote;
			}
		}
		return best;
	}

	public int getNumberOfTrees() {
		return trees.size();
	}
}
