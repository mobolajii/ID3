package io.github.mobolajii.id3.postprocess;

import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.tree.DecisionTreeNode;
import io.github.mobolajii.id3.util.TreePerformanceUtils;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

//Prunes a trained decision tree in a post-pruning way.

public class ReducedErrorPruner {

    /**
     * Prunes the given decision tree in-place.
     *
     * @param trainedDecisionTree The decision tree to prune.
     * @param validationExamples  the examples to validate the pruning with.
     * @param labelAttributeId    The label attribute.
     * @throws Exception 
     */
    public void prune(DecisionTreeNode trainedDecisionTree, Collection<CSVAttribute[]> validationExamples, int labelAttributeId) {
    	prune(trainedDecisionTree, validationExamples, labelAttributeId, "accuracy", null);
    }

    /**
     * Prunes the given decision tree in-place, but looks at the given metric instead of only accuracy.
     *
     * @param trainedDecisionTree The decision tree to prune.
     * @param validationExamples  the examples to validate the pruning with.
     * @param labelAttributeId    The label attribute.
     * @param metric              "accuracy", "recall" or "f1"
     * @param positiveLabelValue  the value that counts as positive for recall and f1
     */
    public void prune(DecisionTreeNode trainedDecisionTree, Collection<CSVAttribute[]> validationExamples, int labelAttributeId, String metric, String positiveLabelValue) {

		// use of a FIFO list
    	LinkedList<DecisionTreeNode> nodes = new LinkedList<>();
    	DecisionTreeNode currentNode;
    	DecisionTreeNode currentNodeForPrunning = null;
    	
    	double tempAccuracy;  // accuracy after cutting the node
    	double bestAccuracy;  // best accuracy
    	double treeAccuracy;  // accuracy of the tree itself
    	
    	while (true) {
    		bestAccuracy = -1; // reset
    		treeAccuracy = metricScore((List<CSVAttribute[]>) validationExamples, labelAttributeId, trainedDecisionTree, metric, positiveLabelValue);

			// pruning only works as long as the node is not a leaf
    		if (!trainedDecisionTree.isLeaf()) {
    			nodes.add(trainedDecisionTree);
    		}

			// go over all nodes and work according to the FIFO principle
    		while (!nodes.isEmpty()) {
    			currentNode = nodes.pop();
    			currentNode.tempPrune();
    			tempAccuracy = metricScore((List<CSVAttribute[]>) validationExamples, labelAttributeId, trainedDecisionTree, metric, positiveLabelValue);
    			currentNode.reverseTempPrune();
    			
    			if (tempAccuracy > bestAccuracy) {
    				bestAccuracy = tempAccuracy;
    				currentNodeForPrunning = currentNode;
    			}
    			
    			currentNode.getChildren().stream().filter(i -> !i.isLeaf()).forEach(nodes::add);
    		}
    		if (bestAccuracy >= treeAccuracy) {
    			currentNodeForPrunning.prune();
    		} else {
				// abort if only a bad accuracy is determined
    			break;
    		}
    	}
    }

	// the score the pruner looks at, depending on the chosen metric
	@SuppressWarnings("rawtypes")
	private double metricScore(List<CSVAttribute[]> validationExamples, int labelAttributeId, DecisionTreeNode tree, String metric, String positiveLabelValue) {
		if ("recall".equals(metric)) {
			return TreePerformanceUtils.getClassRecall(validationExamples, labelAttributeId, positiveLabelValue, tree);
		}
		if ("f1".equals(metric)) {
			return TreePerformanceUtils.getClassF1(validationExamples, labelAttributeId, positiveLabelValue, tree);
		}
		return TreePerformanceUtils.getClassAccuracy(validationExamples, labelAttributeId, tree);
	}
}

