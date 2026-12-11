package neonique.cbcplugin_new.commands.gameutil;

import neonique.cbcplugin_new.combat.DeathCause;
import neonique.cbcplugin_new.commands.gameutil.arguments.GamePlayerArgumentParser;
import neonique.cbcplugin_new.core.CBCPlayer;
import neonique.cbcplugin_new.core.Game;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.HashMap;
import java.util.Map;

public class GameCommands implements GameCommandRegistry {

    private final Game<?> game;
    private final Map<String, GameCommandBranch> commands = new HashMap<>();

    public GameCommands (Game<?> game) {
        this.game = game;
        GameCommandBranch.builder("kill")
                .withArguments(GamePlayerArgumentParser.createArgument("player", game))
                .withExecutor(this::killPlayer)
                .register(this);
    }


    public void killPlayer (GameCommandContext ctx) {
        CommandSender sender = ctx.sender();
        CBCPlayer player = ctx.getArgument("player");
        if (player.isAlive()) {
            game.combatSession().playerDeath(player, DeathCause.COMMAND);
            sender.sendMessage(Component.text("Player " + player.name() + " has been killed!"));
        } else {
            sender.sendMessage(Component.text("Player " + player.name() + " is already dead!"));
        }
    }

    @Override
    public void registerCommand(String name, GameCommandBranch branch) {
        commands.put(name, branch);
    }

    @Override
    public Map<String, GameCommandBranch> getCommands() {
        return Map.copyOf(commands);
    }
}
