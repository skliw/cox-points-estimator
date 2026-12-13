package com.coxpointsestimator.calc;

import java.util.List;
import java.util.Map;
import lombok.Value;

@Value
public class UniqueResult
{
	/** Chance of each potential unique roll (0..1). */
	List<Double> rollChances;
	/** P(exactly i uniques for the team). */
	List<Double> teamDistribution;
	double teamAtLeastOne;
	double teamExpected;
	double personalShare;
	double personalAtLeastOne;
	double personalExpected;
	Map<UniqueTable, Double> personalItemChances;
	/** Chance each item drops for anyone in the team this raid. */
	Map<UniqueTable, Double> teamItemChances;
	double petChance;
	/** Per-player CM tertiaries, 0 when not applicable. */
	double dustChance;
	double kitChance;
	boolean commonsCapped;
}
