package com.marcopiccionitraining.parkychess.model.pieces;

import com.marcopiccionitraining.parkychess.model.Board;
import com.marcopiccionitraining.parkychess.model.PlayerColor;
import com.marcopiccionitraining.parkychess.model.Position;
import com.marcopiccionitraining.parkychess.model.moves.Move;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import java.util.List;
import java.util.Objects;

/**
 * Chess pieces representation.
 * @see com.marcopiccionitraining.parkychess.model.pieces.Bishop
 * @see com.marcopiccionitraining.parkychess.model.pieces.King
 * @see com.marcopiccionitraining.parkychess.model.pieces.Knight
 * @see com.marcopiccionitraining.parkychess.model.pieces.Pawn
 * @see com.marcopiccionitraining.parkychess.model.pieces.Queen
 * @see com.marcopiccionitraining.parkychess.model.pieces.Rook
 * @see com.marcopiccionitraining.parkychess.model.pieces
 */
@Slf4j
public abstract class Piece {

    @Getter
    final PlayerColor color;

    @Getter @Setter
    private PieceNames name;

    @Getter @Setter
    private PieceStatus isFlaggedAsHavingAlreadyMoved;

    @Getter
    private final int pieceId;

    public Piece(@NonNull PlayerColor color) {
        this.color = color;
        isFlaggedAsHavingAlreadyMoved = PieceStatus.UNKNOWN;
        pieceId = SequentialIdGenerator.getNextPieceId();
    }

    public abstract Piece copy();

    /**
     * A pseudolegal move includes all the positions the current piece can reach.
     * It does not consider that by moving the current piece can discover a check
     * to its own king. This will be taken into consideration in the checks for
     * move legality.
     * @param from Position used to compute the pseudolegal moves.
     * @param chessboard The chessboard.
     * @return a list of pseudolegal moves of the current piece located in from.
     */
    public abstract List<Move> getPseudoLegalMoves(@NonNull Position from, @NonNull Board chessboard);

    //TODO: FIXME for slider pieces and knight
    /**
     * Used to check if a(n enemy) piece can capture the opposite player color's king.
     * @param from (enemy) piece's position.
     * @param opponentColor opposite player color.
     * @param chessboard chessboard.
     * @return true if the (enemy) piece can capture the opposite player king.
     */
    public boolean canCaptureOpponentKing(@NonNull Position from
,                                          @NonNull PlayerColor opponentColor,
                                          @NonNull Board chessboard) {
        assert !(opponentColor.equals(getColor())) : "Opponent king's color (" + opponentColor +
                ") in the argument should not be the same as this piece's color: " + getColor();
        log.error("On {} there is a {} {}. Does any of its moves 'capture' the opponent's king?",
                from, chessboard.getPiece(from).color, chessboard.getPiece(from).name);
        List<Move> piecePseudolegalMoves = getPseudoLegalMoves(from, chessboard);
        log.error("pseudolegal moves (used instead of legal moves to speed-up checking " +
                "if any of the enemy pieces can capture the opponent's king): {}", piecePseudolegalMoves);
        for (Move move : piecePseudolegalMoves) {
            if (!(chessboard.isEmpty(move.getTo()))) {
                Piece targetPiece = chessboard.getPiece(move.getTo());
                if (!(targetPiece.getColor().equals(getColor()))) {
                    log.error("Piece at 'to' position must be of opposite color with respect to piece at from position");
                    if (targetPiece.getName().equals(PieceNames.KING)) {
                        log.error("Piece {}{} can capture {}'s king in {}", chessboard.getPiece(from), from,
                                opponentColor, move.getTo());
                        return true;
                    }
                }
            }
        }
        log.error("{} {} cannot capture opponent's {} king.", chessboard.getCurrentPlayerColor(),
                chessboard.getPiece(from), opponentColor);
        return false;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Piece piece)) return false;
        return piece.pieceId == pieceId;
      //  return hashCode() == piece.hashCode();
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, name, pieceId);
    }

    @Override
    public String toString() {
        return String.valueOf(toOneChar());
    }

    public char toOneChar() {
        if (color.equals(PlayerColor.BLACK)) {
            if (getName().equals(PieceNames.KNIGHT)) {
                return 'n';
            } else {
                return Character.toLowerCase(getName().toString().charAt(0));
            }
        } else {
            if (getName().equals(PieceNames.KNIGHT)) {
                return 'N';
            } else {
                return getName().toString().charAt(0);
            }
        }
    }
}