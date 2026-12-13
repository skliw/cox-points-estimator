package com.coxpointsestimator;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class CoxPointsEstimatorPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(CoxPointsEstimatorPlugin.class);
		RuneLite.main(args);
	}
}
