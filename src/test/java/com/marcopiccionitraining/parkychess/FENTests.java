package com.marcopiccionitraining.parkychess;

import com.marcopiccionitraining.parkychess.model.*;
import com.marcopiccionitraining.parkychess.model.pieces.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Collection;

import static com.marcopiccionitraining.parkychess.model.FENPositions.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest @Slf4j
public class FENTests {
    private final String FEN_VALIDATOR_REGEX = "((([pnbrqkPNBRQK1-8]{1,8})/?){8})\\s+([bw])\\s+(-|K?Q?k?q?)\\s+(-|([a-h][3-6])?)\\s+(\\d+)\\s+(\\d+)\\s*";

    @Test
    void initialFENCorrect() {
        String expectedInitialFEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        assertEquals(expectedInitialFEN, FEN_INITIAL_POSITION, "Initial FEN string is wrong.");
        assertTrue(expectedInitialFEN.matches(FEN_VALIDATOR_REGEX), "The fen string failed to validate");
    }

    @Test
    void FEN2ConsecutiveSlashes() {
        assertThrows(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppppp/8//8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There cannot be two consecutive slashes in a FEN string.");
    }

    @Test
    void FENNineEmptySquaresInARow() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppppp/8/9/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There cannot be more than 8 empty squares in a FEN row.");
    }

    @Test
    void FENSixSquareInARow() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "In a FEN row without empty squares there cannot be less than 8 chars.");
    }

    @Test
    void FENSevenEmptySquaresInARow() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppppp/8/7/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There cannot be less than 8 empty squares in an empty FEN row.");
    }

    @Test
    void FENNinePawnsInARow() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/ppppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There cannot be more than 8 chars representing pieces on a FEN string row.");
    }

    @Test
    void FENEightPawnsAndOneEmptySquareInARow() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/ppppppp1p/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There cannot be more than 8 chars representing pieces and empty squares on a FEN string row.");
    }

    @Test
    void FENNinePawnsAndOneEmptySquareInARow() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppppp1p/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There cannot be more than 8 chars representing pieces and empty squares on a FEN string row.");
    }

    @Test
    void FENWrongRowMissingSlash() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppppp/88/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There is a missing slash in the FEN.");
    }

    @Test
    void FENWrongRowMissingTwoSlashes() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppppp/88/8/8PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There is a missing slash in the FEN.");
    }

    @Test
    void FENTwoBlackKings() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/kppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There are two black kings in the FEN.");
    }

    @Test
    void FENTwoWhiteKings() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppppp/8/8/8/8/KPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There are two white kings in the FEN.");
    }

    @Test
    void FENNoKings() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbq1bnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQ1BNR w KQkq - 0 1"),
                "There are no kings in the FEN.");
    }

    @Test
    void FENBlackPawnOnFirstRow() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnp/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"),
                "There cannot be a black pawn on the first row.");
    }

    @Test
    void FENWhitePawnOnEighthRow() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RPBQKBNR w KQkq - 0 1"),
                "There cannot be a white pawn on the eighth row.");
    }

    @Test
    void FENenPassantEnabledWrongStartingColor() {
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("7k/8/8/pP6/8/8/8/7K b - a6 0 1"),
                "Malformed FEN: the en passant option on a6 implies that white should have the move.");
    }

    @Test
    void noCastlingAllowedShouldBeEncodedWithDash(){
        assertThrowsExactly(IllegalArgumentException.class,
                () -> new ChessGame("7k/8/8/pP6/8/8/8/7K b  a6 0 1"),
                "Malformed FEN: no castling for both colors should be signalled with a dash ('-').");
    }
}