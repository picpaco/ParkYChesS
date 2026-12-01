package com.marcopiccionitraining.parkychess.model;

import com.marcopiccionitraining.parkychess.model.moves.Move;
import com.marcopiccionitraining.parkychess.model.pieces.Piece;
import com.marcopiccionitraining.parkychess.model.pieces.PieceNames;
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
    private final boolean isBlackKingFlaggedAsHavingAlreadyMoved;

    @Getter
    private final boolean isWhiteKingFlaggedAsHavingAlreadyMoved;

    @Getter
    private boolean isBlackKingsideRookFlaggedAsHavingAlreadyMoved;

    @Getter
    private boolean isWhiteKingsideRookFlaggedAsHavingAlreadyMoved;

    @Getter
    private boolean isBlackQueensideRookFlaggedAsHavingAlreadyMoved;

    @Getter
    private boolean isWhiteQueensideRookFlaggedAsHavingAlreadyMoved;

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
        isBlackKingFlaggedAsHavingAlreadyMoved = (chessboard.getPiece(blackKingPosition)).isFlaggedAsHavingAlreadyMoved();
        isWhiteKingFlaggedAsHavingAlreadyMoved = (chessboard.getPiece(whiteKingPosition)).isFlaggedAsHavingAlreadyMoved();
        if (!(chessboard.isEmpty(new Position(0,7)))) {
            Piece piece = chessboard.getPiece(0, 7);
            if (piece.getName().equals(PieceNames.ROOK) && piece.getColor().equals(PlayerColor.BLACK)) {
                isBlackKingsideRookFlaggedAsHavingAlreadyMoved = piece.isFlaggedAsHavingAlreadyMoved();
            }
        }
        if (!(chessboard.isEmpty(new Position(7, 7)))) {
            Piece piece = chessboard.getPiece(7, 7);
            if (piece.getName().equals(PieceNames.ROOK) && piece.getColor().equals(PlayerColor.WHITE)) {
                isWhiteKingsideRookFlaggedAsHavingAlreadyMoved = piece.isFlaggedAsHavingAlreadyMoved();
            }
        }
        if (!(chessboard.isEmpty(new Position(0, 0)))) {
            Piece piece = chessboard.getPiece(0, 0);
            if (piece.getName().equals(PieceNames.ROOK) && piece.getColor().equals(PlayerColor.BLACK)) {
                isBlackQueensideRookFlaggedAsHavingAlreadyMoved = piece.isFlaggedAsHavingAlreadyMoved();
            }
        }
        if (!(chessboard.isEmpty(new Position(7, 0)))) {
            Piece piece = chessboard.getPiece(7, 0);
            if (piece.getName().equals(PieceNames.ROOK) && piece.getColor().equals(PlayerColor.WHITE)) {
                isWhiteQueensideRookFlaggedAsHavingAlreadyMoved = piece.isFlaggedAsHavingAlreadyMoved();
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
                Objects.deepEquals(capturedPiece, that.capturedPiece) &&
                isWhiteKingsideRookFlaggedAsHavingAlreadyMoved ==
                        that.isWhiteKingsideRookFlaggedAsHavingAlreadyMoved &&
                isWhiteQueensideRookFlaggedAsHavingAlreadyMoved ==
                        that.isWhiteQueensideRookFlaggedAsHavingAlreadyMoved &&
                isBlackKingsideRookFlaggedAsHavingAlreadyMoved ==
                        that.isBlackKingsideRookFlaggedAsHavingAlreadyMoved &&
                isBlackQueensideRookFlaggedAsHavingAlreadyMoved ==
                        that.isBlackQueensideRookFlaggedAsHavingAlreadyMoved &&
                isBlackKingsideCastlingPossible == that.isBlackKingsideCastlingPossible &&
                isWhiteKingsideCastlingPossible == that.isWhiteKingsideCastlingPossible &&
                isBlackQueensideCastlingPossible == that.isBlackQueensideCastlingPossible &&
                isWhiteQueensideCastlingPossible == that.isWhiteQueensideCastlingPossible &&
                isBlackKingFlaggedAsHavingAlreadyMoved == that.isBlackKingFlaggedAsHavingAlreadyMoved &&
                isWhiteKingFlaggedAsHavingAlreadyMoved == that.isWhiteKingFlaggedAsHavingAlreadyMoved &&
                Objects.deepEquals(pawnSkippedPosition, that.pawnSkippedPosition) &&
                halfMoveCounter == that.halfMoveCounter &&
                zobristKey == (that.zobristKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(piecesPositions, currentPlayerColor, lastExecutedMove, capturedPiece,
                isBlackKingFlaggedAsHavingAlreadyMoved, isWhiteKingFlaggedAsHavingAlreadyMoved,
                isBlackQueensideRookFlaggedAsHavingAlreadyMoved, isWhiteQueensideRookFlaggedAsHavingAlreadyMoved,
                isWhiteKingsideRookFlaggedAsHavingAlreadyMoved, isBlackKingsideRookFlaggedAsHavingAlreadyMoved,
                isBlackKingsideCastlingPossible, isWhiteKingsideCastlingPossible,
                isBlackQueensideCastlingPossible, isWhiteQueensideCastlingPossible,
                pawnSkippedPosition, halfMoveCounter, zobristKey);
    }

    @Override @NonNull
    public String toString(){
        @NonNull StringBuilder result = new StringBuilder("Pieces' positions: ");
        result.append(piecesPositions).append(";\n");
        result.append(currentPlayerColor).append(" moves next; ");
        result.append(PlayerColor.BLACK).append(" king moved?");
        result.append(isBlackKingFlaggedAsHavingAlreadyMoved ? " Yes " : " No; ");
        result.append(PlayerColor.WHITE).append(" king moved?");
        result.append(isWhiteKingFlaggedAsHavingAlreadyMoved ? " Yes " : " No; ");
        result.append("Black ks_rook moved?");
        result.append(isBlackKingsideRookFlaggedAsHavingAlreadyMoved ? " Yes " : " No; ");
        result.append("Black qs_rook moved?");
        result.append(isBlackQueensideRookFlaggedAsHavingAlreadyMoved ? " Yes; " : " No; ");
        result.append("White ks_rook moved?");
        result.append(isWhiteKingsideRookFlaggedAsHavingAlreadyMoved ? " Yes; " : " No; ");
        result.append("\nWhite qs_rook moved?");
        result.append(isWhiteQueensideRookFlaggedAsHavingAlreadyMoved ? " Yes;  " : " No; ");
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