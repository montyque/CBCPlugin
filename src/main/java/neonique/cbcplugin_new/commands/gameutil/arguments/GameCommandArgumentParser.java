package neonique.cbcplugin_new.commands.gameutil.arguments;

public interface GameCommandArgumentParser<T> {

    T parse (String input) throws IllegalArgumentException;

}
