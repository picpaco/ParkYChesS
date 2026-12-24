package com.marcopiccionitraining.parkychess.model;

import com.marcopiccionitraining.parkychess.model.moves.Move;
import com.marcopiccionitraining.parkychess.model.pieces.Piece;
import com.marcopiccionitraining.parkychess.model.pieces.PieceNames;
import com.marcopiccionitraining.parkychess.model.pieces.PieceStatus;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

@Slf4j
public class LocalGameState {

    @Getter
    private final Board chessboard;

    @Getter
    private final Position blackKingPosition;

    @Getter
    private final Position whiteKingPosition;

    @Getter
    private final  List<Position> piecesPositions;

    @Getter
    private final PlayerColor currentPlayerColor;

    @Getter @Setter
    private Move lastExecutedMove;

    @Getter
    private final Piece capturedPiece;

    @Getter
    private final PieceStatus isBlackKingFlaggedAsHavingAlreadyMoved;

    @Getter
    private final PieceStatus isWhiteKingFlaggedAsHavingAlreadyMoved;

    @Getter
    private PieceStatus blackKingsideRookStatus;

    @Getter
    private PieceStatus whiteKingsideRookStatus;

    @Getter
    private PieceStatus blackQueensideRookStatus;

    @Getter
    private PieceStatus whiteQueensideRookStatus;

    @Getter
    private final boolean isBlackKingsideCastlingPossible;

    @Getter
    private final boolean isWhiteKingsideCastlingPossible;

    @Getter
    private final boolean isBlackQueensideCastlingPossible;

    @Getter
    private final boolean isWhiteQueensideCastlingPossible;

    @Getter
    private final Position pawnSkippedPosition;

    @Getter
    private final int halfMoveCounter;

    @Getter @Setter
    private long zobristKey;

    public LocalGameState(Board chessboard) {
        this.chessboard = chessboard;
        piecesPositions = chessboard.getPiecesPositions();
        currentPlayerColor = chessboard.getCurrentPlayerColor();
        blackKingPosition = chessboard.getBlackKingPosition();
        whiteKingPosition = chessboard.getWhiteKingPosition();
        lastExecutedMove = chessboard.getLastExecutedMove();
        capturedPiece = chessboard.getCapturedPiece();
        log.debug("Captured piece set to: {}", capturedPiece);
        log.debug("Situation: {}", chessboard);
        blackKingsideRookStatus = PieceStatus.UNKNOWN;
        whiteKingsideRookStatus = PieceStatus.UNKNOWN;
        blackQueensideRookStatus = PieceStatus.UNKNOWN;
        whiteQueensideRookStatus = PieceStatus.UNKNOWN;
        isBlackKingFlaggedAsHavingAlreadyMoved = (chessboard.getPiece(blackKingPosition)).getIsFlaggedAsHavingAlreadyMoved();
        isWhiteKingFlaggedAsHavingAlreadyMoved = (chessboard.getPiece(whiteKingPosition)).getIsFlaggedAsHavingAlreadyMoved();
        if (!(chessboard.isEmpty(new Position(0,7)))) {
            Piece piece = chessboard.getPiece(0, 7);
            if (piece.getName().equals(PieceNames.ROOK) && piece.getColor().equals(PlayerColor.BLACK)) {
                if(piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_MOVED_ALREADY)) {
                    blackKingsideRookStatus = PieceStatus.WAS_MOVED_ALREADY;
                } else {
                    blackKingsideRookStatus = PieceStatus.WAS_NEVER_MOVED;
                }
            }
        }
        if (!(chessboard.isEmpty(new Position(7, 7)))) {
            Piece piece = chessboard.getPiece(7, 7);
            if (piece.getName().equals(PieceNames.ROOK) && piece.getColor().equals(PlayerColor.WHITE)) {
                if(piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_MOVED_ALREADY)) {
                    whiteKingsideRookStatus = PieceStatus.WAS_MOVED_ALREADY;
                } else {
                    whiteKingsideRookStatus = PieceStatus.WAS_NEVER_MOVED;
                }
            }
        }
        if (!(chessboard.isEmpty(new Position(0, 0)))) {
            Piece piece = chessboard.getPiece(0, 0);
            if (piece.getName().equals(PieceNames.ROOK) && piece.getColor().equals(PlayerColor.BLACK)) {
                if(piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_MOVED_ALREADY)) {
                    blackQueensideRookStatus = PieceStatus.WAS_MOVED_ALREADY;
                } else {
                    blackQueensideRookStatus = PieceStatus.WAS_NEVER_MOVED;
                }
            }
        }
        if (!(chessboard.isEmpty(new Position(7, 0)))) {
            Piece piece = chessboard.getPiece(7, 0);
            if (piece.getName().equals(PieceNames.ROOK) && piece.getColor().equals(PlayerColor.WHITE)) {
                switch (piece.getIsFlaggedAsHavingAlreadyMoved()) {
                    case WAS_MOVED_ALREADY:
                        whiteQueensideRookStatus = PieceStatus.WAS_MOVED_ALREADY;
                        break;
                    case WAS_NEVER_MOVED:
                        whiteQueensideRookStatus = PieceStatus.WAS_NEVER_MOVED;
                        break;
                    case UNKNOWN:
                        whiteQueensideRookStatus = PieceStatus.UNKNOWN;
                        break;
                    default:
                        throw new IllegalStateException("Queenside rook status is not valid.");
                }
            }
        }
        isBlackKingsideCastlingPossible = chessboard.isBlackKingsideCastlingPossibleFromFEN();
        isBlackQueensideCastlingPossible = chessboard.isBlackQueensideCastlingPossibleFromFEN();
        isWhiteKingsideCastlingPossible = chessboard.isWhiteKingsideCastlingPossibleFromFEN();
        isWhiteQueensideCastlingPossible = chessboard.isWhiteQueensideCastlingPossibleFromFEN();
        pawnSkippedPosition = chessboard.getPawnSkippedPosition(chessboard.getCurrentPlayerColor());
        halfMoveCounter = chessboard.getHalfMoveCounter();
    }

    public boolean isBlackToMove() {
        return currentPlayerColor.equals(PlayerColor.BLACK);
    }

    public boolean isWhiteToMove() {
        return currentPlayerColor.equals(PlayerColor.WHITE);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof LocalGameState that)) return false;
        return Objects.equals(piecesPositions, that.piecesPositions) &&
                Objects.equals(currentPlayerColor, that.currentPlayerColor) &&
                Objects.deepEquals(lastExecutedMove, that.lastExecutedMove) &&
              //  Objects.deepEquals(capturedPiece, that.capturedPiece) &&
                whiteKingsideRookStatus.equals(that.whiteKingsideRookStatus) &&
                whiteQueensideRookStatus.equals(that.whiteQueensideRookStatus) &&
                blackKingsideRookStatus.equals(that.blackKingsideRookStatus) &&
                blackQueensideRookStatus.equals(that.blackQueensideRookStatus) &&
                isBlackKingsideCastlingPossible == that.isBlackKingsideCastlingPossible &&
                isWhiteKingsideCastlingPossible == that.isWhiteKingsideCastlingPossible &&
                isBlackQueensideCastlingPossible == that.isBlackQueensideCastlingPossible &&
                isWhiteQueensideCastlingPossible == that.isWhiteQueensideCastlingPossible &&
                isBlackKingFlaggedAsHavingAlreadyMoved.equals(that.isBlackKingFlaggedAsHavingAlreadyMoved) &&
                isWhiteKingFlaggedAsHavingAlreadyMoved.equals(that.isWhiteKingFlaggedAsHavingAlreadyMoved) &&
                Objects.deepEquals(pawnSkippedPosition, that.pawnSkippedPosition) &&
                halfMoveCounter == that.halfMoveCounter &&
                zobristKey == (that.zobristKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(piecesPositions, currentPlayerColor, lastExecutedMove, capturedPiece,
                isBlackKingFlaggedAsHavingAlreadyMoved, isWhiteKingFlaggedAsHavingAlreadyMoved,
                blackQueensideRookStatus, whiteQueensideRookStatus, whiteKingsideRookStatus, blackKingsideRookStatus,
                isBlackKingsideCastlingPossible, isWhiteKingsideCastlingPossible,
                isBlackQueensideCastlingPossible, isWhiteQueensideCastlingPossible,
                pawnSkippedPosition, halfMoveCounter, zobristKey);
    }

    @Override @NonNull
    public String toString(){
        @NonNull StringBuilder result = new StringBuilder("Pieces' positions: ");
        result.append(piecesPositions).append(";\n");
        result.append(currentPlayerColor).append(" moves next; ");
        result.append(PlayerColor.BLACK).append(" king moved? ").append(isBlackKingFlaggedAsHavingAlreadyMoved).append("; ");
        result.append(PlayerColor.WHITE).append(" king moved?  ").append(isWhiteKingFlaggedAsHavingAlreadyMoved).append("; ");
        result.append("Black ks_rook status? ").append(blackKingsideRookStatus);
        result.append("Black qs_rook status?  ").append(blackQueensideRookStatus);
        result.append("White ks_rook status?  ").append(whiteKingsideRookStatus);
        result.append("White qs_rook status? ").append(whiteQueensideRookStatus);
        result.append("Last move: ").append(lastExecutedMove).append("; ");
        result.append("Piece captured: ").append (capturedPiece != null ? capturedPiece : " None; ");
        result.append("; Castling rights: ");
        if (isWhiteKingsideCastlingPossible) {
            result.append('K');
        }
        if (isWhiteQueensideCastlingPossible) {
            result.append('Q');
        }
        if (isBlackKingsideCastlingPossible) {
            result.append('k');
        }
        if (isBlackQueensideCastlingPossible) {
            result.append('q');
        }
        if (!isBlackKingsideCastlingPossible && !isWhiteKingsideCastlingPossible &&
                !isBlackQueensideCastlingPossible && !isWhiteQueensideCastlingPossible){
            result.append('-');
        }
        result.append("; skip: ").append(pawnSkippedPosition != null ? pawnSkippedPosition.toString() : "- ");
        result.append("; zkey: ").append(zobristKey);
        result.append("; hmoves: ").append(halfMoveCounter);
        return result.toString();
    }
}