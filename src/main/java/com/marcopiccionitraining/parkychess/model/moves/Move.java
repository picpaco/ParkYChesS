package com.marcopiccionitraining.parkychess.model.moves;

import com.marcopiccionitraining.parkychess.model.*;
import com.marcopiccionitraining.parkychess.model.pieces.King;
import com.marcopiccionitraining.parkychess.model.pieces.Pawn;
import com.marcopiccionitraining.parkychess.model.pieces.Piece;
import com.marcopiccionitraining.parkychess.model.pieces.PieceNames;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
public abstract class Move implements Command {
    @Getter @Setter
    private @NonNull Position from;
    @Getter @Setter
    private @NonNull Position to;
    @Getter @Setter
    private MoveNames name;
    @Getter @Setter
    private Piece capturedPiece;

    public boolean old_IsLegal (@NonNull Board chessboard) {
        //     assert (chessboard.getPiece(from).getColor()).equals(chessboard.getCurrentPlayerColor()) :
        //           "The color of the piece embedded by this move (" + chessboard.getPiece(from).getColor() +
        //                 ") has to be equal to the current player color (" + chessboard.getCurrentPlayerColor() + ").";
        assert !(chessboard.isEmpty(from)) : "There must be a piece on the 'from' square " + from;
        //  PlayerColor opponentColor = PlayerColor.getOpponentColor(chessboard.getCurrentPlayerColor());
        log.error("Checking if move {} is legal for {}:", this, chessboard.getCurrentPlayerColor());
        LocalGameState localGameState = new LocalGameState(chessboard);
        execute(chessboard);
        assert !(chessboard.isEmpty(to)) : "There should be a piece on the 'to' square " + to;
        if (chessboard.isPlayerInCheck(chessboard.getPiece(getTo()).getColor())) {
            log.error("Player {} is in check.", chessboard.getPiece(getTo()).getColor());
            undo(chessboard, localGameState);
            return false;
        }
    return true;
    }

    public boolean isLegal (@NonNull Board chessboard) {
        //     assert (chessboard.getPiece(from).getColor()).equals(chessboard.getCurrentPlayerColor()) :
        //           "The color of the piece embedded by this move (" + chessboard.getPiece(from).getColor() +
        //                 ") has to be equal to the current player color (" + chessboard.getCurrentPlayerColor() + ").";
        assert !(chessboard.isEmpty(from)) : "There must be a piece on the 'from' square " + from;
        //  PlayerColor opponentColor = PlayerColor.getOpponentColor(chessboard.getCurrentPlayerColor());
        log.debug("Checking if move {} is legal for {}:", this, chessboard.getCurrentPlayerColor());
        LocalGameState localGameState = new LocalGameState(chessboard);
        execute(chessboard);
        assert !(chessboard.isEmpty(to)) : "There should be a piece on the 'to' square " + to;
        if(chessboard.isPlayerInCheck(chessboard.getPiece(getTo()).getColor())) {
            log.debug("{} player is in check.", chessboard.getPiece(getTo()).getColor());
            undo (chessboard, localGameState);
            return false;
        }
        undo (chessboard, localGameState);
        assert !(chessboard.isEmpty(from)) : "The 'from' square of " + name + " should not be empty.";
        log.debug("Move {} undone.", this);
        log.debug("Player {} is not in check.", chessboard.getCurrentPlayerColor());
        return true;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Move move)) return false;
        return Objects.equals(from, move.from) && Objects.equals(to, move.to) && Objects.equals(name, move.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to, name);
    }

    @Override
    public String toString() {
        return name + " " + from + to;
    }

    public abstract boolean execute (Board chessboard);

    public abstract void undo (Board chessboard, LocalGameState localGameState);
}