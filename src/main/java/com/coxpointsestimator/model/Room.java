package com.coxpointsestimator.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

@Getter
public enum Room
{
	// Declared in Challenge Mode order so the room picker matches the CM layout.
	TEKTON("Tekton", Category.COMBAT, ItemID.TEKTONPET, "tekton"),
	CRABS("Jewelled Crabs", Category.PUZZLE, ItemID.UNCUT_DIAMOND, "crabs"),
	ICE_DEMON("Ice Demon", Category.PUZZLE, ItemID.RAIDS_WOOD, "ice_demon"),
	SHAMANS("Lizardman Shamans", Category.COMBAT, ItemID.LIZARDMAN_FANG, "shamans"),
	VANGUARDS("Vanguards", Category.COMBAT, ItemID.VANGUARDPET, "vanguards"),
	THIEVING("Thieving", Category.PUZZLE, ItemID.RAIDS_THIEVINGCHEST_GRUBS, "thieving"),
	VESPULA("Vespula", Category.COMBAT, ItemID.VESPULAPET, "vespula"),
	TIGHTROPE("Tightrope", Category.PUZZLE, ItemID.RAIDS_TIGHTROPE_KEYSTONE, "tightrope"),
	GUARDIANS("Guardians", Category.COMBAT, ItemID.DRAGON_PICKAXE, "guardians"),
	VASA("Vasa Nistirio", Category.COMBAT, ItemID.VASAPET, "vasa"),
	MYSTICS("Skeletal Mystics", Category.COMBAT, ItemID.SKELETAL_VISAGE, "mystics"),
	MUTTADILES("Muttadiles", Category.COMBAT, ItemID.DOGADILEPET, "muttadiles");

	public static final int OLM_ICON = ItemID.OLMPET;
	public static final String OLM_MONSTER_ICON = "olm";

	/**
	 * The fixed full layout used by Challenge Mode and normal full-layout raids.
	 */
	public static final List<Room> FULL_LAYOUT = Collections.unmodifiableList(Arrays.asList(
		TEKTON, CRABS, ICE_DEMON, SHAMANS,
		VANGUARDS, THIEVING, VESPULA, TIGHTROPE,
		GUARDIANS, VASA, MYSTICS, MUTTADILES));

	public enum Category
	{
		COMBAT, PUZZLE
	}

	private final String displayName;
	private final Category category;
	private final int iconItemId;
	/** Monster image under resources/.../rooms. */
	private final String monsterIcon;

	Room(String displayName, Category category, int iconItemId, String monsterIcon)
	{
		this.displayName = displayName;
		this.category = category;
		this.iconItemId = iconItemId;
		this.monsterIcon = monsterIcon;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
