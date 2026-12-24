package com.marcopiccionitraining.parkychess.model.pieces;

import com.marcopiccionitraining.parkychess.model.Board;
import com.marcopiccionitraining.parkychess.model.PlayerColor;
import com.marcopiccionitraining.parkychess.model.Position;
import com.marcopiccionitraining.parkychess.model.moves.Move;
import com.marcopiccionitraining.parkychess.model.moves.StandardMove;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public abstract class SliderPiece extends Piece {

    SliderPiece(PlayerColor playerColor) {
        super(playerColor);
    }

    List<Move> getPseudoLegalMovesInDirection(@NonNull List<Position> positionsInOneDirection,
                                              @NonNull Position from, @NonNull Board chessboard) {
        List<Move> allPseudoLegalMovesInDirection = new ArrayList<>();
        for (Position destination : positionsInOneDirection) {
            if (chessboard.isEmpty(destination)) {
                allPseudoLegalMovesInDirection.add(new StandardMove(from, destination));
            } else {
                Piece pieceFound = chessboard.getPiece(destination);
                log.debug("Destination {} is not empty. Piece found: {}", destination, pieceFound.toString());
                if ((pieceFound.getColor()).equals(getColor())) {
                    log.debug("Piece found {} has same color as piece {}.", pieceFound, this);
                } else {
                    log.debug("Piece found {} has opposite color as piece {}.", pieceFound, this);
                    allPseudoLegalMovesInDirection.add(new StandardMove(from, destination));
                }
                break;
            }
            log.debug("pseudoLegal moves in direction {}: {}",
                    positionsInOneDirection, allPseudoLegalMovesInDirection);
        }
        log.debug("all pseudoLegal moves in direction {}: {}",
                positionsInOneDirection, allPseudoLegalMovesInDirection);
        return allPseudoLegalMovesInDirection;
    }
}