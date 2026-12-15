package neonique.cbcplugin_new.commands.gameutil.arguments;

import neonique.cbcplugin_new.core.CBCPlayer;
import neonique.cbcplugin_new.core.Game;

import java.util.List;
import java.util.Optional;

public class GamePlayerArgumentParser<P extends CBCPlayer> implements GameCommandArgumentParser<P> {

    private final Game<P> game;

    public GamePlayerArgumentParser (Game<P> game) {
        this.game = game;
    }

    public P parse (String input) throws IllegalArgumentException {

        Optional<P> player = Optional.empty();
        for (P p : game.players()) {
            if (p.getPlayer().getName().equalsIgnoreCase(input)) {
                player = Optional.of(p);
                break;
            }
        }

        return player.orElseThrow(() -> new IllegalArgumentException("No player found with name: " + input));

    }

    public static <P extends CBCPlayer> GameCommandArgument<P> createArgument (String name, Game<P> game) {
        return new GameCommandArgument<>(name, new GamePlayerArgumentParser<>(game))
                .withSuggestions(() -> game.players().stream().map(CBCPlayer::name).toList());
    }




}
