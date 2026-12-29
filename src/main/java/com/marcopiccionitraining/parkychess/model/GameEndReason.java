package com.marcopiccionitraining.parkychess.model;

import lombok.NonNull;

public enum GameEndReason {
    CHECKMATE, STALEMATE_DRAW, FIFTY_MOVES_RULE_DRAW, INSUFFICIENT_MATERIAL_DRAW,
    THREEFOLD_REPETITION_DRAW, AGREED_DRAW, RESIGNATION, UNDEFINED;

    @Override
    @NonNull
    public String toString() {
        switch (this) {
            case CHECKMATE -> {
                return "Checkmate";
            }
            case STALEMATE_DRAW -> {
                return "Stalemate draw";
            }
            case FIFTY_MOVES_RULE_DRAW -> {
                return "Fifty moves rule draw";
            }
            case INSUFFICIENT_MATERIAL_DRAW -> {
                return "Insufficient material draw";
            }
            case THREEFOLD_REPETITION_DRAW -> {
                return "THreefold repetition draw";
            }
            case AGREED_DRAW -> {
                return "Agreed draw";
            }
            case RESIGNATION -> {
                return "Resignation";
            }
            default -> {
                throw new RuntimeException("Unexpected game end reason.");
            }
        }
    }
}
