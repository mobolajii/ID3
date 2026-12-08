package io.github.mobolajii.id3.io;

import io.github.mobolajii.id3.tree.DecisionTreeNode;

import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.output.Format;
import org.jdom2.output.XMLOutputter;

/**
 * Serializes the decision tree in form of an XML structure.
 */
public class XMLWriter {

    /**
     * Serialize decision tree to specified path.
     *
     * @param path         the path to write to.
     * @param decisionTree the tree to serialize.
     * @throws IOException if something goes wrong.
     */
    public static void writeXML(String path, DecisionTreeNode decisionTree) throws IOException {
    	Element firstShift = new Element("DecisionTree"); // "create" tree
    	LinkedList<DecisionTreeNode> nodes = new LinkedList<>(); // list for the nodes
    	LinkedList<Element> link = new LinkedList<>();	// list for the single elements
    	nodes.add(decisionTree); // first node is added
    	link.add(firstShift);

		// in case the list of nodes is empty, the tree creation is finished
		// otherwise the loop is run until all nodes have been looked at
    	while (!nodes.isEmpty()) {
    		DecisionTreeNode actualNode = nodes.pop();
			// if it is a leaf, no further branching can happen
			// otherwise a new XML element is created
    		if (!actualNode.isLeaf()) {
    			Element nodeAttribute = new Element("Node");
    			nodeAttribute.setAttribute("attribute", actualNode.getAttribute());
				// if the list is not empty, then a link to the attribute is created
    			if (!link.isEmpty()) {
    				link.pop().addContent(nodeAttribute);
    			}

				// as long as the index is smaller than the child nodes, a new element is created
				// children are then added to the list
    			for (int i = 0; i < actualNode.getChildren().size(); i++) {
    				Element nextShift = new Element("IF");
    				nextShift.setAttribute("value", actualNode.getValuesForChildren().get(i));
    				nodeAttribute.addContent(nextShift);
    				link.add(nextShift);
    				nodes.add(actualNode.getChildren().get(i));
    			}
			  // creation of the leaf node and adding the link
    		} else {
    			Element thirdShift = new Element("LeafNode");
    			thirdShift.setAttribute("class", actualNode.getClassification());
    			if (!link.isEmpty()) {
    				link.pop().addContent(thirdShift);
    			}
    		}
    	}
		// create document and output as XML
    	Document ended = new Document(firstShift);
    	XMLOutputter xmlOutput = new XMLOutputter(Format.getPrettyFormat());
    	try(FileWriter fileWrite = new FileWriter(path)) {
    		xmlOutput.output(ended, fileWrite);
    	}
    }
}

