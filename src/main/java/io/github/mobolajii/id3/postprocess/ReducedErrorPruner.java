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

		// use of a FIFO list
    	LinkedList<DecisionTreeNode> nodes = new LinkedList<>();
    	DecisionTreeNode currentNode;
    	DecisionTreeNode currentNodeForPrunning = null;
    	
    	double tempAccuracy;  // accuracy after cutting the node
    	double bestAccuracy;  // best accuracy
    	double treeAccuracy;  // accuracy of the tree itself
    	
    	while (true) {
    		bestAccuracy = -1; // reset
    		treeAccuracy = TreePerformanceUtils.getClassAccuracy((List<CSVAttribute[]>) validationExamples, labelAttributeId, trainedDecisionTree);

			// pruning only works as long as the node is not a leaf
    		if (!trainedDecisionTree.isLeaf()) {
    			nodes.add(trainedDecisionTree);
    		}

			// go over all nodes and work according to the FIFO principle
    		while (!nodes.isEmpty()) {
    			currentNode = nodes.pop();
    			currentNode.tempPrune();
    			tempAccuracy = TreePerformanceUtils.getClassAccuracy((List<CSVAttribute[]>) validationExamples, labelAttributeId, trainedDecisionTree);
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
}

