package io.github.mobolajii.id3.io.attr;

@SuppressWarnings("rawtypes")

/**
 * Class for the categorical attributes
 * @implements accesses the interface CSVAttribute and takes over the stored data types (part of a generic implementation)
 */
public class CatAtt implements CSVAttribute {
	String value;
	Builder builder;

	/**
	 * Constructor
	 *
	 * @param value
	 * @param builder
	 */
	public CatAtt(String value, Builder builder) {
		this.value = value;
		this.builder = builder;
	}

	/**
	 * @Override because the read values from CSVAttribute (superclass) can be overwritten with it
	 *
	 * Set value for the attribute
	 *
	 * @param value the value
	 */
	@Override
	public void setValue(Object value) {
		this.value = (String) value;
	}

	/**
	 * Get value for attribute
	 *
	 * @return
	 */
	@Override
	public Object getValue() {
		return value;
	}

	/**
	 * Get for attribute builder
	 *
	 * @return builder
	 */
	public Builder getBuilder() {
		return builder;
	}
}

