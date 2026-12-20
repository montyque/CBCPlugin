package neonique.cbcplugin_new.core;

public class PlayerStatTracker {

    public static final int MULTI_KILL_TIME = 120; // Time in ticks for multikill chaining

    private int kills;
    private int deaths;

    private int curKillStreak;
    private int maxKillStreak;

    private int lastKillTime;
    private int curMultiKill;
    private int maxMultiKill;

    private int gameScore;

    public PlayerStatTracker () {
        this.kills = 0;
        this.deaths = 0;
    }

    public void onKill (int time) {
        kills++;
        curKillStreak++;
        maxKillStreak = Math.max(maxKillStreak, curKillStreak);
        if (time - lastKillTime <= MULTI_KILL_TIME) {
            curMultiKill++;
            maxMultiKill = Math.max(maxMultiKill, curMultiKill);
        } else {
            curMultiKill = 1;
        }
        lastKillTime = time;
    }

    public void onDeath () {
        deaths++;
        curKillStreak = 0;
        curMultiKill = 0;
    }

    public void addGameScore (int amount) {
        gameScore += amount;
    }

    public void setGameScore (int score) {
        gameScore = score;
    }

    public int kills () {
        return kills;
    }

    public int deaths () {
        return deaths;
    }

    public int curMultiKill () {
        return curMultiKill;
    }

    public int curKillStreak () {
        return curKillStreak;
    }

    public int maxMultiKill () {
        return maxMultiKill;
    }

    public int maxKillStreak () {
        return maxKillStreak;
    }

    public int gameScore () {
        return gameScore;
    }

    public BasePlayerStats snapshot () {
        return new BasePlayerStats(kills, deaths, maxMultiKill, maxKillStreak, gameScore);
    }
}
