package com.marcopiccionitraining.parkychess.model.moves;

import com.marcopiccionitraining.parkychess.model.Board;
import com.marcopiccionitraining.parkychess.model.LocalGameState;
import com.marcopiccionitraining.parkychess.model.PlayerColor;
import com.marcopiccionitraining.parkychess.model.pieces.PieceNames;
import com.marcopiccionitraining.parkychess.model.Position;
import com.marcopiccionitraining.parkychess.model.pieces.Piece;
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
        log.error("Piece that moves is {}", pieceThatMoves);
        pieceThatMoves.setFlaggedAsHavingAlreadyMoved(true);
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
            log.error("Is {} king flagged as having already moved? {}", pieceThatMoves.getColor(),
                    pieceThatMoves.isFlaggedAsHavingAlreadyMoved());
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
        log.debug("Piece has already moved? {}", pieceThatMoves.isFlaggedAsHavingAlreadyMoved());
        log.debug("Chessboard after executing {}: {}", this, chessboard);
        log.debug ("Just executed {}.", this);
        log.debug("{} should be empty: {}. On {} there should be a {}.",
                getFrom(), chessboard.isEmpty(getFrom()), getTo(), chessboard.getPiece(getTo()));
        return isCaptureOrPawnMove;
    }

    @Override
    public void undo (@NonNull Board chessboard, @NonNull LocalGameState localGameState) {
        log.error("Undoing standard move {}{}", getFrom(), getTo());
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
        log.error("Just set {} back to {}.", capturingPiece, getFrom());
        if (capturingPiece.getName().equals(PieceNames.KING)) {
            if (capturingPiece.getColor().equals(PlayerColor.WHITE)) {
                //chessboard.setWhiteKingPosition(localGameState.getChessboard().getKingPosition(PlayerColor.WHITE));
                chessboard.setWhiteKingPosition(getFrom());
                log.debug("White King position just set to {}.", getFrom());
                capturingPiece.setFlaggedAsHavingAlreadyMoved(localGameState.isWhiteKingFlaggedAsHavingAlreadyMoved());
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(localGameState.isWhiteQueensideCastlingPossible());
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(localGameState.isWhiteKingsideCastlingPossible());
            }  else  {
                //chessboard.setBlackKingPosition(localGameState.getChessboard().getKingPosition(PlayerColor.BLACK));
                chessboard.setBlackKingPosition(getFrom());
                log.debug("Black King position just set to {}.", getFrom());
                capturingPiece.setFlaggedAsHavingAlreadyMoved(localGameState.isBlackKingFlaggedAsHavingAlreadyMoved());
                chessboard.setBlackQueensideCastlingPossibleFromFEN(localGameState.isBlackQueensideCastlingPossible());
                chessboard.setBlackKingsideCastlingPossibleFromFEN(localGameState.isBlackKingsideCastlingPossible());
            }
            log.error("Is {} king flagged as having already moved? {}", capturingPiece.getColor(),
                    capturingPiece.isFlaggedAsHavingAlreadyMoved());
        }
        if (capturingPiece.getName().equals(PieceNames.ROOK)) {
            if (capturingPiece.getColor().equals(PlayerColor.WHITE)) {
                if(Objects.equals(capturingPiece, chessboard.getPiece(7, 7))) {
                    capturingPiece.setFlaggedAsHavingAlreadyMoved(localGameState.isWhiteKingsideRookFlaggedAsHavingAlreadyMoved());
                } else if(Objects.equals(capturingPiece, chessboard.getPiece(7, 0))) {
                    capturingPiece.setFlaggedAsHavingAlreadyMoved(localGameState.isWhiteQueensideRookFlaggedAsHavingAlreadyMoved());
                }
            } else{
                if(Objects.equals(capturingPiece, chessboard.getPiece(0, 7))) {
                    capturingPiece.setFlaggedAsHavingAlreadyMoved(localGameState.isBlackKingsideRookFlaggedAsHavingAlreadyMoved());
                } else if(Objects.equals(capturingPiece, chessboard.getPiece(0, 0))) {
                    capturingPiece.setFlaggedAsHavingAlreadyMoved(localGameState.isBlackQueensideRookFlaggedAsHavingAlreadyMoved());
                }
            }
        }
//        assert chessboard.isEmpty(getTo()) : "The 'to' position {} should be empty now.";
        if (getCapturedPiece() != null) {
            chessboard.setPiece(getCapturedPiece(), getTo());
            log.error("Just set captured piece {} back to {}.", getCapturedPiece(), getTo());
            chessboard.setCapturedPiece(localGameState.getCapturedPiece());
        } else {
        chessboard.setEmpty(getTo());
        log.error("Just set {} to empty.", getTo());
        }
        log.error("Chessboard after undoing {}: {}", this, chessboard);
    }
}