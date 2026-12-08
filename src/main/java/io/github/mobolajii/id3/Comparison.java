package io.github.mobolajii.id3;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.postprocess.ReducedErrorPruner;
import io.github.mobolajii.id3.preprocess.BinningDiscretizer;
import io.github.mobolajii.id3.tree.DecisionTreeNode;
import io.github.mobolajii.id3.tree.RandomForest;
import io.github.mobolajii.id3.util.DatasetUtils;
import io.github.mobolajii.id3.util.ID3Utils;
import io.github.mobolajii.id3.util.PartUtils;
import io.github.mobolajii.id3.util.TreePerformanceUtils;

@SuppressWarnings("rawtypes")
public class Comparison {

	// compares a single tree with a random forest and pruning on accuracy with pruning on f1
	public static void main(String[] args) throws IOException {
		String path = args.length > 0 ? args[0] : "src/main/resources/churn_data.csv";
		List<CSVAttribute[]> dataset = DatasetUtils.loadChurnDataset(path, new BinningDiscretizer());

		// same split as in Main: 50 % tree creation, 20 % pruning, 30 % test
		ArrayList<Collection<CSVAttribute[]>> useDataset = PartUtils.partByNumber(dataset, 2);
		ArrayList<Collection<CSVAttribute[]>> testDataset = PartUtils.partByPercent(useDataset.get(1), 40);
		ArrayList<CSVAttribute[]> treeCreationDataset = (ArrayList<CSVAttribute[]>) useDataset.get(0);
		ArrayList<CSVAttribute[]> prunDataset = (ArrayList<CSVAttribute[]>) testDataset.get(0);
		ArrayList<CSVAttribute[]> restTestDataset = (ArrayList<CSVAttribute[]>) testDataset.get(1);

		DecisionTreeNode tree = ID3Utils.generateTree(treeCreationDataset, 10);
		printPerformance("Single tree", restTestDataset, tree);

		// 25 trees on random samples, majority vote
		RandomForest forest = new RandomForest();
		forest.train(treeCreationDataset, 10, 25);
		printForestPerformance("Random forest (25 trees)", restTestDataset, forest);

		// the tree is deterministic, so training twice gives two identical trees
		DecisionTreeNode prunedOnAccuracy = ID3Utils.generateTree(treeCreationDataset, 10);
		new ReducedErrorPruner().prune(prunedOnAccuracy, prunDataset, 10);
		printPerformance("Pruned on accuracy", restTestDataset, prunedOnAccuracy);

		DecisionTreeNode prunedOnF1 = ID3Utils.generateTree(treeCreationDataset, 10);
		new ReducedErrorPruner().prune(prunedOnF1, prunDataset, 10, "f1", "1");
		printPerformance("Pruned on f1", restTestDataset, prunedOnF1);
	}

	private static void printPerformance(String name, ArrayList<CSVAttribute[]> testDataset, DecisionTreeNode tree) {
		NumberFormat formate = new DecimalFormat("#0.0000");
		double[] performance = TreePerformanceUtils.getTreePerformance(testDataset, 10, "1", tree);
		System.out.println(name + ":");
		System.out.println("Accuracy: " + formate.format(performance[0]));
		System.out.println("Precision: " + formate.format(performance[1]));
		System.out.println("Recall: " + formate.format(performance[2]));
		System.out.println("Anzahl der Knoten: " + ID3Utils.getTSize(tree) + "\n");
	}

	// the same for the forest, every tree votes and the majority wins
	private static void printForestPerformance(String name, ArrayList<CSVAttribute[]> testDataset, RandomForest forest) {
		int predictionCount = 0;
		int positiveCount = 0;
		int truePos = 0;
		int falsePos = 0;

		for (int i = 0; i < testDataset.size(); i++) {
			String actualClass = (String) testDataset.get(i)[10].getValue();
			String predictedClass = forest.classify(testDataset.get(i));
			if (predictedClass.equals(actualClass)) {
				predictionCount++;
			}
			if (actualClass.equals("1")) {
				positiveCount++;
				if (predictedClass.equals(actualClass)) {
					truePos++;
				}
			} else {
				if (predictedClass.equals("1")) {
					falsePos++;
				}
			}
		}

		NumberFormat formate = new DecimalFormat("#0.0000");
		System.out.println(name + ":");
		System.out.println("Accuracy: " + formate.format(predictionCount / (double) testDataset.size()));
		System.out.println("Precision: " + formate.format(truePos / (double) (truePos + falsePos)));
		System.out.println("Recall: " + formate.format(truePos / (double) positiveCount));
		System.out.println("Anzahl der Baeume: " + forest.getNumberOfTrees() + "\n");
	}
}
