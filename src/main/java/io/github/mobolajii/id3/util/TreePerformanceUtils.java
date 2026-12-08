package io.github.mobolajii.id3.util;

import java.util.ArrayList;
import java.util.List;

import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.tree.DecisionTreeNode;

public class TreePerformanceUtils {

	@SuppressWarnings("rawtypes")
	public static double[] getTreePerformance(List<CSVAttribute[]> examples, int labelIndex, String positiveLabelValue, DecisionTreeNode root) {
		ArrayList<CSVAttribute[]> dataset = (ArrayList<CSVAttribute[]>) examples;
		double[] performance = new double[3];

		/**
		 * Calculation of the performance
		 * 0 = accuracy
		 * 1 = precision
		 * 2 = Recall
		 */
		if(!dataset.isEmpty() && root != null && labelIndex <= dataset.get(0).length) {
			int predictionCount = 0;
			int positiveCount = 0;
			int truePos = 0;
			int falsePos = 0;

			for (int i = 0; i < dataset.size(); i++) {
				DecisionTreeNode currentNode = root;
				while (!currentNode.isLeaf()) {
					int tempAttIndex = currentNode.getAttIndex();
					String tempValue = (String) dataset.get(i)[tempAttIndex].getValue();
					currentNode = currentNode.getNext(tempValue);
				}
				String actualClass = (String) dataset.get(i)[labelIndex].getValue();
				String predictedClass = currentNode.getClassification();
				// accuracy
				if (predictedClass.equals(actualClass)) {
					predictionCount++;
				}
				// Recall
				if (actualClass.equals(positiveLabelValue)) {
					positiveCount++;
					if (predictedClass.equals(actualClass)) {
						truePos++;
					}
				// Precision
				} else {
					if (predictedClass.equals(positiveLabelValue)) {
						falsePos++;
					}
				}
			}
			performance[0] = (predictionCount / (double) dataset.size()) ; // accuracy
			// performance[] = (predictionCount / (double) dataset.size()) * 100; -> in case output in % is wanted

			performance[1] = truePos / (double) (truePos + falsePos); // Precision
			//performance[] = (truePos / (double) (truePos + falsePos)) * 100; -> in case output in % is wanted

			performance[2] = truePos / (double) positiveCount; // Recall
			//performance[] = (truePos / (double) positiveCount) * 100; -> in case output in % is wanted
				
			return performance;
		}
		return null;
		}

		
	
	/**
	 * 
	 * @param examples
	 * @param labelIndex
	 * @param root
	 * @return
	 */

	@SuppressWarnings("rawtypes")
	public static double getClassAccuracy(List<CSVAttribute[]> examples, int labelIndex, DecisionTreeNode root) {
		return getTreePerformance(examples, labelIndex, null, root)[0];
	}

	// recall of the positive class
	@SuppressWarnings("rawtypes")
	public static double getClassRecall(List<CSVAttribute[]> examples, int labelIndex, String positiveLabelValue, DecisionTreeNode root) {
		return getTreePerformance(examples, labelIndex, positiveLabelValue, root)[2];
	}

	// f1 from precision and recall
	@SuppressWarnings("rawtypes")
	public static double getClassF1(List<CSVAttribute[]> examples, int labelIndex, String positiveLabelValue, DecisionTreeNode root) {
		double[] performance = getTreePerformance(examples, labelIndex, positiveLabelValue, root);
		return 2 * performance[1] * performance[2] / (performance[1] + performance[2]);
	}
}

