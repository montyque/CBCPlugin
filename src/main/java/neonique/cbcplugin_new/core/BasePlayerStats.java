package neonique.cbcplugin_new.core;

public record BasePlayerStats(int kills, int deaths, int maxMultiKill, int maxKillStreak, int gameScore) implements PlayerStats {
}
