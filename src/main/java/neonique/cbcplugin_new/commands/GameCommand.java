package neonique.cbcplugin_new.commands;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.SuggestionInfo;
import dev.jorel.commandapi.arguments.GreedyStringArgument;
import dev.jorel.commandapi.executors.CommandArguments;
import neonique.cbcplugin_new.CBCPlugin;
import neonique.cbcplugin_new.commands.gameutil.GameCommandBranch;
import neonique.cbcplugin_new.commands.gameutil.GameCommands;
import neonique.cbcplugin_new.session.Session;
import neonique.cbcplugin_new.session.SessionState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class GameCommand implements Subcommand {

    private final Session session;
    private final GameCommandBranch stopBranch;

    public GameCommand (Session session) {
        this.session = session;
        this.stopBranch = GameCommandBranch.builder("stop")
                .withExecutor(_ -> session.stopGame())
                .build();
    }

    @Override
    public CommandAPICommand get() {
        return new CommandAPICommand("game")
                .withRequirement(_ -> session.state() == SessionState.IN_GAME)
                .withArguments(new GreedyStringArgument("cmd")
                        .replaceSuggestions(this::gameSuggester))
                .executes(this::gameExecutor);
    }

    private CompletableFuture<Suggestions> gameSuggester (SuggestionInfo<CommandSender> info, SuggestionsBuilder builder) {

        String input = info.currentArg();
        int lastSpace = input.lastIndexOf(' ');

        // Shift Brigadier's suggestion start offset to the character right after the last space
        SuggestionsBuilder offsetBuilder = builder.createOffset(builder.getStart() + lastSpace + 1);

        String[] parts = input.split(" ", -1);
        String currentWord = parts[parts.length - 1].toLowerCase();

        for (String candidate : getSuggestions(info)) {
            if (candidate.toLowerCase().startsWith(currentWord)) {
                offsetBuilder.suggest(candidate);
            }
        }

        return offsetBuilder.buildFuture();

    }

    public Map<String, GameCommandBranch> getBranches () {
        Map<String, GameCommandBranch> branches = new HashMap<>();
        if (session.state() == SessionState.IN_GAME) {
            branches.put(stopBranch.name(), stopBranch);
            branches.putAll(session.currentGame().commands().getCommands());
        }
        return Map.copyOf(branches);
    }

    private void gameExecutor (CommandSender sender, CommandArguments arguments) {

        String cmd = (String) arguments.get("cmd");
        if (cmd == null || cmd.split(" ").length == 0) {
            sender.sendMessage(Component.text("You must provide a subcommand to execute!").color(NamedTextColor.RED));
            return;
        }

        String[] args = cmd.split(" ");
        String subcommand = args[0].toLowerCase();
        GameCommandBranch branch = getBranches().get(subcommand);
        if (branch != null) {
            try {
                branch.execute(sender, cmd.substring(cmd.indexOf(' ') + 1));
            } catch (Exception e) {
                sender.sendMessage(Component.text("Error executing command: " + e.getMessage()).color(NamedTextColor.RED));
            }
        } else {
            sender.sendMessage(Component.text("Unknown subcommand: " + subcommand).color(NamedTextColor.RED));
        }

    }

    public List<String> getSuggestions (SuggestionInfo<CommandSender> info) {

        String input = info.currentArg();
        int firstSpace = input.indexOf(' ');

        if (firstSpace < 0) {
            return getBranches().keySet().stream()
                    .filter(branchName -> branchName.toLowerCase().startsWith(input.toLowerCase()))
                    .toList();
        } else {
            String subcommand = input.substring(0, firstSpace).toLowerCase();
            GameCommandBranch branch = getBranches().get(subcommand);
            if (branch != null) {
                return branch.getSuggestions(info);
            }
        }

        return List.of();
    }

}
