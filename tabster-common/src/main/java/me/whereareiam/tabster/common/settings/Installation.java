package me.whereareiam.tabster.common.settings;

/**
 * What Tabster runs on, which decides what the conditions {@code server} and {@code proxy} can mean.
 */
public enum Installation {
	/** A server, whose own name is the server of every player on it. */
	SERVER,
	/** A proxy, whose players are each on one of its servers. */
	PROXY
}
