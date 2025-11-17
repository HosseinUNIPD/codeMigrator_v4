package com.kobil.ssms.kernel.logic.logic.dbresources;


/**
 * This class represents a text resource property and it's change state.
 * 
 * @author Roman Trenda
 *
 */
public class TextResourceValue implements Cloneable, Comparable<TextResourceValue> {
	public enum TextResourceValueState {
		UNCHANGED(""),
		EDITED("textResourceValue.edited"),
		DELETED("textResourceValue.deleted"),
		ADDED("textResourceValue.added");
		
		String state;
		
		TextResourceValueState(String state) {
			this.state = state;
		}
		
		public String getStateString() {
			return state;
		}
	}
	
	private String key;

	private String value;
	
	private String originValue;

	private TextResourceValueState state;

	public TextResourceValue() {
		this("", "", TextResourceValueState.UNCHANGED);
	}

	public TextResourceValue(String key, String value) {
		this(key, value, TextResourceValueState.UNCHANGED);
	}

	public TextResourceValue(String key, String value, TextResourceValueState state) {
		if (key == null) {
			key = "";
		}

		if (value == null) {
			value = "";
		}

		this.key = key;
		this.value = value;
		this.state = state;
		originValue = value;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		if (value == null) {
			value = "";
		}
		
		boolean valueUnchaged = value.equals(originValue);
		
		this.value = value;
		
		if (state == TextResourceValueState.DELETED) {
			return;
		}
		
		if (valueUnchaged == false) {
			if (state != TextResourceValueState.ADDED) {
				state = TextResourceValueState.EDITED;
			}
			
			return;
		}
		
		state = TextResourceValueState.UNCHANGED;		
	}

	public TextResourceValueState getState() {
		return state;
	}

	public void setState(TextResourceValueState state) {
		this.state = state;
	}
	
	public void reset() {
		if (state == TextResourceValueState.EDITED) {
			value = originValue;
		}
		state = TextResourceValueState.UNCHANGED;
	}
	
	public void adoptChange() {
		if (state == TextResourceValueState.UNCHANGED) {
			return;
		}
		
		originValue = this.value;
		state = TextResourceValueState.UNCHANGED;
	}
	
	public boolean isAdded() {
		return state == TextResourceValueState.ADDED;
	}
	
	public boolean isEdited() {
		return state == TextResourceValueState.EDITED;
	}

	public boolean isDeleted() {
		return state == TextResourceValueState.DELETED;
	}

	public String getOriginValue() {
		return originValue;
	}
	
	private void setOriginValue(String originValue) {
		this.originValue = originValue;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((key == null) ? 0 : key.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		TextResourceValue other = (TextResourceValue) obj;
		if (key == null) {
			if (other.key != null)
				return false;
		} else if (!key.equals(other.key))
			return false;
		return true;
	}
	
	public TextResourceValue clone() {
		TextResourceValue clonedTextResourceValue = new TextResourceValue(getKey(), getValue(), getState());
		clonedTextResourceValue.setOriginValue(getOriginValue());
		
		return clonedTextResourceValue;
	}

	@Override
	public int compareTo(TextResourceValue compareObject) {
		return getKey().compareTo(compareObject.getKey());
	}
}
