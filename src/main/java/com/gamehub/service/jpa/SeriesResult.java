package com.gamehub.service.jpa;

import com.gamehub.enums.MatchFormat;
import com.gamehub.exception.BusinessValidationException;
import java.util.List;

public final class SeriesResult {
    private SeriesResult() {}

    /** Returns the winner, or null while the series is still open. */
    public static Long winner(MatchFormat format, Long teamA, Long teamB, List<Long> gameWinners) {
        int winsNeeded = format.maxGames() / 2 + 1;
        int winsA = 0;
        int winsB = 0;
        Long winner = null;
        for (Long team : gameWinners) {
            if (winner != null) {
                throw new BusinessValidationException("A game follows the deciding win.");
            }
            if (teamA.equals(team)) {
                winsA++;
                if (winsA == winsNeeded) winner = teamA;
            } else if (teamB.equals(team)) {
                winsB++;
                if (winsB == winsNeeded) winner = teamB;
            } else {
                throw new BusinessValidationException("Invalid game winner.");
            }
        }
        return winner;
    }
}
