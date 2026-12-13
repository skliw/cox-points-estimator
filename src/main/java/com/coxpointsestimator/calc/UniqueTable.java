package com.coxpointsestimator.calc;

import com.coxpointsestimator.model.RaidMode;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

/**
 * Unique weights after the 12 August 2026 update (OSRS Wiki, Ancient chest).
 * Normal mode totals 60, Challenge Mode 56 (prayer scrolls 12 instead of 14).
 */
@Getter
public enum UniqueTable
{
	DEXTEROUS("Dexterous prayer scroll", "Dex scroll", 14, 12, ItemID.RAIDS_PRAYERSCROLL),
	ARCANE("Arcane prayer scroll", "Arcane scroll", 14, 12, ItemID.RAIDS_PRAYERSCROLL_AUGURY),
	BUCKLER("Twisted buckler", "Buckler", 4, 4, ItemID.TWISTED_BUCKLER),
	DHCB("Dragon hunter crossbow", "DHCB", 4, 4, ItemID.DRAGONHUNTER_XBOW),
	BULWARK("Dinh's bulwark", "Bulwark", 3, 3, ItemID.DINHS_BULWARK),
	ANC_HAT("Ancestral hat", "Anc. hat", 4, 4, ItemID.ANCESTRAL_HAT),
	ANC_TOP("Ancestral robe top", "Anc. top", 4, 4, ItemID.ANCESTRAL_ROBE_TOP),
	ANC_BOTTOM("Ancestral robe bottom", "Anc. bottom", 4, 4, ItemID.ANCESTRAL_ROBE_BOTTOM),
	CLAWS("Dragon claws", "Claws", 3, 3, ItemID.DRAGON_CLAWS),
	MAUL("Elder maul", "Elder maul", 2, 2, ItemID.ELDER_MAUL),
	KODAI("Kodai insignia", "Kodai", 2, 2, ItemID.KODAI_INSIGNIA),
	TBOW("Twisted bow", "Twisted bow", 2, 2, ItemID.TWISTED_BOW);

	private final String displayName;
	private final String shortName;
	private final int normalWeight;
	private final int cmWeight;
	private final int iconItemId;

	UniqueTable(String displayName, String shortName, int normalWeight, int cmWeight, int iconItemId)
	{
		this.displayName = displayName;
		this.shortName = shortName;
		this.normalWeight = normalWeight;
		this.cmWeight = cmWeight;
		this.iconItemId = iconItemId;
	}

	public int weight(RaidMode mode)
	{
		return mode == RaidMode.CHALLENGE ? cmWeight : normalWeight;
	}

	public static int totalWeight(RaidMode mode)
	{
		int t = 0;
		for (UniqueTable u : values())
		{
			t += u.weight(mode);
		}
		return t;
	}
}
