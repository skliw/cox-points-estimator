package com.coxpointsestimator.model;

import lombok.Getter;

/**
 * How much of the Tightrope room's monsters are killed. Rangers and mages are assumed to give
 * equal points, so skipping the rangers halves the room's points.
 */
@Getter
public enum RopeSkip
{
	NONE("No skip", 1.0),
	RANGERS("Skip rangers", 0.5),
	BOTH("Skip both", 0.0);

	private final String displayName;
	private final double pointsFraction;

	RopeSkip(String displayName, double pointsFraction)
	{
		this.displayName = displayName;
		this.pointsFraction = pointsFraction;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
