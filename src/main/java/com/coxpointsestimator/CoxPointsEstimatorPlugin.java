package com.coxpointsestimator;

import com.coxpointsestimator.ui.EstimatorPanel;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;
import javax.inject.Inject;
import com.coxpointsestimator.model.Room;
import net.runelite.api.Client;
import net.runelite.client.callback.ClientThread;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "CoX Points Estimator",
	description = "Estimate Chambers of Xeric points, purple chances, grubs, kindling and consumable points",
	tags = {"cox", "chambers", "xeric", "raids", "points", "purple", "unique"}
)
public class CoxPointsEstimatorPlugin extends Plugin
{
	/** Config group used only to remember the panel's inputs between sessions. */
	public static final String CONFIG_GROUP = "coxpointsestimator";

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private SpriteManager spriteManager;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	private NavigationButton navButton;

	@Override
	protected void startUp()
	{
		EstimatorPanel panel = new EstimatorPanel(configManager, itemManager, spriteManager, this::readRaidLayout);
		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "icon.png");
		navButton = NavigationButton.builder()
			.tooltip("CoX Points Estimator")
			.icon(icon)
			.priority(8)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		log.debug("CoX Points Estimator started");
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		navButton = null;
	}

	/** Reads the current raid's rooms on the client thread; the callback gets null when not in a raid. */
	private void readRaidLayout(Consumer<List<Room>> callback)
	{
		clientThread.invoke(() -> callback.accept(RaidLayoutReader.read(client)));
	}
}
