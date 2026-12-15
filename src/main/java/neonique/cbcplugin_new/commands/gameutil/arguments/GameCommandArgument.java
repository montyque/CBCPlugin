package neonique.cbcplugin_new.commands.gameutil.arguments;

import org.bukkit.command.CommandSender;

import java.util.List;

public class GameCommandArgument<T> {

    private final String name;
    private final GameCommandArgumentParser<T> parser;
    private GameCommandArgumentSuggestions suggestions = List::of;

    public GameCommandArgument(String name, GameCommandArgumentParser<T> parser) {
        this.name = name;
        this.parser = parser;
    }

    public T parse (CommandSender sender, String input) {
        return parser.parse(input);
    }

    public List<String> getSuggestions () {
        return suggestions.getSuggestions();
    }

    public GameCommandArgument<T> withSuggestions (GameCommandArgumentSuggestions suggestions) {
        this.suggestions = suggestions;
        return this;
    }

    public String name () {
        return name;
    }
}
