package com.coxpointsestimator.calc;

import com.coxpointsestimator.model.Food;
import com.coxpointsestimator.model.Potion;
import com.coxpointsestimator.model.RaidInputs;
import com.coxpointsestimator.model.RaidMode;
import com.coxpointsestimator.model.Room;
import com.coxpointsestimator.model.RopeSkip;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure points model.
 *
 * Combat room, Olm, Tightrope and Ice Demon curves are ported from CoX Assistant
 * (https://github.com/caasssh/cox-assistant, BSD-2-Clause, RaidMath.java), which calibrated them
 * against observed scale 1 and 2 raids and extrapolates larger scales from NPC hitpoint scaling.
 * Thieving, food, potion and unique rules come from the OSRS Wiki.
 */
public final class PointsCalculator
{
	static final int POINTS_PER_HP_NUM = 415;
	static final int POINTS_PER_HP_DEN = 100;
	static final int CRABS_POINTS = 1_600;
	static final int ICE_DEMON_KINDLING_POINTS = 6_760;
	static final int KINDLING_FOR_MAX_POINTS = 182;
	static final int SOLO_KINDLING_TO_FREE = 54;
	static final int POINTS_PER_GRUB = 115;
	static final int CM_BONUS_PER_PLAYER = 5_000;

	private PointsCalculator()
	{
	}

	public static Estimate calculate(RaidInputs in)
	{
		int scale = in.getScale();
		int accounts = in.getAccounts();
		boolean cm = in.getMode() == RaidMode.CHALLENGE;
		double combatMult = cm ? in.getCmCombatPercent() / 100.0 : 1.0;

		List<Estimate.Row> rows = new ArrayList<>();
		// Every account in the raid adds its Thieving level, so low-level alts count too.
		int thievingMax = thievingMaxPoints(in.getAvgThievingLevel() * Math.max(1, in.getParticipants())
			+ in.getAltThievingLevel() * in.getAlts());

		for (Room room : in.getEffectiveRooms())
		{
			int points;
			String note = null;
			switch (room)
			{
				case THIEVING:
					points = thievingMax;
					note = grubsForMaxPoints(thievingMax) + " grubs";
					break;
				case ICE_DEMON:
					points = ICE_DEMON_KINDLING_POINTS + (int) Math.round(iceDemonKillPoints(scale) * combatMult);
					note = "incl. kindling";
					break;
				case TIGHTROPE:
					points = (int) Math.round(combatRoomPoints(room, scale) * combatMult * in.getRopeSkip().getPointsFraction());
					if (in.getRopeSkip() != RopeSkip.NONE)
					{
						note = in.getRopeSkip().getDisplayName().toLowerCase();
					}
					break;
				case CRABS:
					points = CRABS_POINTS;
					break;
				default:
					points = (int) Math.round(combatRoomPoints(room, scale) * combatMult);
			}
			rows.add(new Estimate.Row(room.getDisplayName(), points, note, room.getIconItemId(), room.getMonsterIcon()));
		}

		rows.add(new Estimate.Row("Great Olm", olmPoints(scale), (olmPhases(scale) + 1) + " phases (incl. head)", Room.OLM_ICON, Room.OLM_MONSTER_ICON));

		int sipCap = 5 * scale;
		rows.add(new Estimate.Row("Potions", potionPoints(in, sipCap), totalSips(in) + " sips",
			Potion.OVERLOAD.getIconItemId(), null));

		int foodCap = 20 * scale;
		rows.add(new Estimate.Row("Food", foodPoints(in, foodCap), totalFood(in) + " eaten",
			Food.TIER_7.getIconItemId(), null));

		if (cm && in.isCmInTime())
		{
			rows.add(new Estimate.Row("CM time bonus", CM_BONUS_PER_PLAYER * accounts, "5,000 per player", -1, null));
		}

		int team = 0;
		for (Estimate.Row r : rows)
		{
			team += r.getPoints();
		}

		// Alts are assumed to earn nothing; participants split the team points evenly.
		int personal = team / Math.max(1, in.getParticipants());

		UniqueResult uniques = UniqueCalculator.calculate(team, personal, in.getMode(), cm && in.isCmInTime());

		return new Estimate(rows, team, personal,
			grubsToFinish(accounts), grubsForMaxPoints(thievingMax), thievingMax,
			kindlingToFree(accounts, in.getKindlingPerPerson()), KINDLING_FOR_MAX_POINTS,
			sipCap, foodCap, uniques);
	}

	// ---- Puzzle helpers (OSRS Wiki) ----

	public static int thievingMaxPoints(int totalThievingLevel)
	{
		return Math.max(4_500, (Math.max(0, totalThievingLevel) / 6) * 150);
	}

	public static int grubsForMaxPoints(int maxPoints)
	{
		return (int) Math.ceil(maxPoints / (double) POINTS_PER_GRUB);
	}

	public static int grubsToFinish(int accounts)
	{
		// Accounts in the raid, not the scale set on the recruitment board.
		return accounts <= 1 ? 30 : 16 * accounts;
	}

	public static int kindlingToFree(int accounts, int perPerson)
	{
		// Braziers burn faster with more players in the raid (OSRS Wiki), so this keeps growing with accounts.
		// No exact team formula is published; guides suggest 25-30 kindling per person.
		return accounts <= 1 ? SOLO_KINDLING_TO_FREE : perPerson * accounts;
	}

	/** Lizardman shamans by raid scale at the start of the raid (OSRS Wiki Strategies table). */
	public static int shamanCount(int scale)
	{
		return Math.min(5, 2 + Math.max(1, scale) / 5);
	}

	/** Skeletal Mystics by raid scale at the start of the raid (OSRS Wiki Strategies table). */
	public static int mysticCount(int scale)
	{
		return scale <= 2 ? 3 : Math.min(12, 3 + scale / 3);
	}

	// ---- Consumables ----

	static int totalSips(RaidInputs in)
	{
		int t = 0;
		for (Potion p : Potion.values())
		{
			t += in.getSips(p);
		}
		return t;
	}

	static int totalFood(RaidInputs in)
	{
		int t = 0;
		for (Food f : Food.values())
		{
			t += in.getFood(f);
		}
		return t;
	}

	/**
	 * Shared cap: 5 sips x scale at full points, then 5 more at half. Each potion type fills the cap
	 * in proportion to how many of its sips were entered.
	 */
	static int potionPoints(RaidInputs in, int fullCap)
	{
		int total = totalSips(in);
		if (total == 0)
		{
			return 0;
		}
		double full = Math.min(total, fullCap);
		double half = Math.min(Math.max(0, total - fullCap), 5);
		double points = 0;
		for (Potion p : Potion.values())
		{
			double share = in.getSips(p) / (double) total;
			int per = p.getPointsPerSip() > 0 ? p.getPointsPerSip() : in.getOtherPotionPointsPerSip();
			points += share * (full + half * 0.5) * per;
		}
		return (int) Math.round(points);
	}

	/**
	 * Full points up to 20 x scale items; the next 20 give linearly less, down to 0 (CoX Discord guide).
	 * Heal other and thieving bats count towards the cap.
	 */
	static int foodPoints(RaidInputs in, int fullCap)
	{
		int total = totalFood(in);
		if (total == 0)
		{
			return 0;
		}
		double effective = Math.min(total, fullCap);
		int tail = Math.min(Math.max(0, total - fullCap), FOOD_TAIL);
		for (int k = 0; k < tail; k++)
		{
			effective += (FOOD_TAIL - k - 0.5) / FOOD_TAIL;
		}
		double points = 0;
		for (Food f : Food.values())
		{
			points += in.getFood(f) / (double) total * effective * f.points();
		}
		return (int) Math.round(points);
	}

	static final int FOOD_TAIL = 20;

	// ---- Combat model (ported from CoX Assistant) ----

	public static int olmPhases(int scale)
	{
		return Math.min(9, 3 + scale / 8);
	}

	public static int olmPoints(int scale)
	{
		int phases = olmPhases(scale);
		int capped = Math.min(scale, 51);
		int hpUnit = capped + 1 - ((phases - 3) * 3);
		return 1_660 * hpUnit + 2_490 * hpUnit * phases;
	}

	static int iceDemonKillPoints(int scale)
	{
		return (int) Math.round(interpolate(new int[]{1, 580, 8, 2_825}, scale));
	}

	public static int combatRoomPoints(Room room, int scale)
	{
		switch (room)
		{
			case MUTTADILES:
				return boss(scale, 2_271, 4_205, new int[]{1, 1_550, 3, 3_100, 5, 4_650, 40, 32_550, 51, 41_463, 80, 64_800, 100, 83_700});
			case TEKTON:
				return boss(scale, 1_362, 2_467, new int[]{1, 1_100, 3, 2_200, 5, 3_300, 40, 23_100, 51, 29_447, 80, 46_200, 100, 59_670});
			case VASA:
				return boss(scale, 2_282, 3_498, new int[]{1, 1_200, 3, 2_400, 5, 3_600, 40, 25_200, 51, 32_130, 80, 50_400, 100, 65_100});
			case VESPULA:
				return boss(scale, 1_948, 3_383, new int[]{1, 1_000, 3, 2_000, 5, 3_000, 40, 21_000, 51, 26_775, 80, 42_000, 100, 54_250});
			case VANGUARDS:
				return boss(scale, 2_497, 5_410, new int[]{1, 1_350, 3, 2_700, 5, 4_050, 40, 28_350, 51, 36_146, 80, 56_700, 100, 73_200});
			case GUARDIANS:
				return calibrated(scale, kill(201 * (scale / 2 + 1), 2), kill(201 * 2, 2), 2_083, 4_055);
			case MYSTICS:
				return calibrated(scale, kill(160 * (scale / 2 + 1), Math.min(12, 3 + scale / 3)), kill(160 * 2, 3), 2_049, 4_041);
			case SHAMANS:
				return calibrated(scale, kill(190 * (scale / 2 + 1), scale >= 9 ? 5 : 3), kill(190 * 2, 3), 1_590, 3_051);
			case TIGHTROPE:
				int count = scale >= 15 ? 8 : scale >= 8 ? 7 : 6;
				return calibrated(scale, kill(60 * (scale + 2), count), kill(60 * 4, 6), 4_043, 5_115);
			default:
				return 0;
		}
	}

	private static int boss(int scale, int observed1, int observed2, int[] damageAnchors)
	{
		int est = (int) Math.round(interpolate(damageAnchors, scale) * POINTS_PER_HP_NUM / POINTS_PER_HP_DEN);
		int est2 = (int) Math.round(interpolate(damageAnchors, 2) * POINTS_PER_HP_NUM / POINTS_PER_HP_DEN);
		return calibrated(scale, est, est2, observed1, observed2);
	}

	private static int kill(int hitpoints, int count)
	{
		return hitpoints * count * POINTS_PER_HP_NUM / POINTS_PER_HP_DEN;
	}

	private static int calibrated(int scale, int estimate, int estimateAtTwo, int observed1, int observed2)
	{
		if (scale <= 1)
		{
			return observed1;
		}
		return Math.round(estimate * observed2 / (float) estimateAtTwo);
	}

	/**
	 * Linear interpolation over (scale, value) pairs, extrapolating from the nearest segment.
	 */
	static double interpolate(int[] pairs, int scale)
	{
		int n = pairs.length / 2;
		for (int i = 0; i < n; i++)
		{
			if (pairs[2 * i] == scale)
			{
				return pairs[2 * i + 1];
			}
		}
		int upper = n - 1;
		for (int i = 0; i < n; i++)
		{
			if (pairs[2 * i] > scale)
			{
				upper = i;
				break;
			}
		}
		upper = Math.max(1, upper);
		int lower = upper - 1;
		double x0 = pairs[2 * lower], y0 = pairs[2 * lower + 1];
		double x1 = pairs[2 * upper], y1 = pairs[2 * upper + 1];
		return y0 + (y1 - y0) * ((scale - x0) / (x1 - x0));
	}
}
