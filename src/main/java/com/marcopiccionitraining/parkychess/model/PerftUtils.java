package com.marcopiccionitraining.parkychess.model;

import com.marcopiccionitraining.parkychess.model.moves.DoublePawnMove;
import com.marcopiccionitraining.parkychess.model.moves.Move;
import com.marcopiccionitraining.parkychess.model.moves.MoveNames;
import com.marcopiccionitraining.parkychess.model.pieces.Piece;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class PerftUtils {

    private final ChessGame gameState;



    public PerftUtils (ChessGame gameState) {
        this.gameState = gameState;
    }
    /**
     * Compare the result of this function applied to your moves generator to the
     * established results at the various depths.
     * @param startingDepth initial depth of moves tree search.
     * @param currentDepth  intermediate depth which must be >= 0 and <= startingDepth.
     * @param stats statistics computed by move generator.
     * @return number of leaf nodes (legal moves) in a chess position.
     * @see "https://www.chessprogramming.org/Perft_Results"
     */
    public long perft (int startingDepth, int currentDepth, MoveGeneratorStatistics stats) {
        /*
        perft (0,0): white returns.

        perft (1,1): white makes move w1a; perft (1,0); black returns; white back to 1 with; undo move w1a;
        white returns.

        perft (2,2): white makes move w1a; perft (2,1); black makes move b2a perft (2, 0); white returns;
            back to 1 with black; undo move b2a; black returns; back to 2 with white; undo move w1a; white returns.

        perft (3,3):
         */
        log.error("{} entering perft at depth: {}",
                gameState.getChessboard().getCurrentPlayerColor(), currentDepth);
        assert startingDepth >= 0 : "Starting depth should be non-negative.";
        assert startingDepth <= Board.MAX_DEPTH : "Starting depth should not be greater than " + Board.MAX_DEPTH;
        assert currentDepth >= 0 : "Current depth should be non-negative.";
        assert currentDepth <= Board.MAX_DEPTH : "Current depth should not be greater than " + Board.MAX_DEPTH;
        long totalNumberOfNodes = 0;
        if (currentDepth == 0) {
            log.debug("Number of captures at current depth {}: {}", currentDepth, stats.getNumberOfCaptures());
            gameState.getChessboard().switchCurrentPlayerColor();
            log.error("{} transitioning from depth 0 to depth 1", gameState.getChessboard().getCurrentPlayerColor());
            return 1L;
        }
        List<Move> legalMovesForColor = gameState.getLegalMovesForColor(gameState.getChessboard().getCurrentPlayerColor());
        log.error("Legal moves for {} at depth {}: {}", gameState.getChessboard().getCurrentPlayerColor(),
                currentDepth, legalMovesForColor);
        long numberOfNodesFromPosition;
        for (Move legalMove : legalMovesForColor) {
            log.error("{} is about to make move {} at depth {}", gameState.getChessboard().getCurrentPlayerColor(),
                    legalMove, currentDepth);
            LocalGameState localGameStateBeforeMakeMove = new LocalGameState(gameState.getChessboard());
            Long zobristKeyBeforeMakeMove = gameState.getChessboard().getNewZobristKey(localGameStateBeforeMakeMove);
            log.debug("Local state before make move {}: {}", legalMove, localGameStateBeforeMakeMove);
            if (gameState.getChessboard().containsZobristKey(zobristKeyBeforeMakeMove)) {
                int numberOfOccurrences = gameState.getChessboard().getZobristValue(zobristKeyBeforeMakeMove);
                numberOfOccurrences++;
                log.debug("The current position has been reached {} times.", numberOfOccurrences);
                gameState.getChessboard().saveZobristEntry(zobristKeyBeforeMakeMove, numberOfOccurrences);
            } else {
                log.debug("The current position {} was never reached before.", gameState.getChessboard());
                gameState.getChessboard().saveZobristEntry(zobristKeyBeforeMakeMove, 1);
            }
            gameState.makeMove(legalMovesForColor, legalMove);
            log.error("{} is transitioning from depth {} to {}", gameState.getChessboard().
                    getCurrentPlayerColor(), currentDepth, currentDepth - 1);
            gameState.getChessboard().switchCurrentPlayerColor();
            numberOfNodesFromPosition = perft(startingDepth, currentDepth - 1, stats);
            totalNumberOfNodes = totalNumberOfNodes + numberOfNodesFromPosition;
            stats.addNumberOfCapturesPerDepth(currentDepth, stats.getNumberOfCaptures());
           // stats.addMoveNodes(legalMove.toString(), numberOfNodesFromPosition);
            log.error("1. Just added {} to {} hashmap at depth {}.",numberOfNodesFromPosition,
                    gameState.getChessboard().getCurrentPlayerColor(), currentDepth);
            log.debug("{} is about to undo move {} at depth {}", gameState.getChessboard().getCurrentPlayerColor(),
                    legalMove, currentDepth);
            gameState.undo(legalMove, localGameStateBeforeMakeMove);
         //   gameState.getChessboard().switchCurrentPlayerColor();
            LocalGameState localGameStateAfterUndo = new LocalGameState(gameState.getChessboard());
            Long zobristKeyAfterUndo = gameState.getChessboard().getNewZobristKey(localGameStateAfterUndo);
            assert localGameStateBeforeMakeMove.equals(localGameStateAfterUndo) :
                    "Local game state not restored correctly when undoing a previously made move." + "\nBefore:" +
                    localGameStateBeforeMakeMove + "\nAfter: " + localGameStateAfterUndo;
            if (startingDepth == currentDepth) {
                stats.addMoveNodes(legalMove.toString(), numberOfNodesFromPosition);
                log.error("2. Just added {} to {} hashmap at depth {}.",numberOfNodesFromPosition,
                        gameState.getChessboard().getCurrentPlayerColor(), currentDepth);
                log.trace("Number of captures at depth {}: {}", currentDepth, stats.getNumberOfCaptures());
                log.error("Partial moves map for {} at depth {}: {}", gameState.getChessboard().getCurrentPlayerColor(),
                    currentDepth, stats.getMovesMapAsString());
                log.trace("Number of checks at depth {}: {}", currentDepth, stats.getNumberOfChecks());
            }
        }
        stats.resetNumberOfCapturesAtDepth(currentDepth);
        log.error("{} is transitioning from depth: {} to {}",
                gameState.getChessboard().getCurrentPlayerColor(), currentDepth, currentDepth - 1);
        gameState.getChessboard().switchCurrentPlayerColor();
        return totalNumberOfNodes;
    }

    /**
     * Compare the result of this function applied to your moves generator to the
     * established result (e.g. computed by Stockfish) at the given depth.
     * @param depth initial depth of moves tree search.
     * @return number of leaf nodes (legal positions) for each legal move in a given chess position.
     * @see "https://www.chessprogramming.org/Perft_Results"
     */
    public long bulkPerft (int depth) {
        assert depth > 0 : "Depth should be strictly positive.";
        assert depth <= Board.MAX_DEPTH : "Depth should not be greater than " + Board.MAX_DEPTH;
        long totalNumberOfNodes = 0;
        List<Move> legalMovesForColor = gameState.getLegalMovesForColor (gameState.getChessboard().getCurrentPlayerColor());
        log.error("{} legal moves generated by {} at depth {}: {}", legalMovesForColor.size(),
                gameState.getChessboard().getCurrentPlayerColor(), depth, legalMovesForColor);
        long numberOfNodesFromPosition = legalMovesForColor.size();
        if (depth == 1) {
         //   gameState.getChessboard().suitchCurrentPlayerColor();
            return numberOfNodesFromPosition;
        }
        for (Move legalMove : legalMovesForColor) {
            log.error("{} is about to make move {} at depth {}",
                    gameState.getChessboard().getCurrentPlayerColor(), legalMove, depth);
            LocalGameState localGameStateBeforeMakeMove = new LocalGameState(gameState.getChessboard());
            Long zobristKeyBeforeMakeMove = gameState.getChessboard().getNewZobristKey(localGameStateBeforeMakeMove);
            log.debug("Local state before making move {}: {}", legalMove, localGameStateBeforeMakeMove);
            if (gameState.getChessboard().containsZobristKey(zobristKeyBeforeMakeMove)) {
                int numberOfOccurrences = gameState.getChessboard().getZobristValue(zobristKeyBeforeMakeMove);
                numberOfOccurrences++;
                log.debug("The current position has been reached {} times.", numberOfOccurrences);
                gameState.getChessboard().saveZobristEntry(zobristKeyBeforeMakeMove, numberOfOccurrences);
            } else {
                //log.error("The current position {} was never reached before.", gameState.getChessboard());
                log.debug("The current position was never reached before.");
                gameState.getChessboard().saveZobristEntry(zobristKeyBeforeMakeMove, 1);
            }
            gameState.makeMove(legalMovesForColor, legalMove);
        //    gameState.getChessboard().suitchCurrentPlayerColor();
            numberOfNodesFromPosition = bulkPerft(depth - 1);
            //gameState.getChessboard().suitchCurrentPlayerColor();
            totalNumberOfNodes = totalNumberOfNodes + numberOfNodesFromPosition;
            gameState.undo(legalMove, localGameStateBeforeMakeMove);
            LocalGameState localGameStateAfterUndo = new LocalGameState(gameState.getChessboard());
            Long zobristKeyAfterUndo = gameState.getChessboard().getNewZobristKey(localGameStateAfterUndo);
            log.debug("Local state after undoing move {}: {}", legalMove, localGameStateAfterUndo);
            assert localGameStateBeforeMakeMove.equals(localGameStateAfterUndo) :
                    "Local game state not restored correctly when undoing a previously made move." + "\nBefore:" +
                            localGameStateBeforeMakeMove + "\nAfter: " + localGameStateAfterUndo;
        }
        return totalNumberOfNodes;
    }
}