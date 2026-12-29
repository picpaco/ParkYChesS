package com.marcopiccionitraining.parkychess.model;

import lombok.extern.slf4j.Slf4j;

/**
 * Player colors, also indicating color which has to move next and winner color:
 * WHITE: white color;
 * BLACK: black color;
 * GRAY: used to indicate that the game ended in a draw.
 * UNDEFINED: used to indicate that the game did not end yet.
 */
@Slf4j
public enum PlayerColor {
    WHITE, BLACK, GRAY, UNDEFINED;
    public static PlayerColor getOpponentColor(PlayerColor currentPlayerColor){
        if (currentPlayerColor.equals(BLACK)){
            log.debug("Getting opponent color (from black to white)");
            return WHITE;
        }
        if (currentPlayerColor.equals(WHITE)){
            log.debug("Getting opponent color (from white to black)");
            return BLACK;
        }
        if (currentPlayerColor.equals(GRAY)){
            log.debug("Getting opponent color (from gray to gray)");
            return GRAY;
        }
        return UNDEFINED;
    }

    @Override
    public String toString() {
        switch (this) {
            case WHITE -> {
                return "White";
            }
            case BLACK -> {
                return "Black";
            }
            case GRAY -> {
                return "Draw";
            }
            case UNDEFINED -> {
                return "Undefined";
            }
            default -> {
                throw new RuntimeException("Unexpected color or player color status");
            }
        }
    }
}
