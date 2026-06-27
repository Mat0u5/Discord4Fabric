package me.reimnop.d4f.console;

import me.reimnop.d4f.Config;
import me.reimnop.d4f.Discord;
import me.reimnop.d4f.events.DiscordMessageReceivedCallback;
import me.reimnop.d4f.events.OnConsoleMessageReceivedCallback;
import me.reimnop.d4f.utils.Utils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import org.apache.logging.log4j.Level;

public final class ConsoleChannelHandler {
    private ConsoleChannelHandler() {}

    private static DiscordConsoleBuffer buffer;
    private static boolean threadShouldStop = false;

    public static void stop() {
        threadShouldStop = true;
        buffer.flushAndDestroy();
    }

    public static void init(Config config, Discord discord) {
        buffer = new DiscordConsoleBuffer();

        Thread thread = new Thread(() -> {
            while (!threadShouldStop) {
                if (buffer.getLength() > 0) {
                    buffer.flush();
                }

                try {
                    Thread.sleep(2500);
                } catch (InterruptedException e) {
                    Utils.logException(e);
                }
            }
        });
        thread.start();

        DiscordMessageReceivedCallback.EVENT.register((user, message) -> {
            if (message.getChannel().getIdLong() != config.consoleChannelId || user.getId().equalsIgnoreCase("1239613119022633010")
                    || user.getId().equalsIgnoreCase("1190831390237937876")) {
                return;
            }

            MinecraftDedicatedServer server = (MinecraftDedicatedServer) FabricLoader.getInstance().getGameInstance();
            server.enqueueCommand(message.getContentRaw(), server.getCommandSource());
        });

        OnConsoleMessageReceivedCallback.EVENT.register(event -> {
            if (config.consoleChannelId == 0L) {
                return;
            }

            Level level = event.getLevel();
            if (level != Level.INFO && level != Level.WARN && level != Level.ERROR) {
                return;
            }

            String msg = event.getMessage().getFormattedMessage();
            addMessage(msg);
        });
    }

    private static void addMessage(String msg) {
        try {
            if (threadShouldStop) return;
            if (msg.matches("(?s).*There are [0-9]+ of a max of [0-9]+ players online:.+")) return;
            if (msg.length() >= 1500) return;
            if (buffer.getLength() + msg.length() > 2000) {
                buffer.flush();
            }
            buffer.writeLine(msg);
        }catch(Exception e) {}
    }
}