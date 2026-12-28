package me.whereareiam.tabster.adapter.command;

import me.whereareiam.keystone.Recipient;

/**
 * Who runs a command: a player, the console or whatever else a platform lets run one. Each platform wraps its own senders.
 * Cloud's command manager of the platform asks about their permissions.
 */
public interface CommandSource extends Recipient {
}
