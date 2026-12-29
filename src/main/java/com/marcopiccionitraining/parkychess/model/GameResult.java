package com.marcopiccionitraining.parkychess.model;
import lombok.NonNull;

public record GameResult(PlayerColor winner, GameEndReason gameEndReason) {

    public GameResult(@NonNull PlayerColor winner, @NonNull GameEndReason gameEndReason) {
        this.winner = winner;
        this.gameEndReason = gameEndReason;
    }

    @Override
    @NonNull
    public String toString() {
        if (winner.equals(PlayerColor.UNDEFINED)) {
            return gameEndReason.toString();
        }
        return "Winner: " + winner +
                ", game end reason: " + gameEndReason;
    }
}