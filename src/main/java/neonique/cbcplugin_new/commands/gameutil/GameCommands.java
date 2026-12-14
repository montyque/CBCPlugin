package neonique.cbcplugin_new.commands.gameutil;

import neonique.cbcplugin_new.combat.DeathCause;
import neonique.cbcplugin_new.commands.gameutil.arguments.GamePlayerArgumentParser;
import neonique.cbcplugin_new.core.CBCPlayer;
import neonique.cbcplugin_new.core.Game;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.CommandSender;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameCommands implements GameCommandRegistry {

    private final Game<?> game;
    private final Map<String, GameCommandBranch> commands = new HashMap<>();

    public GameCommands (Game<?> game) {
        this.game = game;
        branches().forEach(branch -> registerCommand(branch.name(), branch));
    }

    public List<GameCommandBranch> branches () {
        return List.of(
                killBranch(), reviveBranch()
        );
    }

    public GameCommandBranch killBranch () {
        return GameCommandBranch.builder("kill")
                .withArguments(GamePlayerArgumentParser.createArgument("player", game))
                .withExecutor(this::killPlayer)
                .build();
    }

    public GameCommandBranch reviveBranch () {
        return GameCommandBranch.builder("revive")
                .withArguments(GamePlayerArgumentParser.createArgument("player", game))
                .withExecutor(this::revivePlayer)
                .build();
    }

    public void killPlayer (GameCommandContext ctx) {
        CommandSender sender = ctx.sender();
        CBCPlayer player = ctx.getArgument("player");
        if (player.isAlive()) {
            game.combatSession().playerDeath(player, DeathCause.COMMAND);
            sendAdminActionMessage(sender, "Killed player " + player.name() + " via command");
        } else {
            sender.sendMessage(Component.text("Player " + player.name() + " is not alive!").color(NamedTextColor.YELLOW));
        }
    }

    public void revivePlayer (GameCommandContext ctx) {
        CommandSender sender = ctx.sender();
        CBCPlayer player = ctx.getArgument("player");
        if (!player.isAlive()) {
            game.combatSession().playerRespawn(player);
            sendAdminActionMessage(sender, "Revived player " + player.name() + " via command");
        } else {
            sender.sendMessage(Component.text("Player " + player.name() + " is already alive!").color(NamedTextColor.YELLOW));
        }
    }

    /// Broadcasts a message to all players in the game to indicate an admin performs an action
    /// @param sender The admin performing the action
    /// @param message The message to broadcast
    public void sendAdminActionMessage (CommandSender sender, String message) {
        game.sendMessage(Component.text("[ADMIN] " + sender.name() + ": " + message)
                .color(NamedTextColor.GRAY)
                .decorate(TextDecoration.ITALIC));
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
