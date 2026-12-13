package com.coxpointsestimator.calc;

import java.util.List;
import lombok.Value;

@Value
public class Estimate
{
	@Value
	public static class Row
	{
		String name;
		int points;
		String note;
		/** Item id used as the row icon, or -1 for none. */
		int iconItemId;
		/** Monster image name, or null to use the item icon. */
		String monsterIcon;
	}

	List<Row> rows;
	int teamPoints;
	int personalPoints;

	// Helpers
	int grubsToFinish;
	int grubsForMaxPoints;
	int thievingMaxPoints;
	int kindlingToFree;
	int kindlingForMaxPoints;
	int potionSipCapFull;
	int foodCapFull;

	UniqueResult uniques;
}
