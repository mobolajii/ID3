package io.github.mobolajii.id3.util;

import java.util.ArrayList;
import java.util.Collections;

import io.github.mobolajii.id3.tree.DecisionTreeNode;

/**
 * Prints a decision tree as text, one node per line.
 */
public class TreePrinter {

	/**
	 * Builds the text version of a tree.
	 *
	 * @param root      the root of the tree
	 * @param labelName name of the class attribute for the leaves (can be null)
	 * @return the tree as text, e.g. "Wetter?" followed by one line per branch
	 */
	public static String print(DecisionTreeNode root, String labelName) {
		StringBuilder sb = new StringBuilder();
		sb.append(describe(root, labelName)).append("\n");
		appendChildren(sb, root, "", labelName);
		return sb.toString();
	}

	private static String describe(DecisionTreeNode node, String labelName) {
		if (node.isLeaf()) {
			if (labelName == null) {
				return node.getClassification();
			}
			return labelName + " = " + node.getClassification();
		}
		return node.getAttribute() + "?";
	}

	private static void appendChildren(StringBuilder sb, DecisionTreeNode node, String prefix, String labelName) {
		if (node.isLeaf() || node.getValuesForChildren() == null) {
			return;
		}
		// the children are stored in a HashMap, so sort the values to get the same output every time
		ArrayList<String> values = node.getValuesForChildren();
		Collections.sort(values);
		for (int i = 0; i < values.size(); i++) {
			boolean last = i == values.size() - 1;
			DecisionTreeNode child = node.getNext(values.get(i));
			sb.append(prefix).append(last ? "└─ " : "├─ ").append(values.get(i)).append(" → ")
					.append(describe(child, labelName)).append("\n");
			appendChildren(sb, child, prefix + (last ? "    " : "│   "), labelName);
		}
	}
}
