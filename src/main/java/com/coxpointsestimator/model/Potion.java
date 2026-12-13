package com.coxpointsestimator.model;

import lombok.Getter;
import net.runelite.api.gameval.ItemID;

@Getter
public enum Potion
{
	OVERLOAD("Overload (+)", 600, ItemID.RAIDS_VIAL_OVERLOAD_STRONG_4),
	COMBAT("Elder / Twisted / Kodai", 0, ItemID.RAIDS_VIAL_ELDER_STRONG_4),
	XERICS_AID("Xeric's aid", 0, ItemID.RAIDS_VIAL_XERICAID_STRONG_4),
	REVITALISATION("Revitalisation", 0, ItemID.RAIDS_VIAL_REVITALISATION_STRONG_4),
	PRAYER_ENHANCE("Prayer enhance", 0, ItemID.RAIDS_VIAL_PRAYER_STRONG_4);

	private final String displayName;
	/** Fixed points per sip, or 0 to use the general potion estimate. */
	private final int pointsPerSip;
	private final int iconItemId;

	Potion(String displayName, int pointsPerSip, int iconItemId)
	{
		this.displayName = displayName;
		this.pointsPerSip = pointsPerSip;
		this.iconItemId = iconItemId;
	}
}
