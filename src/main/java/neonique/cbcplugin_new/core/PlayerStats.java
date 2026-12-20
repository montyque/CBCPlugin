package neonique.cbcplugin_new.core;

public interface PlayerStats {

    int kills ();

    int deaths ();

    int maxMultiKill ();

    int maxKillStreak ();

    int gameScore ();

    default double kdRatio () {
        return deaths() == 0 ? kills() : (double) kills() / deaths();
    }

}
