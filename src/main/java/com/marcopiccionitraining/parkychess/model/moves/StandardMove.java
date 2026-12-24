package com.marcopiccionitraining.parkychess.model.moves;

import com.marcopiccionitraining.parkychess.model.*;
import com.marcopiccionitraining.parkychess.model.pieces.PieceNames;
import com.marcopiccionitraining.parkychess.model.pieces.Piece;
import com.marcopiccionitraining.parkychess.model.pieces.PieceStatus;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
    public class StandardMove extends Move {

    public StandardMove(@NonNull Position from, @NonNull Position to) {
        setFrom(from);
        setTo(to);
        setName(MoveNames.STANDARD);
    }

    @Override
    public boolean execute (@NonNull Board chessboard) {
        log.error("Executing standard move {}{}.", getFrom(), getTo());
        assert !(chessboard.isEmpty(getFrom())) : "There must be a piece on " + getFrom();
        boolean isCaptureOrPawnMove = false;
        Piece pieceThatMoves = chessboard.getPiece(getFrom());
        log.debug("Piece that moves is {}", pieceThatMoves);
        pieceThatMoves.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_MOVED_ALREADY);
        if (!(chessboard.isEmpty(getTo()))) {
            setCapturedPiece(chessboard.getPiece(getTo()));
            chessboard.setCapturedPiece(getCapturedPiece());
            assert getCapturedPiece().equals(chessboard.getPiece(getTo())) :
            "The captured piece stored in this move is not the same as the one stored in the chessboard.";
            assert !((getCapturedPiece().getColor()).equals(pieceThatMoves.getColor())) :
                    "" + chessboard.getPiece(getFrom()) + getFrom() + getTo() +
                    " is a pseudolegal move: there should not be the friendly piece " +
                    chessboard.getPiece(getTo()).toString() + " on " + getTo();
            log.debug("Saved captured piece: {}", getCapturedPiece());
            isCaptureOrPawnMove = true;
            chessboard.setPiece(pieceThatMoves, getTo());
            assert !(chessboard.isEmpty(getTo())) : "The capturing piece must exist at position " + getTo();
            chessboard.setEmpty(getFrom());
            assert chessboard.isEmpty(getFrom()) : "Position " + getFrom() + " should be empty.";
        } else {
            chessboard.setPiece(pieceThatMoves, getTo());
            assert !(chessboard.isEmpty(getTo())) : "The capturing piece must exist at position " + getTo();
            chessboard.setEmpty(getFrom());
            assert chessboard.isEmpty(getFrom()) : "Position " + getFrom() + " should be empty.";
        }
        if (pieceThatMoves.getName().equals(PieceNames.PAWN)) {
            log.debug("Moving a pawn from {} to {}.", getFrom(), getTo());
            isCaptureOrPawnMove = true;
        }
        if (pieceThatMoves.getName().equals(PieceNames.KING)) {
            log.debug(">exec! Is {} king flagged as having already moved? {}", pieceThatMoves.getColor(),
                    pieceThatMoves.getIsFlaggedAsHavingAlreadyMoved());
            if (pieceThatMoves.getColor().equals(PlayerColor.WHITE)) {
                chessboard.setWhiteKingPosition(getTo());
                log.debug("White king position just set to {}.", chessboard.getWhiteKingPosition());
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
            } else {
                chessboard.setBlackKingPosition(getTo());
                log.debug("Black king position just set to {}.", chessboard.getBlackKingPosition());
                chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
            }
            if (pieceThatMoves.getName().equals(PieceNames.ROOK)) {
                if (pieceThatMoves.getColor().equals(PlayerColor.WHITE)) {
                    if (Objects.equals(chessboard.getPiece(7, 7), pieceThatMoves)) {
                        chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                    } else {
                        if (Objects.equals(chessboard.getPiece(7, 0), pieceThatMoves)) {
                            chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
                        }
                    }
                } else {
                    if (Objects.equals(chessboard.getPiece(0, 0), pieceThatMoves)) {
                        chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                    } else {
                        if (Objects.equals(chessboard.getPiece(0, 7), pieceThatMoves)) {
                            chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                        }
                    }
                }
            }
        }
        log.debug("Piece has already moved? {}", pieceThatMoves.getIsFlaggedAsHavingAlreadyMoved());
        log.debug("Chessboard after executing {}: {}", this, chessboard);
        log.debug ("Just executed {}.", this);
        log.debug("{} should be empty: {}. On {} there should be a {}.",
                getFrom(), chessboard.isEmpty(getFrom()), getTo(), chessboard.getPiece(getTo()));
        return isCaptureOrPawnMove;
    }

    @Override
    public void undo (@NonNull Board chessboard, @NonNull LocalGameState localGameState) {
        log.debug("Undoing standard move {}{}", getFrom(), getTo());
        assert !(chessboard.isEmpty(getTo())) : "The capturingPiece must exist at 'to' position " + getTo();
        assert chessboard.isEmpty(getFrom()) : "Position " + getFrom() + " should be empty.";
        chessboard.setLastExecutedMove(localGameState.getLastExecutedMove());
        chessboard.setCurrentPlayerColor(localGameState.getCurrentPlayerColor());
        if (localGameState.getPawnSkippedPosition() != null) {
            chessboard.setPawnSkippedPosition(localGameState.getCurrentPlayerColor(),
                    localGameState.getPawnSkippedPosition());
        }
        log.debug("Local game state: {}", localGameState);
        Piece capturingPiece = localGameState.getChessboard().getPiece(getTo());
        log.debug("Is from position {} empty? {}", getFrom(), chessboard.isEmpty(getFrom()));
        chessboard.setPiece(capturingPiece, getFrom());
        log.debug("Just set {} back to {}.", capturingPiece, getFrom());
        if (capturingPiece.getName().equals(PieceNames.KING)) {
            if (capturingPiece.getColor().equals(PlayerColor.WHITE)) {
                chessboard.setWhiteKingPosition(getFrom());
                log.debug("White King position just set to {}.", getFrom());
                capturingPiece.setIsFlaggedAsHavingAlreadyMoved(localGameState.getIsWhiteKingFlaggedAsHavingAlreadyMoved());
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(localGameState.isWhiteQueensideCastlingPossible());
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(localGameState.isWhiteKingsideCastlingPossible());
            }  else  {
                chessboard.setBlackKingPosition(getFrom());
                log.debug("Black King position just set to {}.", getFrom());
                capturingPiece.setIsFlaggedAsHavingAlreadyMoved(localGameState.getIsBlackKingFlaggedAsHavingAlreadyMoved());
                chessboard.setBlackQueensideCastlingPossibleFromFEN(localGameState.isBlackQueensideCastlingPossible());
                chessboard.setBlackKingsideCastlingPossibleFromFEN(localGameState.isBlackKingsideCastlingPossible());
            }
            log.debug(">undo!Is {} king flagged as having already moved? {}", capturingPiece.getColor(),
                    capturingPiece.getIsFlaggedAsHavingAlreadyMoved());
        }
        if (capturingPiece.getName().equals(PieceNames.ROOK)) {
            if (capturingPiece.getColor().equals(PlayerColor.WHITE)) {
                if(Objects.equals(capturingPiece, chessboard.getPiece(7, 7))) {
                    capturingPiece.setIsFlaggedAsHavingAlreadyMoved(localGameState.getWhiteKingsideRookStatus());
                    chessboard.setWhiteKingsideCastlingPossibleFromFEN(localGameState.isWhiteKingsideCastlingPossible());
                } else if(Objects.equals(capturingPiece, chessboard.getPiece(7, 0))) {
                    capturingPiece.setIsFlaggedAsHavingAlreadyMoved(localGameState.getWhiteQueensideRookStatus());
                    chessboard.setWhiteQueensideCastlingPossibleFromFEN(localGameState.isWhiteQueensideCastlingPossible());
                }
            } else{
                if(Objects.equals(capturingPiece, chessboard.getPiece(0, 7))) {
                    capturingPiece.setIsFlaggedAsHavingAlreadyMoved(localGameState.getBlackKingsideRookStatus());
                    chessboard.setBlackKingsideCastlingPossibleFromFEN(localGameState.isBlackKingsideCastlingPossible());
                } else if(Objects.equals(capturingPiece, chessboard.getPiece(0, 0))) {
                    capturingPiece.setIsFlaggedAsHavingAlreadyMoved(localGameState.getBlackQueensideRookStatus());
                    chessboard.setBlackQueensideCastlingPossibleFromFEN(localGameState.isBlackQueensideCastlingPossible());
                }
            }
        }
//        assert chessboard.isEmpty(getTo()) : "The 'to' position {} should be empty now.";
        if (getCapturedPiece() != null) {
            chessboard.setPiece(getCapturedPiece(), getTo());
            log.debug("Just set captured piece {} back to {}.", getCapturedPiece(), getTo());
            chessboard.setCapturedPiece(localGameState.getCapturedPiece());
        } else {
        chessboard.setEmpty(getTo());
        log.debug("Just set {} to empty.", getTo());
        }
        log.error("Move {} just undone.", this);
    }
}