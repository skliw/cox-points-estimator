package com.coxpointsestimator.ui;

import com.coxpointsestimator.CoxPointsEstimatorPlugin;
import com.coxpointsestimator.calc.Estimate;
import com.coxpointsestimator.calc.PointsCalculator;
import com.coxpointsestimator.calc.UniqueResult;
import com.coxpointsestimator.calc.UniqueTable;
import com.coxpointsestimator.model.Food;
import com.coxpointsestimator.model.Potion;
import com.coxpointsestimator.model.RaidInputs;
import com.coxpointsestimator.model.RaidMode;
import com.coxpointsestimator.model.Room;
import com.coxpointsestimator.model.RopeSkip;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.ImageUtil;

public class EstimatorPanel extends PluginPanel
{
	private static final String STATE_PREFIX = "state_";
	private static final NumberFormat INT = NumberFormat.getIntegerInstance(Locale.US);
	private static final Color MUTED = ColorScheme.LIGHT_GRAY_COLOR;
	private static final Color CARD = ColorScheme.DARKER_GRAY_COLOR;
	private static final Color ROW_ALT = ColorScheme.DARK_GRAY_COLOR;
	private static final Color PURPLE = new Color(0xC07CF2);

	private final ConfigManager configManager;
	private final ItemManager itemManager;
	private final SpriteManager spriteManager;

	// Raid size
	private final JSpinner participants = spinner(1, 1, 100);
	private final JSpinner alts = spinner(0, 0, 100);
	private final JSpinner addedScale = spinner(0, 0, 99);
	private final JLabel scaleLabel = new JLabel();

	// Layout
	private final JComboBox<RaidMode> modeBox = new JComboBox<>(RaidMode.values());
	private final JCheckBox cmInTime = new JCheckBox("Finished within CM time");
	private final JComboBox<RopeSkip> ropeSkip = new JComboBox<>(RopeSkip.values());
	private final JPanel palette = new JPanel(new GridLayout(0, 5, 4, 4));
	private final JPanel roomList = new JPanel();
	private final JButton clearRooms = new JButton("Clear layout");
	private final JButton loadFromRaid = new JButton("Load layout from raid");
	private final JLabel loadStatus = new JLabel();
	private final Consumer<Consumer<List<Room>>> layoutLoader;
	private static final String ROOM_INDEX = "roomIndex";
	private static final String CARD_KEY = "card";
	private static final javax.swing.border.Border CARD_BORDER = new EmptyBorder(3, 4, 3, 6);
	private final List<Room> rooms = new ArrayList<>();
	private final JPanel puzzleHelpers = new JPanel();

	// Consumables
	private final Map<Potion, JSpinner> sipSpinners = new EnumMap<>(Potion.class);
	private final Map<Food, JSpinner> foodSpinners = new EnumMap<>(Food.class);
	private final JLabel potionCap = new JLabel();
	private final JLabel foodCap = new JLabel();

	// Estimate
	private final JPanel results = new JPanel();

	private final Map<String, BufferedImage> monsterImages = new HashMap<>();

	private boolean loading;

	public EstimatorPanel(ConfigManager configManager, ItemManager itemManager, SpriteManager spriteManager, Consumer<Consumer<List<Room>>> layoutLoader)
	{
		this.configManager = configManager;
		this.itemManager = itemManager;
		this.spriteManager = spriteManager;
		this.layoutLoader = layoutLoader;

		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(8, 8, 8, 8));
		JPanel content = vbox();

		JLabel title = new JLabel("CoX Points Estimator");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);
		content.add(left(title));

		// 1. Raid size
		JPanel raid = section(content, "Raid size");
		raid.add(row("Participants", participants));
		raid.add(row("Alts", alts));
		JComponent addedScaleRow = row("Added scale", addedScale);
		addedScaleRow.setToolTipText(html("Extra scale set on the recruitment board, without extra accounts.<br>Raises monster HP and spawns, but not grubs or kindling."));
		raid.add(addedScaleRow);
		scaleLabel.setForeground(Color.WHITE);
		raid.add(row("Total scale", scaleLabel));

		// 2. Layout
		JPanel layout = section(content, "Layout");
		layout.add(fill(modeBox));
		cmInTime.setOpaque(false);
		layout.add(left(cmInTime));
		palette.setOpaque(false);
		for (Room room : Room.values())
		{
			JButton b = new JButton();
			b.setToolTipText("Add " + room.getDisplayName());
			b.setMargin(new Insets(0, 0, 0, 0));
			b.setPreferredSize(new Dimension(34, 34));
			b.setFocusPainted(false);
			if (room.getMonsterIcon() != null)
			{
				b.setIcon(new ImageIcon(monsterImage(room.getMonsterIcon())));
			}
			else
			{
				icon(b, room.getIconItemId());
			}
			b.addActionListener(e ->
			{
				rooms.add(room);
				changed();
			});
			palette.add(b);
		}
		layout.add(Box.createVerticalStrut(8));
		layout.add(left(palette));
		layout.add(Box.createVerticalStrut(8));
		roomList.setLayout(new BoxLayout(roomList, BoxLayout.Y_AXIS));
		roomList.setOpaque(false);
		layout.add(left(roomList));
		clearRooms.addActionListener(e ->
		{
			rooms.clear();
			changed();
		});
		layout.add(fill(clearRooms));
		loadFromRaid.setToolTipText("Read the rooms of the raid you are currently in");
		loadFromRaid.addActionListener(e -> layoutLoader.accept(found -> SwingUtilities.invokeLater(() -> applyRaidLayout(found))));
		layout.add(fill(loadFromRaid));
		layout.add(left(styleNote(loadStatus)));
		puzzleHelpers.setLayout(new BoxLayout(puzzleHelpers, BoxLayout.Y_AXIS));
		puzzleHelpers.setOpaque(false);
		layout.add(left(puzzleHelpers));

		// 3. Potions + food
		JPanel consumables = section(content, "Potions + Food");
		consumables.add(subheading("Sips (team total)"));
		for (Potion p : Potion.values())
		{
			JSpinner s = spinner(0, 0, 9999);
			sipSpinners.put(p, s);
			consumables.add(iconRow(p.getIconItemId(), p.getDisplayName(), s));
		}
		consumables.add(left(styleNote(potionCap)));
		consumables.add(subheading("Food eaten (team total)"));
		for (Food f : Food.values())
		{
			JSpinner s = spinner(0, 0, 9999);
			foodSpinners.put(f, s);
			consumables.add(iconRow(f.getIconItemId(), f.getDisplayName(), s));
		}
		consumables.add(left(styleNote(foodCap)));

		// 4. Estimate
		JPanel estimate = section(content, "Estimate");
		results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
		results.setOpaque(false);
		estimate.add(left(results));

		add(content, BorderLayout.NORTH);

		load();
		updateSizeLimits();
		modeBox.addActionListener(e -> changed());
		cmInTime.addActionListener(e -> changed());
		ropeSkip.addActionListener(e -> changed());
		participants.addChangeListener(e ->
		{
			updateSizeLimits();
			changed();
		});
		addedScale.addChangeListener(e ->
		{
			updateSizeLimits();
			changed();
		});
		alts.addChangeListener(e ->
		{
			updateSizeLimits();
			changed();
		});
		sipSpinners.values().forEach(s -> s.addChangeListener(e -> changed()));
		foodSpinners.values().forEach(s -> s.addChangeListener(e -> changed()));
		recalculate();
	}

	private void applyRaidLayout(List<Room> found)
	{
		if (found == null)
		{
			loadStatus.setText(html("Enter the Chambers of Xeric first."));
			return;
		}
		if (found.isEmpty())
		{
			loadStatus.setText(html("No rooms loaded yet. Try again from the starting room."));
			return;
		}
		loading = true;
		modeBox.setSelectedItem(RaidMode.NORMAL);
		loading = false;
		rooms.clear();
		rooms.addAll(found);
		loadStatus.setText(html("Loaded " + found.size() + " rooms. Rooms that aren't loaded yet are missed; press again later in the raid if any are missing."));
		changed();
	}

	/** Keeps participants + alts + added scale within the raid cap of 100. */
	private void updateSizeLimits()
	{
		int p = (Integer) participants.getValue();
		int a = Math.min((Integer) alts.getValue(), RaidInputs.MAX_RAID_SIZE - p);
		int extra = Math.min((Integer) addedScale.getValue(), RaidInputs.MAX_RAID_SIZE - p - a);
		alts.setValue(a);
		addedScale.setValue(extra);
		((SpinnerNumberModel) participants.getModel()).setMaximum(RaidInputs.MAX_RAID_SIZE - a - extra);
		((SpinnerNumberModel) alts.getModel()).setMaximum(RaidInputs.MAX_RAID_SIZE - p - extra);
		((SpinnerNumberModel) addedScale.getModel()).setMaximum(RaidInputs.MAX_RAID_SIZE - p - a);
	}

	private void changed()
	{
		if (loading)
		{
			return;
		}
		save();
		recalculate();
	}

	private void recalculate()
	{
		RaidInputs in = readInputs();
		RaidMode mode = in.getMode();
		boolean fixed = mode.isFixedLayout();
		List<Room> layoutRooms = in.getEffectiveRooms();

		scaleLabel.setText(String.valueOf(in.getScale()));
		cmInTime.setVisible(mode == RaidMode.CHALLENGE);
		palette.setVisible(!fixed);
		clearRooms.setVisible(!fixed && !rooms.isEmpty());

		Estimate est = PointsCalculator.calculate(in);

		rebuildRoomList(layoutRooms, fixed);
		rebuildPuzzleHelpers(layoutRooms, est);

		potionCap.setText(html("Full points for the first <b>" + est.getPotionSipCapFull()
			+ "</b> sips, half for 5 more. Vespula potions give none."));
		foodCap.setText(html("Full points for the first <b>" + est.getFoodCapFull()
			+ "</b> items, then less for 20 more, down to 0. Heal other and bats count."));

		renderResults(in, est);
		revalidate();
		repaint();
	}

	// ---- Layout ----

	private void rebuildRoomList(List<Room> list, boolean fixed)
	{
		roomList.removeAll();
		if (list.isEmpty())
		{
			roomList.add(left(styleNote(new JLabel(html("Click a room icon above to add it. Icons are in Challenge Mode order; rooms can repeat. Drag rooms to reorder.")))));
		}
		for (int i = 0; i < list.size(); i++)
		{
			final int index = i;
			Room room = list.get(i);
			JButton remove = null;
			if (!fixed)
			{
				remove = new JButton("x");
				remove.setMargin(new Insets(0, 0, 0, 0));
				remove.setPreferredSize(new Dimension(22, 22));
				remove.setFocusPainted(false);
				remove.setToolTipText("Remove");
				remove.addActionListener(e ->
				{
					rooms.remove(index);
					changed();
				});
			}
			JComponent row = listRow(iconLabel(room.getIconItemId(), room.getMonsterIcon()), (i + 1) + ". " + room.getDisplayName(), remove, i);
			row.putClientProperty(ROOM_INDEX, i);
			if (!fixed)
			{
				row.setToolTipText("Drag to reorder");
				row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.MOVE_CURSOR));
				java.awt.event.MouseAdapter drag = new java.awt.event.MouseAdapter()
				{
					@Override
					public void mouseDragged(java.awt.event.MouseEvent e)
					{
						highlightDropTarget(dropIndex(row, e));
					}

					@Override
					public void mouseReleased(java.awt.event.MouseEvent e)
					{
						int to = dropIndex(row, e);
						highlightDropTarget(-1);
						if (to >= 0 && to != index)
						{
							rooms.add(to, rooms.remove(index));
							changed();
						}
					}
				};
				row.addMouseListener(drag);
				row.addMouseMotionListener(drag);
			}
			roomList.add(row);
		}
		roomList.add(listRow(iconLabel(Room.OLM_ICON, Room.OLM_MONSTER_ICON), "Great Olm", null, list.size()));
	}

	/** Room index under the mouse while dragging a room row; drops past the last room (onto Olm) go last. */
	private int dropIndex(JComponent source, java.awt.event.MouseEvent e)
	{
		java.awt.Point p = SwingUtilities.convertPoint(source, e.getPoint(), roomList);
		if (p.y < 0)
		{
			return 0;
		}
		for (java.awt.Component c : roomList.getComponents())
		{
			if (p.y >= c.getY() && p.y < c.getY() + c.getHeight() && c instanceof JComponent)
			{
				Object idx = ((JComponent) c).getClientProperty(ROOM_INDEX);
				return idx instanceof Integer ? (Integer) idx : rooms.size() - 1;
			}
		}
		return rooms.size() - 1;
	}

	private void highlightDropTarget(int target)
	{
		for (java.awt.Component c : roomList.getComponents())
		{
			if (c instanceof JComponent && ((JComponent) c).getClientProperty(ROOM_INDEX) != null)
			{
				boolean hit = Integer.valueOf(target).equals(((JComponent) c).getClientProperty(ROOM_INDEX));
				JComponent card = (JComponent) ((JComponent) c).getClientProperty(CARD_KEY);
				card.setBorder(hit
					? BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, ColorScheme.BRAND_ORANGE), new EmptyBorder(3, 2, 3, 6))
					: CARD_BORDER);
			}
		}
	}

	/** Monster icon with "Dead" (killed) or "Alive" (skipped) written over it. */
	private JLabel statusIcon(String monster, boolean dead)
	{
		BufferedImage src = monsterImage(monster);
		String text = dead ? "Dead" : "Alive";
		BufferedImage img = monsterImages.computeIfAbsent(monster + "_" + text, k ->
		{
			BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
			java.awt.Graphics2D g = out.createGraphics();
			g.drawImage(src, 0, 0, null);
			g.setFont(FontManager.getRunescapeSmallFont());
			java.awt.FontMetrics fm = g.getFontMetrics();
			int x = (out.getWidth() - fm.stringWidth(text)) / 2;
			int y = out.getHeight() - 2;
			g.setColor(Color.BLACK);
			g.drawString(text, x + 1, y + 1);
			g.setColor(dead ? new Color(255, 80, 80) : new Color(90, 230, 90));
			g.drawString(text, x, y);
			g.dispose();
			return out;
		});
		JLabel l = new JLabel(new ImageIcon(img));
		l.setPreferredSize(new Dimension(36, 32));
		return l;
	}

	/** Rope skip dropdown with an icon showing which monsters are still killed. */
	private JComponent ropeSkipRow()
	{
		JPanel icons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
		icons.setOpaque(false);
		// Always reserve room for two icons so the dropdown does not shift between options.
		icons.setPreferredSize(new Dimension(72, 32));
		RopeSkip skip = (RopeSkip) ropeSkip.getSelectedItem();
		// Skipped monsters stay alive; killed ones are dead.
		boolean rangersDead = skip == RopeSkip.NONE;
		boolean magesDead = skip != RopeSkip.BOTH;
		icons.add(statusIcon("tightrope", rangersDead));
		icons.add(statusIcon("deathly_mage", magesDead));
		icons.setToolTipText("Rangers " + (rangersDead ? "killed" : "skipped") + ", mages " + (magesDead ? "killed" : "skipped"));
		JPanel p = new JPanel(new BorderLayout(8, 0));
		p.setOpaque(false);
		p.setBorder(new EmptyBorder(2, 0, 2, 0));
		p.add(icons, BorderLayout.WEST);
		p.add(ropeSkip, BorderLayout.CENTER);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		p.setAlignmentX(LEFT_ALIGNMENT);
		return p;
	}

	private void rebuildPuzzleHelpers(List<Room> list, Estimate est)
	{
		puzzleHelpers.removeAll();
		if (list.contains(Room.THIEVING))
		{
			puzzleHelpers.add(subheading("Thieving"));
			puzzleHelpers.add(statRow(ItemID.RAIDS_THIEVINGCHEST_GRUBS, "Grubs to finish", INT.format(est.getGrubsToFinish())));
		}
		if (list.contains(Room.TIGHTROPE))
		{
			puzzleHelpers.add(subheading("Tightrope"));
			puzzleHelpers.add(ropeSkipRow());
		}
		if (list.contains(Room.ICE_DEMON))
		{
			puzzleHelpers.add(subheading("Ice Demon"));
			puzzleHelpers.add(statRow(ItemID.RAIDS_WOOD, "Kindling to free", (readInputs().getAccounts() > 1 ? "~" : "") + INT.format(est.getKindlingToFree())));
		}
		int scale = readInputs().getScale();
		if (list.contains(Room.SHAMANS) || list.contains(Room.MYSTICS))
		{
			puzzleHelpers.add(subheading("Spawns"));
			if (list.contains(Room.SHAMANS))
			{
				puzzleHelpers.add(pointsRow(iconLabel(-1, "shamans"), "Lizardman shamans", String.valueOf(PointsCalculator.shamanCount(scale)), 0));
			}
			if (list.contains(Room.MYSTICS))
			{
				puzzleHelpers.add(pointsRow(iconLabel(-1, "mystics"), "Skeletal Mystics", String.valueOf(PointsCalculator.mysticCount(scale)), 0));
			}
		}
	}

	// ---- Estimate ----

	private void renderResults(RaidInputs in, Estimate est)
	{
		results.removeAll();
		UniqueResult u = est.getUniques();

		JPanel tiles = new JPanel(new GridLayout(1, 2, 6, 0));
		tiles.setOpaque(false);
		tiles.add(tile("Team points", INT.format(est.getTeamPoints()), Color.WHITE,
			"Total points the whole team is expected to earn this raid"));
		tiles.add(tile("Purple", pct(u.getTeamAtLeastOne()), PURPLE,
			"Chance that at least one purple drops for anyone in the team"));
		results.add(left(tiles));

		results.add(subheading("Points breakdown"));
		int i = 0;
		for (Estimate.Row r : est.getRows())
		{
			String name = r.getNote() == null ? r.getName()
				: r.getName() + "<br><font color='#8f8f8f'>" + r.getNote() + "</font>";
			results.add(pointsRow(iconLabel(r.getIconItemId(), r.getMonsterIcon()), "<html>" + name + "</html>", INT.format(r.getPoints()), i++));
		}

		results.add(subheading("Team purples"));
		JProgressBar bar = new JProgressBar(0, 1000);
		bar.setValue((int) Math.round(u.getTeamAtLeastOne() * 1000));
		bar.setStringPainted(true);
		bar.setString(pct(u.getTeamAtLeastOne()) + " chance of 1+ purple");
		bar.setForeground(PURPLE.darker());
		bar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI()
		{
			@Override
			protected Color getSelectionForeground()
			{
				return Color.WHITE;
			}

			@Override
			protected Color getSelectionBackground()
			{
				return Color.WHITE;
			}
		});
		bar.setBackground(CARD);
		bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
		results.add(left(bar));
		List<Double> rolls = u.getRollChances();
		if (rolls.size() > 1)
		{
			for (int r = 0; r < rolls.size(); r++)
			{
				results.add(kv("Roll " + (r + 1), pct(rolls.get(r))));
			}
		}
		List<Double> dist = u.getTeamDistribution();
		for (int n = 1; n < dist.size(); n++)
		{
			results.add(kv("Exactly " + n, pct(dist.get(n))));
		}

		results.add(subheading("Chance to roll"));
		i = 0;
		for (Map.Entry<UniqueTable, Double> e : u.getPersonalItemChances().entrySet())
		{
			results.add(teamRow(e.getKey().getIconItemId(), e.getKey().getShortName(), u.getTeamItemChances().get(e.getKey()), e.getValue(), i++));
		}
		int players = Math.max(1, in.getParticipants());
		results.add(teamRow(Room.OLM_ICON, "Olmlet", 1 - Math.exp(-u.getTeamExpected() / 53.0), u.getPetChance(), i++));
		if (u.getDustChance() > 0)
		{
			results.add(teamRow(net.runelite.api.gameval.ItemID.RAIDS_CHALLENGE_MORPH, "Meta dust", 1 - Math.pow(1 - u.getDustChance(), players), u.getDustChance(), i++));
			results.add(teamRow(ItemID.ANCESTRAL_ROBES_TWISTED_KIT, "Twisted kit", 1 - Math.pow(1 - u.getKitChance(), players), u.getKitChance(), i));
		}

		if (u.isCommonsCapped())
		{
			results.add(left(styleNote(new JLabel(html("Over 131,071 points each: common loot is capped.")))));
		}

		results.add(subheading("Multi-target attacks"));
		results.add(pointsRow(iconLabel(ItemID.CHINCHOMPA_BLACK), "Black chins", "12 targets", 0));
		results.add(pointsRow(iconLabel(ItemID.CHINCHOMPA_BIG_CAPTURED), "Red chins", "11 targets", 1));
		JLabel barrage = new JLabel();
		barrage.setPreferredSize(new Dimension(36, 32));
		barrage.setHorizontalAlignment(SwingConstants.CENTER);
		spriteManager.addSpriteTo(barrage, net.runelite.api.gameval.SpriteID.Magicon2.ICE_BARRAGE, 0);
		results.add(pointsRow(barrage, "Barrage", "9 targets", 0));
		JLabel burst = new JLabel();
		burst.setPreferredSize(new Dimension(36, 32));
		burst.setHorizontalAlignment(SwingConstants.CENTER);
		spriteManager.addSpriteTo(burst, net.runelite.api.gameval.SpriteID.Magicon2.ICE_BURST, 0);
		results.add(pointsRow(burst, "Burst", "9 targets", 1));
	}

	private JComponent tile(String label, String value, Color valueColor, String tooltip)
	{
		JPanel p = vbox();
		p.setToolTipText(tooltip);
		p.setBackground(CARD);
		p.setOpaque(true);
		p.setBorder(new EmptyBorder(10, 4, 10, 4));
		JLabel v = new JLabel(value, SwingConstants.CENTER);
		v.setFont(FontManager.getRunescapeBoldFont());
		v.setForeground(valueColor);
		v.setAlignmentX(CENTER_ALIGNMENT);
		JLabel l = new JLabel(label, SwingConstants.CENTER);
		l.setFont(FontManager.getRunescapeSmallFont());
		l.setForeground(MUTED);
		l.setAlignmentX(CENTER_ALIGNMENT);
		p.add(v);
		p.add(l);
		return p;
	}

	// ---- Inputs and persistence ----

	private RaidInputs readInputs()
	{
		RaidInputs in = new RaidInputs();
		in.setMode((RaidMode) modeBox.getSelectedItem());
		in.setParticipants((Integer) participants.getValue());
		in.setAlts((Integer) alts.getValue());
		in.setAddedScale((Integer) addedScale.getValue());
		in.setCmInTime(cmInTime.isSelected());
		in.setRopeSkip((RopeSkip) ropeSkip.getSelectedItem());
		in.setRooms(new ArrayList<>(rooms));
		sipSpinners.forEach((p, s) -> in.getSips().put(p, (Integer) s.getValue()));
		foodSpinners.forEach((f, s) -> in.getFood().put(f, (Integer) s.getValue()));
		return in;
	}

	private void save()
	{
		set("mode", ((RaidMode) modeBox.getSelectedItem()).name());
		set("participants", participants.getValue());
		set("alts", alts.getValue());
		set("addedScale", addedScale.getValue());
		set("cmInTime", cmInTime.isSelected());
		set("ropeSkip", ((RopeSkip) ropeSkip.getSelectedItem()).name());
		StringBuilder sb = new StringBuilder();
		for (Room r : rooms)
		{
			sb.append(sb.length() == 0 ? "" : ",").append(r.name());
		}
		set("rooms", sb.toString());
		sipSpinners.forEach((p, s) -> set("sips_" + p.name(), s.getValue()));
		foodSpinners.forEach((f, s) -> set("food_" + f.name(), s.getValue()));
	}

	private void load()
	{
		loading = true;
		try
		{
			try
			{
				modeBox.setSelectedItem(RaidMode.valueOf(get("mode", RaidMode.NORMAL.name())));
			}
			catch (IllegalArgumentException ex)
			{
				modeBox.setSelectedItem(RaidMode.NORMAL);
			}
			participants.setValue(getInt("participants", 1, 1, 100));
			alts.setValue(getInt("alts", 0, 0, 100));
			addedScale.setValue(getInt("addedScale", 0, 0, 99));
			cmInTime.setSelected(Boolean.parseBoolean(get("cmInTime", "true")));
			try
			{
				ropeSkip.setSelectedItem(RopeSkip.valueOf(get("ropeSkip", RopeSkip.NONE.name())));
			}
			catch (IllegalArgumentException ex)
			{
				ropeSkip.setSelectedItem(RopeSkip.NONE);
			}
			rooms.clear();
			for (String name : get("rooms", "").split(","))
			{
				try
				{
					rooms.add(Room.valueOf(name.trim()));
				}
				catch (IllegalArgumentException ignored)
				{
					// skip unknown or empty entries
				}
			}
			sipSpinners.forEach((p, s) -> s.setValue(getInt("sips_" + p.name(), 0, 0, 9999)));
			foodSpinners.forEach((f, s) -> s.setValue(getInt("food_" + f.name(), 0, 0, 9999)));
		}
		finally
		{
			loading = false;
		}
	}

	private void set(String key, Object value)
	{
		configManager.setConfiguration(CoxPointsEstimatorPlugin.CONFIG_GROUP, STATE_PREFIX + key, String.valueOf(value));
	}

	private String get(String key, String def)
	{
		String v = configManager.getConfiguration(CoxPointsEstimatorPlugin.CONFIG_GROUP, STATE_PREFIX + key);
		return v == null ? def : v;
	}

	private int getInt(String key, int def, int min, int max)
	{
		try
		{
			return Math.max(min, Math.min(max, Integer.parseInt(get(key, String.valueOf(def)))));
		}
		catch (NumberFormatException ex)
		{
			return def;
		}
	}

	// ---- UI helpers ----

	private void icon(JLabel label, int itemId)
	{
		if (itemId > 0)
		{
			itemManager.getImage(itemId).addTo(label);
		}
	}

	private void icon(JButton button, int itemId)
	{
		if (itemId > 0)
		{
			itemManager.getImage(itemId).addTo(button);
		}
	}

	private JLabel iconLabel(int itemId)
	{
		return iconLabel(itemId, null);
	}

	/**
	 * Icon label showing the monster image when one is bundled, otherwise the item icon.
	 */
	private JLabel iconLabel(int itemId, String monsterIcon)
	{
		JLabel l = new JLabel();
		l.setPreferredSize(new Dimension(36, 32));
		l.setHorizontalAlignment(SwingConstants.CENTER);
		if (monsterIcon != null)
		{
			l.setIcon(new ImageIcon(monsterImage(monsterIcon)));
		}
		else
		{
			icon(l, itemId);
		}
		return l;
	}

	private BufferedImage monsterImage(String name)
	{
		return monsterImages.computeIfAbsent(name,
			n -> ImageUtil.loadImageResource(EstimatorPanel.class, "/com/coxpointsestimator/rooms/" + n + ".png"));
	}

	private JComponent iconRow(int itemId, String label, JComponent field)
	{
		JPanel p = new JPanel(new BorderLayout(8, 0));
		p.setOpaque(false);
		p.setBorder(new EmptyBorder(2, 0, 2, 0));
		p.add(iconLabel(itemId), BorderLayout.WEST);
		JLabel l = new JLabel(html(label));
		l.setForeground(MUTED);
		p.add(l, BorderLayout.CENTER);
		p.add(field, BorderLayout.EAST);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		p.setAlignmentX(LEFT_ALIGNMENT);
		return p;
	}

	/** A room card; the remove button (if any) sits outside the card on the right. */
	private JComponent listRow(JLabel iconLabel, String label, JComponent east, int index)
	{
		JPanel card = new JPanel(new BorderLayout(8, 0));
		card.setBorder(CARD_BORDER);
		card.setBackground(CARD);
		card.add(iconLabel, BorderLayout.WEST);
		JLabel l = new JLabel(label);
		l.setForeground(Color.WHITE);
		card.add(l, BorderLayout.CENTER);

		JPanel outer = new JPanel(new BorderLayout(6, 0));
		outer.setOpaque(false);
		outer.setBorder(new EmptyBorder(0, 0, 4, 0));
		outer.add(card, BorderLayout.CENTER);
		if (east != null)
		{
			JPanel holder = new JPanel(new java.awt.GridBagLayout());
			holder.setOpaque(false);
			holder.add(east);
			outer.add(holder, BorderLayout.EAST);
		}
		outer.putClientProperty(CARD_KEY, card);
		outer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
		outer.setAlignmentX(LEFT_ALIGNMENT);
		return outer;
	}

	private JComponent teamRow(int itemId, String label, double team, double you, int index)
	{
		JComponent row = pointsRow(itemId, label, pct(team), index);
		row.setToolTipText(html(label + ": chance someone in the team gets it this raid. You: " + oneIn(you)));
		return row;
	}

	private JComponent pointsRow(int itemId, String label, String value, int index)
	{
		return pointsRow(iconLabel(itemId), label, value, index);
	}

	private JComponent pointsRow(JLabel iconLabel, String label, String value, int index)
	{
		JPanel p = new JPanel(new BorderLayout(8, 0));
		p.setBorder(new EmptyBorder(2, 4, 2, 8));
		p.add(iconLabel, BorderLayout.WEST);
		JLabel l = new JLabel(label);
		l.setForeground(MUTED);
		p.add(l, BorderLayout.CENTER);
		JLabel v = new JLabel(value, SwingConstants.RIGHT);
		v.setForeground(Color.WHITE);
		p.add(v, BorderLayout.EAST);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		p.setAlignmentX(LEFT_ALIGNMENT);
		return p;
	}

	private JComponent statRow(int itemId, String label, String value)
	{
		return pointsRow(itemId, label, value, 0);
	}

	private static JSpinner spinner(int value, int min, int max)
	{
		JSpinner s = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
		s.setPreferredSize(new Dimension(62, 22));
		return s;
	}

	private static JPanel vbox()
	{
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		return p;
	}

	private JPanel section(JPanel parent, String name)
	{
		parent.add(Box.createVerticalStrut(14));
		String key = "collapsed_" + name.replaceAll("[^A-Za-z]", "");
		JLabel arrow = new JLabel();
		arrow.setForeground(ColorScheme.BRAND_ORANGE);
		JLabel label = new JLabel(name);
		label.setFont(FontManager.getRunescapeBoldFont());
		label.setForeground(ColorScheme.BRAND_ORANGE);
		JPanel header = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
		header.setOpaque(false);
		header.setBorder(new EmptyBorder(0, 0, 6, 0));
		header.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
		header.setToolTipText("Click to show or hide");
		header.add(arrow);
		header.add(label);
		parent.add(left(header));
		JPanel p = vbox();
		p.setBackground(ROW_ALT);
		p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		p.setAlignmentX(LEFT_ALIGNMENT);
		parent.add(p);
		boolean collapsed = Boolean.parseBoolean(get(key, "false"));
		p.setVisible(!collapsed);
		arrow.setText(collapsed ? "\u25B6" : "\u25BC");
		header.addMouseListener(new java.awt.event.MouseAdapter()
		{
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e)
			{
				boolean show = !p.isVisible();
				p.setVisible(show);
				arrow.setText(show ? "\u25BC" : "\u25B6");
				set(key, String.valueOf(!show));
				revalidate();
				repaint();
			}
		});
		return p;
	}

	private static JComponent subheading(String text)
	{
		JLabel l = new JLabel(text);
		l.setFont(FontManager.getRunescapeBoldFont());
		l.setForeground(Color.WHITE);
		l.setBorder(new EmptyBorder(12, 0, 6, 0));
		return left(l);
	}

	private static JComponent row(String label, JComponent field)
	{
		JPanel p = new JPanel(new BorderLayout(8, 0));
		p.setOpaque(false);
		p.setBorder(new EmptyBorder(3, 0, 3, 0));
		JLabel l = new JLabel(label);
		l.setForeground(MUTED);
		p.add(l, BorderLayout.CENTER);
		p.add(field, BorderLayout.EAST);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		p.setAlignmentX(LEFT_ALIGNMENT);
		return p;
	}

	private static JComponent kv(String key, String value)
	{
		JPanel p = new JPanel(new BorderLayout());
		p.setOpaque(false);
		p.setBorder(new EmptyBorder(3, 4, 3, 6));
		JLabel k = new JLabel(key);
		k.setForeground(MUTED);
		JLabel v = new JLabel(value, SwingConstants.RIGHT);
		v.setForeground(Color.WHITE);
		p.add(k, BorderLayout.CENTER);
		p.add(v, BorderLayout.EAST);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
		p.setAlignmentX(LEFT_ALIGNMENT);
		return p;
	}

	private static JLabel styleNote(JLabel l)
	{
		l.setForeground(MUTED);
		l.setFont(FontManager.getRunescapeSmallFont());
		l.setBorder(new EmptyBorder(8, 0, 2, 0));
		return l;
	}

	private static <T extends JComponent> T fill(T c)
	{
		c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
		c.setAlignmentX(LEFT_ALIGNMENT);
		return c;
	}

	private static <T extends JComponent> T left(T c)
	{
		c.setAlignmentX(LEFT_ALIGNMENT);
		return c;
	}

	private static String html(String s)
	{
		return "<html>" + s + "</html>";
	}

	private static String pct(double p)
	{
		return String.format(Locale.US, "%.2f%%", p * 100);
	}

	private static String oneIn(double p)
	{
		return p <= 0 ? "-" : "1/" + INT.format(Math.round(1 / p));
	}
}
