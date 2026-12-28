package me.whereareiam.tabster.platform.bukkit.spigot;

import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.PluginDescriptionFile;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpigotTabsterTest {
	@Test
	void spigotStartsItAfterPacketEvents() throws IOException, InvalidDescriptionException {
		try (InputStream file = SpigotTabster.class.getResourceAsStream("/plugin.yml")) {
			PluginDescriptionFile plugin = new PluginDescriptionFile(file);

			assertEquals(SpigotTabster.class.getName(), plugin.getMain());
			assertEquals(List.of("packetevents"), plugin.getDepend());
		}
	}
}
