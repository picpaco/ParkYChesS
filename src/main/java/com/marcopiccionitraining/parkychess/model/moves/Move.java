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
        log.error("Checking if move {} is legal for {}:", this, chessboard.getCurrentPlayerColor());
        LocalGameState localGameState = new LocalGameState(chessboard);
        execute(chessboard);
        assert !(chessboard.isEmpty(to)) : "There should be a piece on the 'to' square " + to;
        if(chessboard.isPlayerInCheck(chessboard.getPiece(getTo()).getColor())) {
            log.error("Player {} is in check.", chessboard.getPiece(getTo()).getColor());
            undo (chessboard, localGameState);
            return false;
        }
      /*  Piece pieceMoved = chessboard.getPiece(to);
        PlayerColor opponentColor = PlayerColor.getOpponentColor(pieceMoved.getColor());
        log.debug("Opponent's color: {}", opponentColor);
        List<Position> opponentPiecesPositions = chessboard.getPiecesPositionsForColor(opponentColor);
        log.debug("Current player color: {}", chessboard.getCurrentPlayerColor());
        for (Position opponentPiecePosition : opponentPiecesPositions) {
            Piece opponentPiece = chessboard.getPiece(opponentPiecePosition);
            log.debug("Opponent piece: {}", opponentPiece);
            if (opponentPiece.canCaptureOpponentKing(opponentPiecePosition,
                    chessboard.getCurrentPlayerColor(), chessboard)) {
                undo (chessboard, localGameState);
                return false;
            }*/
          //  undo (chessboard, localGameState);
       // }
      //  log.trace("Invoking undo dynamically (in one of the descendants)");
        undo (chessboard, localGameState);
        assert !(chessboard.isEmpty(from)) : "The 'from' square of " + name + " should not be empty.";
        log.debug("Move {} undone.", this);
        log.error("Player {} is not in check.", chessboard.getCurrentPlayerColor());
        return true;
     //       if (!(chessboard.isEmpty(opponentPiecePosition))) {
       //         if (!((opponentPiece.getColor()).equals((chessboard.getPiece(from)).getColor()))) {
         //           opponentPiecePseudolegalMoves.add(new StandardMove(from, opponentPiecePosition));
           //         break;
            //    }
            //    if (opponentPiece.getName().equals(PieceNames.PAWN)) {
                    //TODO see if Pawn.canCaptureOpponentKing can be applied.
             //       Pawn opponentPawn = (Pawn)opponentPiece;
               //     opponentPiecePseudolegalMoves.addAll (opponentPawn.
                 //           getPseudolegalCaptureMovesAndPromotions(opponentPiecePosition, chessboard));
            //    }
            //    if (opponentPiece.getName().equals(PieceNames.KING)) {
            //        //TODO see if king.canCaptureOpponentKing can be applied.
             //       King opponentKing = (King) opponentPiece;
             //       opponentPiecePseudolegalMoves.addAll(opponentKing.getPseudoLegalMoves(opponentPiecePosition, chessboard));
             //   } else {
             //       opponentPiecePseudolegalMoves.addAll(opponentPiece.getPseudoLegalMoves(opponentPiecePosition, chessboard));
             //   }
              //  opponentPiecePseudolegalMoves.add(new StandardMove(from, opponentPiecePosition));
           // } else {
             //   log.error("For opponent's piece {}, get its pseudolegal moves: {}, ",opponentPiece, opponentPiecePseudolegalMoves);
             //   log.info("Pawn advances of one and two steps are excluded because they are not captures.");
         //   for (Move opponentPieceMove : opponentPiecePseudolegalMoves) {
           //     log.debug("If the 'to' position of an opponent's pseudolegal move is the same as ");
          //      log.debug(" the friendly king's current position, then this is NOT a legal move.");
            //    log.error("Analyzing {}'s move {} {} ", opponentPiece.getColor(), opponentPieceMove.name, opponentPieceMove);
            //    log.debug("{} king is in {}", pieceMoved.getColor(), chessboard.getKingPosition(pieceMoved.getColor()));
             //   if (opponentPieceMove.to.equals(chessboard.getKingPosition(pieceMoved.getColor()))) {
              //          isLegalFlag = false;
               //         break outerLoop;
               // }
           // }
     //   log.error("Move {} is {}", this, (isLegalFlag ? "legal." : "not legal."));
   //     undo (chessboard, localGameState);
   //     assert !(chessboard.isEmpty(from)) : "The 'from' square of " + name + " should not be empty.";
   //     log.error("Move {} undone.", this);
   //     return true;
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