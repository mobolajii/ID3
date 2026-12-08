package io.github.mobolajii.id3.io.attr;

@SuppressWarnings("rawtypes")
/**
 * Class for continuous attributes
 */
public class ConAtt implements CSVAttribute {
	double value;
	Builder builder;

	/**
	 * Constructor method for the conversion from String to Double
	 * @param value
	 * @param builder
	 */
	public ConAtt(String value, Builder builder) {
		this.value = Double.parseDouble(value);
		this.builder = builder;
	}

	/**
	 * assign value for the attribute and conversion into Double
	 */
	@Override
	public void setValue(Object value) {
		this.value = (double) value;
	}
	
	@Override
	public Object getValue() {
		return this.value;
	}
	
	public Builder getBuilder() {
		return builder;
	}
}

