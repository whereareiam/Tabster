package me.whereareiam.tabster.common.settings;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerNameTest {
	@Test
	void theEnvironmentNamesAServerBeforeItsSettings() {
		assertEquals(Optional.of("survival-1"), new ServerName("survival-1", "survival").name());
		assertEquals(Optional.of("survival"), new ServerName(" ", "survival").name());
		assertEquals(Optional.empty(), new ServerName("", "").name());
	}
}
