package com.marcopiccionitraining.parkychess.model;
import lombok.NonNull;

public record GameResult(PlayerColor winner, GameEndReason gameEndReason) {

    public GameResult(@NonNull PlayerColor winner, GameEndReason gameEndReason) {
        assert winner.equals(PlayerColor.BLACK) || winner.equals(PlayerColor.WHITE) ||
                winner.equals(PlayerColor.UNDEFINED);
        assert gameEndReason.equals(GameEndReason.CHECKMATE) ||
                gameEndReason.equals(GameEndReason.STALEMATE_DRAW) ||
                gameEndReason.equals(GameEndReason.THREEFOLD_REPETITION_DRAW) ||
                gameEndReason.equals(GameEndReason.FIFTY_MOVES_RULE_DRAW) ||
                gameEndReason.equals(GameEndReason.INSUFFICIENT_MATERIAL_DRAW) ||
                gameEndReason.equals(GameEndReason.AGREED_DRAW) ||
                gameEndReason.equals(GameEndReason.RESIGNATION) ||
                gameEndReason.equals(GameEndReason.UNDEFINED) :
                "Game end reason " + gameEndReason + " is considered invalid.";


                gameEndReason.equals(GameEndReason.UNDEFINED);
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