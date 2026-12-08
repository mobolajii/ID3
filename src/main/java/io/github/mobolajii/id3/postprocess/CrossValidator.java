package io.github.mobolajii.id3.postprocess;

import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.tree.DecisionTreeNode;
import io.github.mobolajii.id3.util.PartUtils;
import io.github.mobolajii.id3.util.TreePerformanceUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;

//Contains util methods for performing a cross-validation.

public class CrossValidator {

    /**
     * Performs a cross-validation with the specified dataset and the function to train the model.
     *
     * @param dataset        the complete dataset to use.
     * @param labelAttribute the label attribute.
     * @param trainFunction  the function to train the model with.
     * @param numFolds       the number of data folds.
     * @return bestDecision the tree with the best estimation
     *
     */
    @SuppressWarnings("rawtypes")
	public static DecisionTreeNode performCrossValidation(List<CSVAttribute[]> dataset, int labelAttribute,
                                                          BiFunction<List<CSVAttribute[]>, Integer, DecisionTreeNode> trainFunction,
                                                          int numFolds) {
    	//
    	ArrayList<Collection<CSVAttribute[]>> subset = PartUtils.partByNumber(dataset, numFolds);
    	DecisionTreeNode bestDecision = null; // variable for the best tree
    	double bestAccuracy = Double.MIN_VALUE; // accuracy calculation with the lowest runtime
    	double tempAccuracy; // currently considered accuracy calculation

		// split into the given subsets and save each in a new list
    	for (int i = 1; i < numFolds; i++) {
    		ArrayList<CSVAttribute[]> currentList = new ArrayList<>();
    		for (int j = 0; j < subset.size(); j++) {
    			if (j != i) {
    				currentList.addAll(subset.get(j));
    			}
    		}

			// train a tree for the created subsets
			// calculate accuracy
    		DecisionTreeNode tree = trainFunction.apply(currentList, labelAttribute);
    		tempAccuracy = TreePerformanceUtils.getClassAccuracy((List<CSVAttribute[]>) subset.get(i), labelAttribute, tree);
			// compare accuracies and return the best one
			if (tempAccuracy > bestAccuracy) {
    			bestAccuracy = tempAccuracy;
    			bestDecision = tree;
    		}
    	}
    	return bestDecision;
    }
    
    /**
     * Performing the cross validation with the pruned datasets
	 * This is supposed to check if the performance has improved
     * 
     * @param dataset        the complete dataset to use.
     * @param labelAttribute the label attribute.
     * @param trainFunction  the function to train the model with.
     * @param numFolds       the number of data folds.
     * @return bestDecision
     *
     */

	@SuppressWarnings("rawtypes")
	public static DecisionTreeNode performCrossValidation(List<CSVAttribute[]> dataset, int labelAttribute,
														  BiFunction<List<CSVAttribute[]>, Integer, DecisionTreeNode> trainFunction,
														  List<CSVAttribute[]> pruningDataset, int numFolds) throws Exception {

		ArrayList<Collection<CSVAttribute[]>> subset = PartUtils.partByNumber(dataset, numFolds);
		DecisionTreeNode bestDecision = null;
		double bestAccuracy = Double.MIN_VALUE;
		double tempAccuracy;

		// split
		for (int i = 1; i < numFolds; i++) {
			ArrayList<CSVAttribute[]> currentList = new ArrayList<>();
			for (int j = 0; j < subset.size(); j++) {
				if (j != i) {
					currentList.addAll(subset.get(j));
				}
			}
			// train tree
			DecisionTreeNode tree = trainFunction.apply(currentList, labelAttribute);
			// prune the tree to avoid overfitting of the trainFunction
			ReducedErrorPruner pruning = new ReducedErrorPruner();
			pruning.prune(tree, pruningDataset, labelAttribute);
			tempAccuracy = TreePerformanceUtils.getClassAccuracy((List<CSVAttribute[]>) subset.get(i), labelAttribute, tree);
			if (tempAccuracy > bestAccuracy) {
				bestAccuracy = tempAccuracy;
				bestDecision = tree;
			}
		}
		return bestDecision;
	}
}

