package neonique.cbcplugin_new.commands.gameutil;

import org.bukkit.command.CommandSender;

import java.util.Map;

public record GameCommandContext (CommandSender sender, Map<String, Object> arguments) {

    public GameCommandContext {
        if (sender == null) {
            throw new IllegalArgumentException("CommandSender cannot be null");
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T getArgument (String name) throws IllegalArgumentException {
        Object argument = arguments.get(name);
        if (argument == null) {
            throw new IllegalArgumentException("No argument found with name: " + name);
        }
        try {
            return (T) argument;
        } catch (ClassCastException e) {
            throw new IllegalArgumentException("Argument type mismatch for argument: " + name, e);
        }
    }

}