package com.nexusclient;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NexusClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("nexusclient");

    @Override
    public void onInitializeClient() {
        LOGGER.info("Nexus Client initialized. Welcome to the Nexus.");
    }
}
