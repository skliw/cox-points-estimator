package com.coxpointsestimator.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * Everything the user entered in the side panel, plus the fixed model constants.
 */
@Data
public class RaidInputs
{
	private RaidMode mode = RaidMode.NORMAL;
	private int participants = 1;
	private int alts = 0;
	private boolean cmInTime = true;
	private RopeSkip ropeSkip = RopeSkip.NONE;
	private List<Room> rooms = new ArrayList<>();
	private int avgThievingLevel = 99;
	private int altThievingLevel = 1;
	private Map<Potion, Integer> sips = new EnumMap<>(Potion.class);
	private Map<Food, Integer> food = new EnumMap<>(Food.class);

	// Model constants (see README for sources)
	private int cmCombatPercent = 150;
	private int otherPotionPointsPerSip = 150;
	private int kindlingPerPerson = 28;

	/** The game caps a raid at 100 accounts (participants + alts). */
	public static final int MAX_RAID_SIZE = 100;

	public int getScale()
	{
		return Math.max(1, Math.min(MAX_RAID_SIZE, participants + alts));
	}

	/**
	 * Rooms used for the estimate: the fixed full layout for full-layout and Challenge Mode raids,
	 * otherwise the rooms the user picked.
	 */
	public List<Room> getEffectiveRooms()
	{
		return mode.isFixedLayout() ? Room.FULL_LAYOUT : rooms;
	}

	public int getSips(Potion potion)
	{
		return Math.max(0, sips.getOrDefault(potion, 0));
	}

	public int getFood(Food f)
	{
		return Math.max(0, food.getOrDefault(f, 0));
	}
}
