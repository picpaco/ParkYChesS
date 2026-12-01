package com.marcopiccionitraining.parkychess.model.pieces;

import com.marcopiccionitraining.parkychess.model.*;
import com.marcopiccionitraining.parkychess.model.moves.Move;

import java.util.ArrayList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

@Slf4j
public class Bishop extends SliderPiece {

    public Bishop(PlayerColor playerColor){
        super(playerColor);
        setName(PieceNames.BISHOP);
    }

    @Override
    public List<Move> getPseudoLegalMoves(@NotNull Position from, @NotNull Board chessboard){
        List<Move> bishopPseudoLegalMoves = new ArrayList<>();
        List<List<Position>> allBishopDiagonals =
                PiecesReachableSquares.getBishopPseudoLegalPositions(from);
        List<Move> pseudoLegalMovesInOneDirection;
        for (List<Position> positionsAlongOneDirection : allBishopDiagonals) {
            pseudoLegalMovesInOneDirection = getPseudoLegalMovesInDirection
                    (positionsAlongOneDirection, from, chessboard);
            if (!(pseudoLegalMovesInOneDirection.isEmpty())) {
                bishopPseudoLegalMoves.addAll(pseudoLegalMovesInOneDirection);
                log.error("Partial list of bishop pseudolegal moves: {}", bishopPseudoLegalMoves);
            }
        }
        log.error("All pseudolegal moves for {} {}: {}", getColor(), this, bishopPseudoLegalMoves);
        return bishopPseudoLegalMoves;
    }

    @Override
    public Piece copy() {
        Bishop bishopCopy = new Bishop(getColor());
        bishopCopy.setFlaggedAsHavingAlreadyMoved(isFlaggedAsHavingAlreadyMoved());
        return bishopCopy;
    }
}