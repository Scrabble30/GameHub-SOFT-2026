package com.gamehub.enums;

public enum MatchFormat {
    BO1(1), BO3(3), BO5(5);

    private final int maxGames;

    MatchFormat(int maxGames) {
        this.maxGames = maxGames;
    }

    public int maxGames() {
        return maxGames;
    }
}
