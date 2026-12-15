package neonique.cbcplugin_new.commands.gameutil;

import java.util.*;

public interface GameCommandRegistry {

    void registerCommand (String name, GameCommandBranch branch);

    Map<String, GameCommandBranch> getCommands ();

}
