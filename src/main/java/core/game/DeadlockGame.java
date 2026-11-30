package core.game;

import core.data.AppData;
import core.file.AbstractChatLogReader;
import core.file.ChatMessage;
import core.game.capable.ChatCapable;
import core.game.capable.ConsoleCapable;
import core.game.capable.PatchCapable;
import core.util.ConsoleSenderUtil;
import core.util.PatcherUtil;

import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Pattern;

public class DeadlockGame extends Game implements ChatCapable, ConsoleCapable, PatchCapable {

    private final Path cfgFolder;
    private final String setupCommands;
    private final ChatCapable chatReader;

    public DeadlockGame(Path installDir) {
        super(
                "Deadlock",
                "1422450",
                "Make sure to click \"Start Reading\" (at least the first time) before launching the game, and set the following launch parameters:\n\n" +
                        "⚠ Note: To make this work with Deadlock, you need to install a client-side addon. " +
                        "Download it here: https://gamebanana.com/mods/748784\n" +
                        "⚠ Automatic chat messages sent by the application (as if you typed them yourself) do not work.",
                installDir,
                "-condebug -conclearlog +exec autoexec.cfg",
                installDir != null ? installDir.resolve("game/citadel/console.log") : null
        );

        if (installDir != null) {
            this.cfgFolder = installDir.resolve("game/citadel/cfg");
            this.setupCommands = "bind scrolllock \"exec funMenu\"";

            // chatlogger.js (the Panorama addon) prints "[DLCHATLOG] user|||message"
            // to the game console. console.log is otherwise noisy engine output, so
            // this pattern only has to isolate our tagged lines — same "|||"
            // delimiter as the GMod addon's chat_log.txt (see GMODGame), so both
            // games share the same AbstractChatLogReader convention.
            this.chatReader = new AbstractChatLogReader() {
                private final Pattern PATTERN = Pattern.compile(
                        "^.*\\[DLCHATLOG\\]\\s*(?<user>.+?)\\|\\|\\|(?<message>.+)$"
                );

                @Override
                protected Pattern getPattern() {
                    return PATTERN;
                }
            };
        } else {
            this.cfgFolder = null;
            this.setupCommands = null;
            this.chatReader = null;
        }
    }

    @Override
    public Optional<ChatMessage> parseChat(String line) {
        return chatReader.parseChat(line);
    }

    // The actual "say" on Deadlock just open the chat box
    @Override
    public void sendSay(String text) { /*AppData.getInstance().getConsoleSender().enqueueCommand("say " + text);*/ }

    @Override
    public void sendEcho(String text) { AppData.getInstance().getConsoleSender().enqueueCommand("echo " + text); }

    @Override
    public void sendRaw(String command) { AppData.getInstance().getConsoleSender().enqueueCommand(command); }

    @Override
    public Path getCfgFolder() { return cfgFolder; }

    @Override
    public String getSetupCommands() { return setupCommands; }

    @Override
    public void patchGameFiles() { PatcherUtil.apply(cfgFolder, setupCommands); }
}
