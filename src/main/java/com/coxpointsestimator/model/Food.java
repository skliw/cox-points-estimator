package com.coxpointsestimator.model;

import lombok.Getter;
import net.runelite.api.gameval.ItemID;

@Getter
public enum Food
{
	TIER_1("Pysk / Guanic", 1, ItemID.RAIDS_FISH0_COOKED),
	TIER_2("Suphi / Prael", 2, ItemID.RAIDS_FISH1_COOKED),
	TIER_3("Leckish / Giral", 3, ItemID.RAIDS_FISH2_COOKED),
	TIER_4("Brawk / Phluxia", 4, ItemID.RAIDS_FISH3_COOKED),
	TIER_5("Mycil / Kryket", 5, ItemID.RAIDS_FISH4_COOKED),
	TIER_6("Roqed / Murng", 6, ItemID.RAIDS_FISH5_COOKED),
	TIER_7("Kyren / Psykk", 7, ItemID.RAIDS_FISH6_COOKED);

	private final String names;
	private final int tier;
	private final int iconItemId;

	Food(String names, int tier, int iconItemId)
	{
		this.names = names;
		this.tier = tier;
		this.iconItemId = iconItemId;
	}

	public String getDisplayName()
	{
		return names + " (T" + tier + ")";
	}

	/**
	 * Points per item: 90 for the best tier, 10 less per tier below (CoX Discord guide).
	 */
	public int points()
	{
		return 20 + 10 * tier;
	}
}
