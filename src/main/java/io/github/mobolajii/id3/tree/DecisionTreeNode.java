package io.github.mobolajii.id3.tree;

import java.util.ArrayList;
import java.util.HashMap;

// Class for representing a node in the decision tree.

public class DecisionTreeNode {

    //The parent node in the decision tree.

    protected DecisionTreeNode parent;

    //The attribute index to check.

    protected int attributeIndex;
    
    protected String attribute;

    //The checked split condition values and the nodes for these conditions.

    HashMap<String, DecisionTreeNode> splits = null;
    
    protected boolean isRootNode = false;
    
    protected boolean isLeafNode = false;
    
    protected String classification;

    // Constructor
    public DecisionTreeNode() {
    	}

    // A node is used and set as the parent node
    public DecisionTreeNode(DecisionTreeNode parent) {
    	setParent(parent);
    }

    // Set the root node; the parent node becomes the root node
    public void setRoot() {
    	setParent(null);
    	isRootNode = true;
    }

    /**
     * @return the attribute of the node is returned
     */
    public String getAttribute() {
    	return attribute;
    }

    public void setAttribute(String attribute) {
    	this.attribute = attribute;
    }
    
    /**
     * 
     * @param classification of the node
     */
    public void setClassification(String classification) {
    	this.classification = classification;
    }

    public String getClassification() {
    	return classification;
    }

    // All child nodes are returned
    public ArrayList<DecisionTreeNode> getChildren() {
    	if (splits != null) {
    		return new ArrayList<>(splits.values());
    	} else {
    		return null;
    	}
    }

    // Values for the child nodes
    public ArrayList<String> getValuesForChildren() {
    	if (splits != null) {
    		return new ArrayList<>(splits.keySet());
    	} else {
    		return null;
    	}
    }

    // Node is set as a leaf
    public void setLeaf(boolean status) {
    	isLeafNode = status;
    }

    public void makeLeaf() {
    	setLeaf(true);
    	splits = null;
    }

    // Set parent node to NULL for all previous child nodes
    public void prune() {
    	getChildren().forEach(x -> x.setParent(null));
    	makeLeaf();
    }

    // A node only used temporarily for pruning
    public void tempPrune() {
    	setLeaf(true);
    }

    // "Undo" the previous tempPrune action
    public void reverseTempPrune() {
    	setLeaf(false);
    }

    
    public DecisionTreeNode getNext(String value) {
    	if (splits != null) {
    		return splits.get(value);
    	}
    	return null;
    }

    public void setSplit(String value, DecisionTreeNode node) {
    	if (splits != null) {
    		splits.put(value, node);
    	} else {
    		splits = new HashMap<>();
    		splits.put(value, node);
    	}
    }
    
    public boolean isLeaf() {
    	return isLeafNode;
    }
    
    public void setAttIndex(int index) {
    	attributeIndex = index;
    }
    
    public int getAttIndex() {
    	if (!isLeafNode) {
    		return attributeIndex;
    	}
    	return -1;
    }
    
    public void setParent(DecisionTreeNode parent) {
    	this.parent = parent;
    }
    
    public DecisionTreeNode getParent() {
    	return parent;
    }  
}

