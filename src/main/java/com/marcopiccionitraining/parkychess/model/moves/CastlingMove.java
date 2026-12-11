package com.marcopiccionitraining.parkychess.model.moves;

import com.marcopiccionitraining.parkychess.model.*;
import com.marcopiccionitraining.parkychess.model.pieces.King;
import com.marcopiccionitraining.parkychess.model.pieces.PieceNames;
import com.marcopiccionitraining.parkychess.model.pieces.Rook;
import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public class CastlingMove extends Move {

    private final Direction kingCastlingSide;
    @Getter
    private final Position rookFromPosition;
    @Getter
    private final Position rookToPosition;
    @Getter
    private StandardMove kingStandardMove;
    @Getter
    private StandardMove rookStandardMove;

    public CastlingMove(@NonNull MoveNames moveName, @NonNull Position kingFromPosition) {
        assert moveName.equals(MoveNames.KINGSIDE_CASTLE) || moveName.equals(MoveNames.QUEENSIDE_CASTLE) :
                "The allowed names for this move are: KINGSIDE_CASTLE and QUEENSIDE_CASTLE";
        assert (kingFromPosition.getRow() == 0 || kingFromPosition.getRow() == 7) &&
                (kingFromPosition.getColumn() == 4) : "The king cannot perform move " + moveName +
                " because it is mispositioned: " + kingFromPosition;
        setName(moveName);
        setFrom(kingFromPosition);
        if (getName().equals(MoveNames.KINGSIDE_CASTLE)) {
            kingCastlingSide = Direction.EAST;
            setTo(new Position(kingFromPosition.getRow(), 6));
            rookFromPosition = new Position(kingFromPosition.getRow(), 7);
            rookToPosition = new Position(kingFromPosition.getRow(), 5);
        } else {
            kingCastlingSide = Direction.WEST;
            setTo(new Position(kingFromPosition.getRow(), 2));
            rookFromPosition = new Position(kingFromPosition.getRow(), 0);
            rookToPosition = new Position(kingFromPosition.getRow(), 3);
        }
        assert Objects.equals(getFrom(), kingFromPosition) : "The king's from position (constructor arg) " +
                kingFromPosition + " and the castling move 'from' field " + getFrom() + " must correspond.";
        log.debug("Move {} created.", moveName);
    }

    @Override
    public boolean execute(@NonNull Board chessboard) {
        assert (chessboard.getPiece(getFrom()).getName()).equals(PieceNames.KING) :
                "There should be a king in the from position";
        assert (chessboard.getPiece(rookFromPosition).getName()).equals(PieceNames.ROOK) :
                "There should be a rook in the rookFrom position";
        log.error("Executing castling move {}.", getName());
        log.error("Before castling execution: king is in {}; rook is in {}.", getFrom(), rookFromPosition);
        log.error("Executing castling part 1 (king move) from {} to {}...", getFrom(), getTo());
        King king = (King)(chessboard.getPiece(getFrom()));
        chessboard.setPiece(king, getTo());
        chessboard.setEmpty(getFrom());
        king.setFlaggedAsHavingAlreadyMoved(true);
        log.error("Executing castling part 2 (rook move) from {} to {}...", rookFromPosition, rookToPosition);
        Rook rook = (Rook)(chessboard.getPiece(rookFromPosition));
        chessboard.setPiece(rook, rookToPosition);
        chessboard.setEmpty(rookFromPosition);
        rook.setFlaggedAsHavingAlreadyMoved(true);
        if (getName().equals(MoveNames.KINGSIDE_CASTLE)) {
            if (chessboard.getCurrentPlayerColor().equals(PlayerColor.BLACK)){
                log.error("blackKingsideCastlingPossibleFromFEN = {}", chessboard.isBlackKingsideCastlingPossibleFromFEN());
                chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                chessboard.setBlackKingPosition(getTo());
            } else {
                log.error("whiteKingsideCastlingPossibleFromFEN = {}", chessboard.isWhiteKingsideCastlingPossibleFromFEN());
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                chessboard.setWhiteKingPosition(getTo());
            }
        }
        if (getName().equals(MoveNames.QUEENSIDE_CASTLE)) {
            if ((chessboard.getCurrentPlayerColor().equals(PlayerColor.BLACK))) {
                chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                chessboard.setBlackKingPosition(getTo());
            } else {
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
                chessboard.setWhiteKingPosition(getTo());
            }
        }
        log.error("{} executed.", getName());
        return false;
    }

    @Override
    public void undo(@NonNull Board chessboard, LocalGameState localGameState) {
        assert chessboard.isEmpty(rookFromPosition) : "Original rook's 'from' position should be empty before undoing this move.";
        assert chessboard.isEmpty(getFrom()) : "Original king's 'from' position should be empty before undoing this move.";
        log.error("Before castling undo: king is on {}; rook is on {}.", getTo(), rookToPosition);
        Rook rook = (Rook) chessboard.getPiece(rookToPosition);
        King king = (King)chessboard.getPiece(getTo());
        log.error("Undoing {} move {}. Has king moved already? {}", king.getColor(), this.getName(),
                king.isFlaggedAsHavingAlreadyMoved());
        chessboard.setPiece(king, getFrom());
        king.setFlaggedAsHavingAlreadyMoved(false);
        chessboard.setEmpty(getTo());
        chessboard.setPiece(rook, rookFromPosition);
        if (getName().equals(MoveNames.KINGSIDE_CASTLE)) {
            if (rook.getColor().equals(PlayerColor.BLACK)) {
                chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
                rook.setFlaggedAsHavingAlreadyMoved(localGameState.isBlackKingsideRookFlaggedAsHavingAlreadyMoved());
            } else {
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
                rook.setFlaggedAsHavingAlreadyMoved(localGameState.isWhiteKingsideRookFlaggedAsHavingAlreadyMoved());
            }
        }
        if (getName().equals(MoveNames.QUEENSIDE_CASTLE)) {
            if (rook.getColor().equals(PlayerColor.BLACK)) {
                chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                rook.setFlaggedAsHavingAlreadyMoved(localGameState.isBlackQueensideRookFlaggedAsHavingAlreadyMoved());
            } else {
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
                rook.setFlaggedAsHavingAlreadyMoved(localGameState.isWhiteQueensideRookFlaggedAsHavingAlreadyMoved());
            }
        }
        chessboard.setEmpty(rookToPosition);
        chessboard.setBlackKingPosition(localGameState.getBlackKingPosition());
        chessboard.setWhiteKingPosition(localGameState.getWhiteKingPosition());
        log.error("After castling undo: king is in {}; rook is in {}.", getFrom(), rookFromPosition);
    }

    /**
     * Conditions that must hold in order to declare a castling move legal:
     * // Castling must be a pseudolegal move, that is:
     * // -- Castling must be allowed by FEN,
     * // or
     * // -- King and rook should be in their home square and
     * //    King and rook must have not moved before, and
     * //    Path between king and rook must be free of pieces;
     * // and (in addition to being a pseudolegal move):
     * // King must not be under check.
     * // The path between king and rook must not be under check.
     */
    @Override
    public boolean isLegal(@NonNull Board chessboard) {
        PlayerColor kingColor = (chessboard.getPiece(getFrom())).getColor();
//        assert kingColor.equals(chessboard.getCurrentPlayerColor()) :
  //              "The castling king's color has to be equal to the current player color.";
        log.error("Checking if castling move {} is legal:", this);
        if (chessboard.isPlayerInCheck(kingColor)) {
            log.error("{} for {} is illegal when under check).", getName(), kingColor);
            return false;
        }
        assert !(chessboard.isEmpty(getFrom())) : "There must be a piece in " + getFrom();
        log.debug("kingCastlingSide: {}", kingCastlingSide);
        King king = (King)(chessboard.getPiece(getFrom()));
        Rook rook = (Rook)chessboard.getPiece(getRookFromPosition());
     //   LocalGameState localGameState1 = new LocalGameState(chessboard);
     //   LocalGameState localGameState = new LocalGameState(chessboard);
        Position firstCastlingKingStep = getFrom().stepTowardsDirection(kingCastlingSide);
        chessboard.setPiece(king, firstCastlingKingStep);
        //StandardMove kingStep1 = new StandardMove(getFrom(), firstCastlingKingStep);
        //kingStep1.execute(chessboard);
        if (chessboard.isPlayerInCheck(kingColor)) {
            log.error("{} is illegal because {} king would be in check on the 1st castling step.",
                    getName(), kingColor);
            //kingStep1.undo(chessboard, localGameState1);
            chessboard.setPiece(king, getFrom());
            chessboard.setEmpty(firstCastlingKingStep);
            king.setFlaggedAsHavingAlreadyMoved(false);
            return false;
        }
      //  Position secondCastlingKingStep = firstCastlingKingStep.stepTowardsDirection(kingCastlingSide);
        chessboard.setPiece(king, getTo());
        chessboard.setEmpty(firstCastlingKingStep);
        chessboard.setPiece(rook, rookToPosition);
        chessboard.setEmpty(rookFromPosition);
        if (chessboard.isPlayerInCheck(kingColor)) {
            log.error("{} is illegal because {} king would be in check on the 2nd castling step.",
                    getName(), kingColor);
            king.setFlaggedAsHavingAlreadyMoved(false);
            chessboard.setPiece(king, getFrom());
            chessboard.setEmpty(getTo());
            chessboard.setPiece(rook, rookFromPosition);
            chessboard.setEmpty(rookToPosition);
            return false;
        }
        chessboard.setPiece(king, getFrom());
        chessboard.setEmpty(getTo());
        chessboard.setPiece(rook, rookFromPosition);
        chessboard.setEmpty(rookToPosition);
        log.error("{} is legal.", getName());
        return true;
    }
}