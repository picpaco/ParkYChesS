package com.marcopiccionitraining.parkychess.model.pieces;

import lombok.extern.slf4j.Slf4j;

/**
 * Rook status, attached to positions a1, h1, a8, and h8, indicating if a rook is
 * not occupying one of the above positions (NOT_PRESENT); if it is occupying one
 * of the above positions but has already moved before (ALREADY_MOVED); and if it
 * is occupying one of the above positions and has never moved before (NOT_MOVED).
 */
@Slf4j
public enum PieceStatus {

    UNKNOWN, WAS_MOVED_ALREADY, WAS_NEVER_MOVED;

    @Override
    public String toString() {
        switch (this) {
            case UNKNOWN -> {
                return "Unknown piece status";
            }
            case WAS_MOVED_ALREADY -> {
                return "Piece was already moved";
            }
            case WAS_NEVER_MOVED -> {
                return "Piece was never moved";
            }
            default -> {
                throw new RuntimeException("Unexpected piece status");
            }
        }
    }
}