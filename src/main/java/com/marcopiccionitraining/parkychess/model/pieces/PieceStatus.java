package com.marcopiccionitraining.parkychess.model.pieces;

import lombok.extern.slf4j.Slf4j;

/**
 * Possible status of a piece (king and rooks in particular):
 * If after reading the starting position from a FEN the black king is in e8,
 * a black rook is on a8, and castling is not possible, then their status is
 * considered as WAS_MOVED_ALREADY;
 * If in a FEN similar to the one above but in which black queenside castle
 * is allowed, then the status of the black king and rook is considered as
 * WAS_NEVER_MOVED.
 * The default status for a piece at creation is UNKNOWN.
 */
@Slf4j
public enum PieceStatus {

    WAS_ALREADY_MOVED, WAS_NEVER_MOVED, UNKNOWN;

    @Override
    public String toString() {
        switch (this) {
            case UNKNOWN -> {
                return "Unknown piece status";
            }
            case WAS_ALREADY_MOVED -> {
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