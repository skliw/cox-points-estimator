package com.coxpointsestimator.model;

public enum RaidMode
{
	NORMAL("Normal"),
	NORMAL_FULL("Normal (full layout)"),
	CHALLENGE("Challenge Mode");

	private final String label;

	RaidMode(String label)
	{
		this.label = label;
	}

	/**
	 * Full layout and Challenge Mode always use the same fixed rooms.
	 */
	public boolean isFixedLayout()
	{
		return this != NORMAL;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
