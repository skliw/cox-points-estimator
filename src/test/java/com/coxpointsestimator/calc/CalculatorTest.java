package com.coxpointsestimator.calc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.coxpointsestimator.model.Food;
import com.coxpointsestimator.model.Potion;
import com.coxpointsestimator.model.RaidInputs;
import com.coxpointsestimator.model.RaidMode;
import com.coxpointsestimator.model.Room;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class CalculatorTest
{
	@Test
	public void uniqueRollsMatchWikiExample()
	{
		List<Double> rolls = UniqueCalculator.rollChances(855_000);
		assertEquals(2, rolls.size());
		assertEquals(0.657, rolls.get(0), 0.0005);
		assertEquals(0.3285, rolls.get(1), 0.0005);
	}

	@Test
	public void uniqueRollsCapAtSix()
	{
		assertEquals(6, UniqueCalculator.rollChances(10_000_000).size());
	}

	@Test
	public void personalChanceUsesShare()
	{
		UniqueResult r = UniqueCalculator.calculate(100_000, 25_000, RaidMode.NORMAL, false);
		assertEquals(0.25, r.getPersonalShare(), 1e-9);
		assertEquals(100_000 / 867_600.0 * 0.25, r.getPersonalExpected(), 1e-9);
		double tbow = r.getPersonalItemChances().get(UniqueTable.TBOW);
		assertEquals(100_000 / 867_600.0 * 0.25 * 2 / 60, tbow, 1e-9);
	}

	@Test
	public void uniqueTableTotals()
	{
		assertEquals(60, UniqueTable.totalWeight(RaidMode.NORMAL));
		assertEquals(56, UniqueTable.totalWeight(RaidMode.CHALLENGE));
	}

	@Test
	public void soloOlm()
	{
		assertEquals(18_260, PointsCalculator.olmPoints(1));
		assertEquals(3, PointsCalculator.olmPhases(1));
	}

	@Test
	public void soloRoomsUseObservedValues()
	{
		assertEquals(1_362, PointsCalculator.combatRoomPoints(Room.TEKTON, 1));
		assertEquals(4_055, PointsCalculator.combatRoomPoints(Room.GUARDIANS, 2));
		assertTrue(PointsCalculator.combatRoomPoints(Room.TEKTON, 5) > PointsCalculator.combatRoomPoints(Room.TEKTON, 2));
	}

	@Test
	public void grubsAndKindling()
	{
		assertEquals(30, PointsCalculator.grubsToFinish(1));
		assertEquals(40, PointsCalculator.grubsForMaxPoints(PointsCalculator.thievingMaxPoints(99)));
		assertEquals(80, PointsCalculator.grubsToFinish(5));
		assertEquals(12_300, PointsCalculator.thievingMaxPoints(495));
		assertEquals(107, PointsCalculator.grubsForMaxPoints(12_300));
		assertEquals(54, PointsCalculator.kindlingToFree(1, 28));
		assertEquals(140, PointsCalculator.kindlingToFree(5, 28));
		assertEquals(2_800, PointsCalculator.kindlingToFree(100, 28));
		assertEquals(56, PointsCalculator.kindlingToFree(2, 28));
	}

	@Test
	public void potionCap()
	{
		RaidInputs in = new RaidInputs();
		in.getSips().put(Potion.OVERLOAD, 12); // solo: 5 full, 5 half, 2 nothing
		assertEquals(5 * 600 + 5 * 300, PointsCalculator.potionPoints(in, 5));
	}

	@Test
	public void foodCap()
	{
		RaidInputs in = new RaidInputs();
		in.getFood().put(Food.TIER_7, 50); // solo: 20 full, 20 tapering (worth 10), 10 nothing
		assertEquals(30 * 90, PointsCalculator.foodPoints(in, 20));
		assertEquals(30, Food.TIER_1.points());
	}

	@Test
	public void challengeModeLayoutAndBonus()
	{
		RaidInputs in = new RaidInputs();
		in.setMode(RaidMode.CHALLENGE);
		in.setParticipants(3);
		in.setRooms(Arrays.asList(Room.TEKTON));
		Estimate e = PointsCalculator.calculate(in);
		// 12 rooms + Olm + potions + food + time bonus
		assertEquals(16, e.getRows().size());
		Estimate.Row bonus = e.getRows().get(e.getRows().size() - 1);
		assertEquals(15_000, bonus.getPoints());
	}

	@Test
	public void altsShareOfPoints()
	{
		RaidInputs in = new RaidInputs();
		in.setParticipants(2);
		in.setAlts(2);
		Estimate e = PointsCalculator.calculate(in);
		assertEquals(4, in.getScale());
		assertEquals(e.getTeamPoints() / 2, e.getPersonalPoints());
	}

	@Test
	public void fullLayoutIsFixedWithoutCmBonus()
	{
		RaidInputs in = new RaidInputs();
		in.setMode(RaidMode.NORMAL_FULL);
		Estimate e = PointsCalculator.calculate(in);
		// 12 rooms + Olm + potions + food, no time bonus
		assertEquals(15, e.getRows().size());
		assertEquals(1_362, e.getRows().get(0).getPoints());
	}

	@Test
	public void altsAddTheirThievingLevel()
	{
		RaidInputs in = new RaidInputs();
		in.setParticipants(5);
		in.setAlts(5);
		in.setRooms(Arrays.asList(Room.THIEVING));
		Estimate e = PointsCalculator.calculate(in);
		// 5 x 99 + 5 x 1 = 500 total -> floor(500 / 6) x 150 = 12,450
		assertEquals(12_450, e.getThievingMaxPoints());
		assertEquals(160, e.getGrubsToFinish());
	}

	@Test
	public void shamanAndMysticCountsMatchWikiTables()
	{
		int[] shamans = {2, 2, 2, 2, 3, 3, 3, 3, 3, 4, 4, 4, 4, 4, 5, 5, 5};
		for (int n = 1; n <= shamans.length; n++)
		{
			assertEquals("shamans at " + n, shamans[n - 1], PointsCalculator.shamanCount(n));
		}
		int[] mystics = {3, 3, 4, 4, 4, 5, 5, 5, 6, 6, 6, 7, 7, 7, 8, 8, 8, 9, 9, 9, 10, 10, 10, 11, 11, 11, 12, 12, 12};
		for (int n = 1; n <= mystics.length; n++)
		{
			assertEquals("mystics at " + n, mystics[n - 1], PointsCalculator.mysticCount(n));
		}
		assertEquals(12, PointsCalculator.mysticCount(100));
		assertEquals(5, PointsCalculator.shamanCount(100));
	}

	@Test
	public void ropeSkipScalesTightropePoints()
	{
		RaidInputs in = new RaidInputs();
		in.setRooms(Arrays.asList(Room.TIGHTROPE));
		int full = PointsCalculator.calculate(in).getRows().get(0).getPoints();
		in.setRopeSkip(com.coxpointsestimator.model.RopeSkip.RANGERS);
		assertEquals(Math.round(full * 0.5), PointsCalculator.calculate(in).getRows().get(0).getPoints(), 1);
		in.setRopeSkip(com.coxpointsestimator.model.RopeSkip.BOTH);
		assertEquals(0, PointsCalculator.calculate(in).getRows().get(0).getPoints());
		in.setMode(RaidMode.CHALLENGE);
		Estimate cm = PointsCalculator.calculate(in);
		assertEquals(0, cm.getRows().stream().filter(r -> r.getName().equals(Room.TIGHTROPE.getDisplayName())).findFirst().get().getPoints());
	}

	@Test
	public void addedScaleRaisesMonstersButNotGrubsOrKindling()
	{
		RaidInputs plain = new RaidInputs();
		plain.setParticipants(3);
		plain.setRooms(Arrays.asList(Room.TEKTON, Room.THIEVING, Room.ICE_DEMON));
		RaidInputs scaled = new RaidInputs();
		scaled.setParticipants(3);
		scaled.setAddedScale(12);
		scaled.setRooms(plain.getRooms());
		assertEquals(3, scaled.getAccounts());
		assertEquals(15, scaled.getScale());
		Estimate a = PointsCalculator.calculate(plain);
		Estimate b = PointsCalculator.calculate(scaled);
		assertEquals(48, b.getGrubsToFinish());
		assertEquals(84, b.getKindlingToFree());
		assertEquals(a.getGrubsToFinish(), b.getGrubsToFinish());
		assertEquals(a.getKindlingToFree(), b.getKindlingToFree());
		assertEquals(a.getThievingMaxPoints(), b.getThievingMaxPoints());
		assertTrue(b.getRows().get(0).getPoints() > a.getRows().get(0).getPoints());
		scaled.setAddedScale(100);
		assertEquals(100, scaled.getScale());
	}
}
