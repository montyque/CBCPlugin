package neonique.cbcplugin_new.commands.gameutil;

import dev.jorel.commandapi.SuggestionInfo;
import neonique.cbcplugin_new.CBCPlugin;
import neonique.cbcplugin_new.commands.gameutil.arguments.GameCommandArgument;
import org.bukkit.command.CommandSender;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public record GameCommandBranch (String name, List<GameCommandArgument<?>> arguments, Consumer<GameCommandContext> executor) {

    public GameCommandBranch {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Command name cannot be null or empty");
        }
        if (arguments == null) {
            throw new IllegalArgumentException("Arguments map cannot be null");
        }
        if (executor == null) {
            throw new IllegalArgumentException("Executor cannot be null");
        }
    }

    public void execute (CommandSender sender, String greedyString) {

        Map<String, Object> argObjects = new LinkedHashMap<>();
        String[] args = greedyString.strip().split(" ");

        for (int argN = 0; argN < arguments.size(); argN++) {

            GameCommandArgument<?> argument = arguments.get(argN);
            if (args.length <= argN) {
                throw new IllegalArgumentException("Not enough arguments provided for command: " + name);
            }

            String argInput = args[argN];
            Object parsedArg;
            try {
                parsedArg = argument.parse(sender, argInput);
                argObjects.put(argument.name(), parsedArg);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Failed to parse argument '" + argument.name() + "': " + e.getMessage(), e);
            }

        }

        GameCommandContext context = new GameCommandContext(sender, argObjects);

        try {
            executor.accept(context);
        } catch (Exception e) {
            throw new RuntimeException("Error executing command '" + name + "': " + e.getMessage(), e);
        }

    }

    public List<String> getSuggestions (SuggestionInfo<CommandSender> info) {

        String currentArg = info.currentArg();
        String[] args = currentArg.strip().split(" ");
        int argN = args.length - 2; // The first argument is already consumed by the command name, so we start from the second argument

        // If the current argument is empty, we are at the end of the input and should suggest the next argument
        // (assuming there isn't a double space)
        if (!currentArg.endsWith("  ") && currentArg.endsWith(" ") && argN + 1 < arguments.size()) {
            GameCommandArgument<?> argument = arguments.get(argN + 1);
            return argument.getSuggestions();
        } else if (!currentArg.endsWith(" ") && argN < arguments.size() && argN >= 0) {
            GameCommandArgument<?> argument = arguments.get(argN);
            return argument.getSuggestions();
        } else {
            return List.of();
        }

    }

    public static class GameCommandBuilder {

        private final String name;
        private GameCommandBuilder (String name) {
            this.name = name;
        }

        private List<GameCommandArgument<?>> arguments = List.of();

        public GameCommandBuilder withArguments (GameCommandArgument<?>... argument) {
            arguments = Arrays.asList(argument);
            return this;
        }

        private Consumer<GameCommandContext> executor = null;
        public GameCommandBuilder withExecutor (Consumer<GameCommandContext> executor) {
            this.executor = executor;
            return this;
        }

        public void register (GameCommandRegistry registry) {
            registry.registerCommand(name, build());
        }

        public GameCommandBranch build () {
            if (name == null || name.isEmpty()) {
                throw new IllegalArgumentException("Command name cannot be null or empty");
            }
            if (arguments == null) {
                throw new IllegalArgumentException("Arguments list cannot be null");
            }
            if (executor == null) {
                throw new IllegalArgumentException("Executor cannot be null");
            }
            return new GameCommandBranch(name, arguments, executor);
        }

    }

    public static GameCommandBuilder builder (String name) {
        return new GameCommandBuilder(name);
    }

}