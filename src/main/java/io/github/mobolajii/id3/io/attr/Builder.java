package io.github.mobolajii.id3.io.attr;

import java.util.ArrayList;

// instance field of the different attributes
public class Builder {
	private final String header;
	private final ArrayList<String> catVal = new ArrayList<>();
	private final ArrayList<String> conVal = new ArrayList<>();

	/**
	 * Constructor method: initialization of the instance
	 *
	 * @param header
	 */
	public Builder(String header) {
		this.header = header;
	}

	/**
	 * Objects of the class ConAtt (i.e. the continuous attributes) are created
	 *
	 * @param value
	 * @return
	 */
	public ConAtt conAtt(String value) {
		storeConValue(value);
		return new ConAtt(value, this);
	}

    /** 
     * Method that stores the value, if conVal is not contained in value
     * If this is the case, value is added
	 *
     * @param value
     */
	private void storeConValue(String value) {
		if (!conVal.contains(value)) {
			conVal.add(value);
		}
	}

	public CatAtt catAtt(String value) {
		storeCatValue(value);
		return new CatAtt(value, this);
	}

	private void storeCatValue(String value) {
		if (!catVal.contains(value)) {
			catVal.add(value);
		}
	}

    /**
     * make storage space for later
     */
	public void clearConValue() {
		conVal.clear();
	}


	/**
	 * @return return list with the categorical values
	 */
	public ArrayList<String> getCatVal() {
		return catVal;
	}

	/**
	 * @return return list with the categorical values
	 */
	public ArrayList<String> getConVal() {
		return conVal;
	}

	/**
	 * @return the name of the attribute / column name
	 */
	public String getHeader() {
		return header;
	}
}

