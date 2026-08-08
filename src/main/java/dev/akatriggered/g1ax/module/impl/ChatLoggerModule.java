package dev.akatriggered.g1ax.module.impl;

import dev.akatriggered.g1ax.module.Category;
import dev.akatriggered.g1ax.module.Module;
import dev.akatriggered.g1ax.module.setting.BoolSetting;
import dev.akatriggered.g1ax.module.setting.IntSetting;

/**
 * Chat Logger: keeps a rolling history of all chat messages (incoming and
 * outgoing) with timestamps that can be reviewed in-game via the GUI.
 */
public final class ChatLoggerModule extends Module {

    private final IntSetting historySize =
            add(new IntSetting("History size", "Max messages to keep", 200, 50, 1000));
    private final BoolSetting logOutgoing =
            add(new BoolSetting("Log outgoing", "Save your own typed messages", true));
    private final BoolSetting timestamps =
            add(new BoolSetting("Timestamps", "Prepend HH:MM to each message", true));

    public ChatLoggerModule() {
        super("Chat Logger", "Keep a history of all chat messages", Category.UTILITY);
    }

    public int historySize()    { return historySize.get(); }
    public boolean logOutgoing(){ return logOutgoing.get(); }
    public boolean timestamps() { return timestamps.get(); }
}
