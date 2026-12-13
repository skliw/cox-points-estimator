package com.coxpointsestimator;

import com.coxpointsestimator.model.Room;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.InstanceTemplates;
import net.runelite.api.gameval.VarbitID;

/**
 * Reads the rooms of the current Chambers of Xeric raid from the loaded instance.
 * Must be called on the client thread.
 *
 * Every 8x8 chunk of the instance is copied from a source chunk of a room template.
 * A room appearing twice copies the same source chunk twice, so the number of copies of a
 * room is the highest number of scene chunks sharing one source chunk (rotation ignored).
 */
final class RaidLayoutReader
{
	private RaidLayoutReader()
	{
	}

	static boolean inRaid(Client client)
	{
		return client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == 1;
	}

	/** Detected rooms in Challenge Mode order, or null when not inside the Chambers. */
	static List<Room> read(Client client)
	{
		if (!inRaid(client))
		{
			return null;
		}
		int[][][] chunks = client.getInstanceTemplateChunks();
		if (chunks == null)
		{
			return null;
		}

		// room -> (source chunk key -> count of scene chunks copying it)
		Map<Room, Map<Integer, Integer>> counts = new EnumMap<>(Room.class);
		for (int[][] plane : chunks)
		{
			for (int[] column : plane)
			{
				for (int data : column)
				{
					if (data == -1)
					{
						continue;
					}
					Room room = toRoom(InstanceTemplates.findMatch(data));
					if (room == null)
					{
						continue;
					}
					int key = data >> 3; // drop rotation bits
					counts.computeIfAbsent(room, r -> new HashMap<>()).merge(key, 1, Integer::sum);
				}
			}
		}

		List<Room> rooms = new ArrayList<>();
		for (Room room : Room.values())
		{
			Map<Integer, Integer> byChunk = counts.get(room);
			if (byChunk == null)
			{
				continue;
			}
			int copies = byChunk.values().stream().mapToInt(Integer::intValue).max().orElse(0);
			for (int i = 0; i < copies; i++)
			{
				rooms.add(room);
			}
		}
		return rooms;
	}

	private static Room toRoom(InstanceTemplates template)
	{
		if (template == null)
		{
			return null;
		}
		switch (template)
		{
			case RAIDS_TEKTON:
				return Room.TEKTON;
			case RAIDS_CRABS:
				return Room.CRABS;
			case RAIDS_ICE_DEMON:
				return Room.ICE_DEMON;
			case RAIDS_SHAMANS:
				return Room.SHAMANS;
			case RAIDS_VANGUARDS:
				return Room.VANGUARDS;
			case RAIDS_THIEVING:
				return Room.THIEVING;
			case RAIDS_VESPULA:
				return Room.VESPULA;
			case RAIDS_TIGHTROPE:
				return Room.TIGHTROPE;
			case RAIDS_GUARDIANS:
				return Room.GUARDIANS;
			case RAIDS_VASA:
				return Room.VASA;
			case RAIDS_MYSTICS:
				return Room.MYSTICS;
			case RAIDS_MUTTADILES:
				return Room.MUTTADILES;
			default:
				return null;
		}
	}
}
