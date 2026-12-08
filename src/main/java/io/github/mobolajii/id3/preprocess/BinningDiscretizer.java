package io.github.mobolajii.id3.preprocess;

import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.io.attr.ConAtt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

// Class that holds logic for discretizing values.
public class BinningDiscretizer {

	// the intervals that were found for each attribute, needed to bin single values later
	private final HashMap<Integer, ArrayList<Double>> intervalsPerAttribute = new HashMap<>();

    /**
     * Discretizes a collection of examples according to the number of bins and the respective attribute ID.
     *
     * @param numberOfBins Specifies the number of numeric ranges that the data will be split up in.
     * @param examples     The list of examples to discretize.
     * @param attributeId  The ID of the attribute to discretize.
     * @return the list of discretized examples.
     */
    public List<CSVAttribute[]> discretize(int numberOfBins, List<CSVAttribute[]> examples, int attributeId) {
    	// check the validity of the dataset
    	if (examples != null && !examples.isEmpty()) {

			// there must not be more attributes contained than are in the list
			if (attributeId >= examples.get(0).length || attributeId < 0) {
				return null;
			}

			// in case more bins are given than the attribute has distinct values
			if (((ConAtt) examples.get(0)[attributeId]).getBuilder().getConVal().size() <= numberOfBins) {
				System.out.println("Es wurden mehr Bins gewaehlt, als es Attributsauspraegungen gibt! Bitte korrigieren.");
			}

			// only continuous attributes can be discretized
			for (int i = 0; i < examples.size(); i++) {
    			if (ConAtt.class != examples.get(i)[attributeId].getClass()) {
    				return null;
    			}
    		}

			double minimum = Double.MAX_VALUE; // initialization with the highest possible value
			double maximum = Double.MIN_VALUE; // initialization with the lowest possible value

    		// find minimum and maximum to be able to set the bins afterwards
    		for (int i = 0; i < examples.size(); i++) {
    			ConAtt tempVal = (ConAtt) examples.get(i)[attributeId];
    			if ((double) tempVal.getValue() > maximum) {
    				maximum = (double) tempVal.getValue();
    			}
    			if ((double) tempVal.getValue() < minimum) {
    				minimum = (double) tempVal.getValue();
    			}
    		}

			// the size of the interval is set by subtracting the minimum from the maximum and then dividing by the number of bins
    		double sizeOfInterval = (maximum - minimum) / numberOfBins;
    		double tempVal = minimum + sizeOfInterval;
    		ArrayList<Double> interval = new ArrayList<>();

			// storing the intervals
    		for (int i = 0; i < numberOfBins-1; i++) {
    			interval.add(Math.round(tempVal * 100d) / 100d);
    			tempVal += sizeOfInterval;
    		}
    		intervalsPerAttribute.put(attributeId, interval);

			// afterwards the complete dataset is gone through and the output for the tree is created
    		for (int i = 0; i < examples.size(); i++) {
    			ConAtt att = (ConAtt) examples.get(i)[attributeId];
    			for (int j = 0; j < interval.size(); j++) {
    				if ((double) att.getValue() <= interval.get(j)) {
    					if ( j == 0) {
    						((ConAtt) examples.get(i)[attributeId]).getBuilder().clearConValue();
    						examples.get(i)[attributeId] = ((ConAtt) examples.get(i)[attributeId]).getBuilder().catAtt("kleiner oder gleich " + interval.get(j));
    						break;
    					} else {
    						((ConAtt) examples.get(i)[attributeId]).getBuilder().clearConValue();
    						examples.get(i)[attributeId] = ((ConAtt) examples.get(i)[attributeId]).getBuilder().catAtt("zwischen " + interval.get(j-1) + "und " + interval.get(j));
    						break;
    					}
    				} else if (j == interval.size()-1) {
    					((ConAtt) examples.get(i)[attributeId]).getBuilder().clearConValue();
    					examples.get(i)[attributeId] = ((ConAtt) examples.get(i)[attributeId]).getBuilder().catAtt("mehr als " + interval.get(j));
    				}
    			}
    		}
    		return examples;
    	}    	
        return null;
    }

    /**
     * Bins a single value with the intervals that were found for the attribute before.
     *
     * @param value       the value to bin
     * @param attributeId the ID of the attribute
     * @return the bin as text, or null if the attribute was never discretized
     */
    public String getBin(double value, int attributeId) {
    	ArrayList<Double> interval = intervalsPerAttribute.get(attributeId);
    	if (interval == null) {
    		return null;
    	}
    	for (int j = 0; j < interval.size(); j++) {
    		if (value <= interval.get(j)) {
    			if (j == 0) {
    				return "kleiner oder gleich " + interval.get(j);
    			}
    			return "zwischen " + interval.get(j-1) + "und " + interval.get(j);
    		}
    	}
    	return "mehr als " + interval.get(interval.size()-1);
    }
}

