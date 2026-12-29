package com.marcopiccionitraining.parkychess;

import com.marcopiccionitraining.parkychess.model.*;
import com.marcopiccionitraining.parkychess.model.moves.Move;
import com.marcopiccionitraining.parkychess.model.moves.StandardMove;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static com.marcopiccionitraining.parkychess.model.utils.FENPositions.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests known drawing and checkmate board states,
 * including those present in the initial position.
 */
@Slf4j
@SpringBootTest
public class EndOfGameTests {

    @Test
    void test_010_NoCheckersAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_SIMPLEST_PLAYABLE_BLACK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(0, gameState.getChessboard().getCheckerPieces().size(),
                "There should be no checkers.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_020_OneBlackPawnCheckerAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_BLACK_PAWN_CHECK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be one checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_030_OneWhitePawnCheckerAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_WHITE_PAWN_CHECK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be one checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_040_OneWhiteRookCheckerAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_CHECK_WHITE_ROOK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_050_OneBlackRookCheckerAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_CHECK_BLACK_ROOK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_060_OneWhiteKnightCheckerAtGameStart() {
        ChessGame gameState = new ChessGame(FEN_WHITE_KNIGHT_CHECK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_070_OneBlackKnightCheckerAtGameStart() {
        ChessGame gameState = new ChessGame(FEN_BLACK_KNIGHT_CHECK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_080_OneWhiteBishopCheckerAtGameStart() {
        ChessGame gameState = new ChessGame(FEN_WHITE_KNIGHT_CHECK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_090_OneBlackBishopCheckerAtGameStart() {
        ChessGame gameState = new ChessGame(FEN_WHITE_KNIGHT_CHECK);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_0100_OneWhiteQueenCheckerAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_CHECK_WHITE_QUEEN);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_0110_OneBlackQueenCheckerAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_CHECK_BLACK_QUEEN);
        log.error("Chessboard: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertFalse(gameState.isGameOver(), "Game should not be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.UNDEFINED, (gameState.getGameResult().winner()),
                "Winner should be undefined.");
        assertEquals(GameEndReason.UNDEFINED, gameState.getGameResult().gameEndReason(),
                "Game end reason should be undefined");
    }

    @Test
    void test_0120_OneCheckerMateKnightBishopAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_MATE_KNIGHT_BISHOP_VS_KING);
        log.error("Current board situation: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.BLACK, (gameState.getGameResult().winner()),
                "Winner should be black.");
        assertEquals(GameEndReason.CHECKMATE, gameState.getGameResult().gameEndReason(),
                "Game end reason should be checkmate.");
    }

    @Test
    void test_0130_TwoCheckersMateByKnightRookAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_BLACK_DOUBLE_CHECK_MATE_BY_WHITE_KNIGHT_AND_ROOK);
        log.error("Current board situation: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        assertEquals(2, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 2 checkers.");
        assertEquals(PlayerColor.WHITE, (gameState.getGameResult().winner()), "Winner should be White.");
        assertEquals(GameEndReason.CHECKMATE, gameState.getGameResult().gameEndReason(),
                "Game end reason should be checkmate");
    }

    @Test
    void test_0140_BackRankCheckmateAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_MATE_ROOK_VS_KING_IN_CORRIDOR_OF_PAWNS);
        log.error("Current board situation: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.WHITE, (gameState.getGameResult().winner()), "Winner should be White.");
        assertEquals(GameEndReason.CHECKMATE, gameState.getGameResult().gameEndReason(),
                "Game end reason should be checkmate");
    }

    @Test
    void test_0150_KnightBishopCheckmateAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_ON_THE_BOARD_MATE_KNIGHT_BISHOP_VS_KING);
        log.error("Current board: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.BLACK, (gameState.getGameResult().winner()),
                "Winner should be Black.");
        assertEquals(GameEndReason.CHECKMATE, gameState.getGameResult().gameEndReason(),
                "Game end reason should be checkmate");
    }

    @Test
    void test_0160_TwoBishopsCheckmateAtFENPositionStart() {
        ChessGame gameState = new ChessGame(FEN_ON_THE_BOARD_MATE_TWO_BISHOPS_VS_KING);
        log.error("Current board: {}", gameState.getChessboard());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        assertEquals(1, gameState.getChessboard().getCheckerPieces().size(),
                "There should be 1 checker.");
        assertEquals(PlayerColor.BLACK, (gameState.getGameResult().winner()),
                "Winner should be Black.");
        assertEquals(GameEndReason.CHECKMATE, gameState.getGameResult().gameEndReason(),
                "Game end reason should be checkmate");
    }

    @Test
    void endOfGameWithStalemateOnTheBoardForBlack(){
        ChessGame gameState = new ChessGame(FEN_STALEMATE_WHITE_QUEEN_VS_KING);
        log.error("Current board situation: {} Move to: {}", gameState.getChessboard(),
            gameState.getChessboard().getCurrentPlayerColor());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        assertEquals(GameEndReason.STALEMATE_DRAW, gameState.getGameResult().gameEndReason(),
            "Game end reason should be draw by stalemate");
        assertEquals(PlayerColor.GRAY, (gameState.getGameResult().winner()),
                "Winner should be undetermined.");
    }

    @Test
    void endOfGameWithStalemateOnTheBoardForWhite() {
        ChessGame gameState = new ChessGame(FEN_STALEMATE_BLACK_ROOK_KNIGHT_VS_KING);
        log.error("Board: {} Move to: {}", gameState.getChessboard(), gameState.getChessboard().getCurrentPlayerColor());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        assertEquals(GameEndReason.STALEMATE_DRAW, gameState.getGameResult().gameEndReason(),
                "Game end reason should be draw by stalemate");
        assertEquals(PlayerColor.GRAY, (gameState.getGameResult().winner()),
                "Winner should be undetermined.");
    }

    @Test
    void endOfGameWithInsufficientMaterialKingVsKing() {
        ChessGame gameState = new ChessGame(FEN_KINGS_ONLY);
        log.error("Board: {} Move to: {}", gameState.getChessboard(), gameState.getChessboard().getCurrentPlayerColor());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        String expectedMessage = "Insufficient material draw";
        String actualMessage = gameState.getGameResult().gameEndReason().toString();
        assertEquals(expectedMessage, actualMessage,
                "Game end reason should be insufficient material.");
        assertEquals(PlayerColor.GRAY, (gameState.getGameResult().winner()),
                "Winner should be undetermined.");
    }

    @Test
    void endGameWithInsufficientMaterialKingVsKingAndBishop() {
        ChessGame gameState = new ChessGame(FEN_WHITE_BISHOP_C1_NO_CHECK_POSITION);
        log.error("Board: {} Move to: {}", gameState.getChessboard(), gameState.getChessboard().getCurrentPlayerColor());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        String expectedMessage = "Insufficient material draw";
        String actualMessage = gameState.getGameResult().gameEndReason().toString();
        assertEquals(expectedMessage, actualMessage,
                "Game end reason should be insufficient material draw.");
    }

    @Test
    void endGameWithInsufficientMaterialKingVsKingAndKnight() {
        ChessGame gameState = new ChessGame(FEN_WHITE_KNIGHT_CHECK_POSITION);
        log.error("Board: {} Move to: {}", gameState.getChessboard(), gameState.getChessboard().getCurrentPlayerColor());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        String expectedMessage = "Insufficient material draw";
        String actualMessage = gameState.getGameResult().gameEndReason().toString();
        assertEquals(expectedMessage, actualMessage,
                "Game end reason should be insufficient material draw.");
    }

    @Test
    void endGameWithInsufficientMaterialKingVsKingAnd2Knights() {
        ChessGame gameState = new ChessGame(FEN_2_BLACK_KNIGHTS_CHECK_POSITION);
        log.error("Board: {} Move to: {}", gameState.getChessboard(), gameState.getChessboard().getCurrentPlayerColor());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        String expectedMessage = "Insufficient material draw";
        String actualMessage = gameState.getGameResult().gameEndReason().toString();
        assertEquals(expectedMessage, actualMessage,
                    "Game end reason should be insufficient material draw.");
    }

    @Test
    void endGameWithInsufficientMaterialKingVsKingAnd2Bishops() {
        ChessGame gameState = new ChessGame(FEN_WHITE_BISHOP_F1_NO_CHECK_POSITION);
        log.error("Board: {} Move to: {}", gameState.getChessboard(), gameState.getChessboard().getCurrentPlayerColor());
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.BLACK),
                gameState.getChessboard(), 1L);
        String expectedMessage = "Insufficient material draw";
        String actualMessage = gameState.getGameResult().gameEndReason().toString();
        assertEquals(expectedMessage, actualMessage,
                "Game end reason should be insufficient material draw.");
    }

    @Test
    void endOfGameWithGameStateRepetitionWhiteStarts(){
        ChessGame gameState = new ChessGame(FEN_KING_ROOK_NO_CHECK_POSITION);
        List<Move> legalMovesForColor  = new ArrayList<>();
        Move whiteRookFirstMove = new StandardMove(new Position(7,3), new Position(6,3));
        legalMovesForColor.add(whiteRookFirstMove);
        Move blackKingFirstMove = new StandardMove(new Position(0,4), new Position(0,5));
        legalMovesForColor.add(blackKingFirstMove);
        Move whiteRookSecondMove = new StandardMove(new Position(6,3), new Position(7,3));
        legalMovesForColor.add(whiteRookSecondMove);
        Move blackKingSecondMove = new StandardMove(new Position(0,5), new Position(0,4));
        legalMovesForColor.add(blackKingSecondMove);
        for (int i = 0; i < 3; i++) {
            gameState.makeMove(legalMovesForColor, whiteRookFirstMove);
            gameState.makeMove(legalMovesForColor, blackKingFirstMove);
            gameState.makeMove(legalMovesForColor, whiteRookSecondMove);
            gameState.makeMove(legalMovesForColor, blackKingSecondMove);
        }
        gameState.checkGameOver(gameState.getLegalMovesForColor(PlayerColor.WHITE),
                gameState.getChessboard(), 1L);
        assertTrue(gameState.isGameOver(), "Game should be over in this position.");
        assertEquals(GameEndReason.THREEFOLD_REPETITION_DRAW, gameState.getGameResult().gameEndReason(),
                "Game end reason should be draw by threefold repetition.");
        assertEquals(PlayerColor.GRAY, (gameState.getGameResult().winner()), "Winner should be undetermined.");
    }
}