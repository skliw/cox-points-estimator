package com.coxpointsestimator.calc;

import com.coxpointsestimator.model.RaidMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Unique roll maths (OSRS Wiki, Ancient chest): 1% per 8,676 team points, each roll covers up to
 * 570,000 points (65.7%), leftover points roll again, up to six rolls. The recipient is weighted by
 * personal points.
 */
public final class UniqueCalculator
{
	public static final int POINTS_PER_PERCENT = 8_676;
	public static final int POINTS_PER_ROLL = 570_000;
	public static final int MAX_ROLLS = 6;
	public static final int COMMON_LOOT_CAP = 131_071;
	static final double PET_PER_UNIQUE = 1 / 53.0;
	static final double DUST = 1 / 400.0;
	static final double KIT = 1 / 75.0;

	private UniqueCalculator()
	{
	}

	public static List<Double> rollChances(int teamPoints)
	{
		List<Double> rolls = new ArrayList<>();
		long remaining = Math.min((long) Math.max(0, teamPoints), (long) POINTS_PER_ROLL * MAX_ROLLS);
		while (remaining > 0 && rolls.size() < MAX_ROLLS)
		{
			long chunk = Math.min(remaining, POINTS_PER_ROLL);
			rolls.add(chunk / (POINTS_PER_PERCENT * 100.0));
			remaining -= chunk;
		}
		return rolls;
	}

	public static UniqueResult calculate(int teamPoints, int personalPoints, RaidMode mode, boolean cmTertiaries)
	{
		List<Double> rolls = rollChances(teamPoints);
		double share = teamPoints <= 0 ? 0 : Math.min(1.0, personalPoints / (double) teamPoints);

		double teamExpected = 0;
		double noneTeam = 1;
		double nonePersonal = 1;
		for (double p : rolls)
		{
			teamExpected += p;
			noneTeam *= 1 - p;
			nonePersonal *= 1 - p * share;
		}

		int total = UniqueTable.totalWeight(mode);
		Map<UniqueTable, Double> items = new EnumMap<>(UniqueTable.class);
		Map<UniqueTable, Double> teamItems = new EnumMap<>(UniqueTable.class);
		for (UniqueTable u : UniqueTable.values())
		{
			double frac = u.weight(mode) / (double) total;
			double none = 1;
			for (double p : rolls)
			{
				none *= 1 - p * share * frac;
			}
			items.put(u, 1 - none);
			double noneTeamItem = 1;
			for (double p : rolls)
			{
				noneTeamItem *= 1 - p * frac;
			}
			teamItems.put(u, 1 - noneTeamItem);
		}

		double personalExpected = teamExpected * share;
		return new UniqueResult(
			Collections.unmodifiableList(rolls),
			distribution(rolls),
			1 - noneTeam,
			teamExpected,
			share,
			1 - nonePersonal,
			personalExpected,
			items,
			teamItems,
			personalExpected * PET_PER_UNIQUE,
			cmTertiaries ? DUST : 0,
			cmTertiaries ? KIT : 0,
			personalPoints > COMMON_LOOT_CAP);
	}

	static List<Double> distribution(List<Double> rolls)
	{
		double[] d = {1.0};
		for (double p : rolls)
		{
			double[] next = new double[d.length + 1];
			for (int i = 0; i < d.length; i++)
			{
				next[i] += d[i] * (1 - p);
				next[i + 1] += d[i] * p;
			}
			d = next;
		}
		List<Double> out = new ArrayList<>();
		for (double v : d)
		{
			out.add(v);
		}
		return Collections.unmodifiableList(out);
	}
}
