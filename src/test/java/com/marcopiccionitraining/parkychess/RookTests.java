package com.marcopiccionitraining.parkychess;

import com.marcopiccionitraining.parkychess.model.*;
import com.marcopiccionitraining.parkychess.model.moves.CastlingMove;
import com.marcopiccionitraining.parkychess.model.moves.Move;
import com.marcopiccionitraining.parkychess.model.moves.MoveNames;
import com.marcopiccionitraining.parkychess.model.moves.StandardMove;
import com.marcopiccionitraining.parkychess.model.pieces.King;
import com.marcopiccionitraining.parkychess.model.pieces.PieceNames;
import com.marcopiccionitraining.parkychess.model.pieces.PieceStatus;
import com.marcopiccionitraining.parkychess.model.pieces.Rook;
import com.marcopiccionitraining.parkychess.model.utils.MoveGeneratorStatistics;
import com.marcopiccionitraining.parkychess.model.utils.PerftUtils;
import com.marcopiccionitraining.parkychess.model.pieces.PiecesReachableSquares;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static com.marcopiccionitraining.parkychess.model.utils.FENPositions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Slf4j @SpringBootTest
class RookTests {
	private MoveGeneratorStatistics stats;
    private PerftUtils ptu;

	@BeforeEach
	void setup() {
		stats = new MoveGeneratorStatistics();
    }

	@Test
	void shortCastlingFromFEN_isIncludedInPseudolegalAndThenLegalMoves(){
			ChessGame gameState = new ChessGame(FEN_BLACK_ROOK_H8_HAS_NOT_MOVED_FOR_GOOD);
			King blackKing = (King) gameState.getChessboard().getPiece(0,4);
			assertNotNull(blackKing, "Black King should exist and be at its starting position.");
			log.error("Chessboard after initializing gameState: {}", gameState.getChessboard());
			ptu = new PerftUtils(gameState);
			log.error("Current color after initialization: {}", gameState.getChessboard().getCurrentPlayerColor());
			long result = ptu.perft(1, 1, stats);
			Position blackKingPosition = gameState.getChessboard().getKingPosition(PlayerColor.BLACK);
			assertEquals(new Position(0,4), blackKingPosition, "Black King position should be e8.");
			Collection<Move> blackKingPseudolegalMoves = blackKing.getPseudoLegalMoves(
					blackKingPosition, gameState.getChessboard());
			log.error("blackKingPseudolegalMoves: {}", blackKingPseudolegalMoves);
			Position blackRookPosition = new Position(0,7);
			Rook blackRook = (Rook) gameState.getChessboard().getPiece(blackRookPosition);
			Collection<Move> blackRookPseudolegalMoves = blackRook.getPseudoLegalMoves(
					blackRookPosition, gameState.getChessboard());
			assertEquals(6, blackKingPseudolegalMoves.size(),
					"There should be 6 black king pseudolegal moves.");
			assertTrue(blackKingPseudolegalMoves.contains(new CastlingMove(MoveNames.KINGSIDE_CASTLE, blackKingPosition)));
			assertEquals(9, blackRookPseudolegalMoves.size(),
					"There should be 9 black rook pseudolegal moves.");
			List<Move> legalMovesForBlackKing = gameState.getLegalMovesForPieceAtPosition(blackKingPosition);
			List<Move> legalMovesForBlackRook = gameState.getLegalMovesForPieceAtPosition(blackRookPosition);
			log.error("legal moves for black rook: {}", legalMovesForBlackRook);
			assertEquals( 9, legalMovesForBlackRook.size(), "There should be 9 legal moves for the black rook.");
			assertEquals( 6, legalMovesForBlackKing.size(), "There should be 6 legal moves for the black king.");
			assertEquals(15, gameState.getLegalMovesForColor(PlayerColor.BLACK).size(),
					"There should be 15 legal moves for Black.");
	}

	@Test
	void blackRookHasNotMovedAfterAnyMoveWithUndo(){
		ChessGame gameState = new ChessGame(FEN_BLACK_ROOK_H8_HAS_NOT_MOVED_FOR_GOOD);
		ptu = new PerftUtils(gameState);
		Rook blackRook = (Rook) gameState.getChessboard().getPiece (0,7);
		log.debug("Current color before invoking perft: {}", gameState.getChessboard().getCurrentPlayerColor());
		assertEquals(PieceStatus.WAS_NEVER_MOVED, blackRook.getIsFlaggedAsHavingAlreadyMoved(),
				"Black rook should be flagged as never moved.");
		long result = ptu.perft(1, 1, stats);
		log.error("Situation: {}", gameState.getChessboard());
		assertEquals(15, result, "There should be 15 legal moves (leaf nodes).");
        assertEquals(PieceStatus.WAS_NEVER_MOVED, blackRook.getIsFlaggedAsHavingAlreadyMoved(),
				"After all the legal moves are undone, the rook should not be flagged as having already moved.");
	}

	@Test
	void blackRookHasNotMovedAfterThreeMovesWithUndoDepth_3(){
		ChessGame gameState = new ChessGame(FEN_BLACK_ROOK_H8_HAS_NOT_MOVED_FOR_GOOD);
		ptu = new PerftUtils(gameState);
		Rook blackRook = (Rook) gameState.getChessboard().getPiece (0,7);
		assertEquals(PieceStatus.WAS_NEVER_MOVED, blackRook.getIsFlaggedAsHavingAlreadyMoved(),
				"After all the legal moves are undone, the rook should not be flagged as having already moved.");
		long result = ptu.perft(3, 3, stats);
		assertEquals(1197, result, "There should be 1197 legal moves (leaf nodes).");
		assertEquals(PieceStatus.WAS_NEVER_MOVED, blackRook.getIsFlaggedAsHavingAlreadyMoved(),
				"After all the legal moves are undone, the rook should be flagged as having never moved.");
	}

	@Test
	void blackRookHasNotMovedAfterTwoMovesWithUndoDepth_2(){
		ChessGame gameState = new ChessGame(FEN_BLACK_ROOK_H8_HAS_NOT_MOVED_FOR_GOOD);
		ptu = new PerftUtils(gameState);
		Rook blackRook = (Rook) gameState.getChessboard().getPiece (0,7);
		assertEquals(PieceStatus.WAS_NEVER_MOVED, blackRook.getIsFlaggedAsHavingAlreadyMoved(),
				"At the beginning, the rook should not be flagged as having already moved.");
		long result = ptu.perft(2, 2, stats);
		assertEquals(66, result, "There should be 66 legal moves (leaf nodes).");
		assertEquals(PieceStatus.WAS_NEVER_MOVED, blackRook.getIsFlaggedAsHavingAlreadyMoved(),
				"After all the legal moves are undone, the rook should not be flagged as having already moved.");
	}

	@Test
	void blackRookHasMovedForGoodDepth5(){
		ChessGame gameState = new ChessGame(FEN_BLACK_ROOK_H8_HAS_NOT_MOVED_FOR_GOOD);
		Rook blackRook = (Rook) gameState.getChessboard().getPiece (0,7);
        StandardMove standardRookMove1 = new StandardMove(new Position(0, 7), new Position(1, 7));
		standardRookMove1.execute(gameState.getChessboard());
		StandardMove standardRookMove2 = new StandardMove(new Position(1, 7), new Position(2, 7));
		standardRookMove2.execute(gameState.getChessboard());
		StandardMove standardRookMove3 = new StandardMove(new Position(2, 7), new Position(1, 7));
		standardRookMove3.execute(gameState.getChessboard());
		StandardMove standardRookMove4 = new StandardMove(new Position(1, 7), new Position(0, 7));
		standardRookMove4.execute(gameState.getChessboard());
		assertNotEquals(PieceStatus.WAS_NEVER_MOVED, blackRook.getIsFlaggedAsHavingAlreadyMoved(),
				"After all the legal moves are undone, the rook should not be flagged as having already moved.");
	}

	@Test
	void whiteRookNameCheck(){
		ChessGame gameState = new ChessGame(FEN_INITIAL_POSITION);
		Rook whiteRook = (Rook) gameState.getChessboard().getPiece (7,7);
		assertEquals(PlayerColor.WHITE, whiteRook.getColor(), "Rook at square h1 should be white.");
		assertEquals(PieceNames.ROOK, whiteRook.getName(), "Rook's name should be 'ROOK'");
		assertEquals("R", whiteRook.toString(), "Rook's name as string should be 'R'");
	}

	@Test
	void blackRookNameCheck(){
		ChessGame gameState = new ChessGame(FEN_INITIAL_POSITION);
		Rook blackRook = (Rook) gameState.getChessboard().getPiece (0,7);
		assertEquals(PlayerColor.BLACK, blackRook.getColor(), "Rook at square h8 should be black.");
		assertEquals(PieceNames.ROOK, blackRook.getName(), "Rook's name should be 'ROOK'");
		assertEquals("r", blackRook.toString(), "Rook's name as string should be 'r'");
	}

	@Test
	void blackRookAtA8CannotMoveAtStartingPosition() {
		ChessGame gameState = new ChessGame(FEN_INITIAL_POSITION);
        gameState.getChessboard().setCurrentPlayerColor(PlayerColor.BLACK);
		assertTrue(gameState.getLegalMovesForPieceAtPosition(new Position(0, 0)).isEmpty());
	}

	@Test
	void blackRookAtH8CannotMoveAtStartingPosition() {
		ChessGame gameState = new ChessGame(FEN_INITIAL_POSITION);
        gameState.getChessboard().setCurrentPlayerColor(PlayerColor.BLACK);
		assertTrue(gameState.getLegalMovesForPieceAtPosition(new Position(0, 7)).isEmpty());
	}

	@Test
	void whiteRookAtA1CannotMoveAtStartingPosition() {
		ChessGame gameState = new ChessGame(FEN_INITIAL_POSITION);
		assertTrue(gameState.getLegalMovesForPieceAtPosition(new Position(7, 0)).isEmpty());
	}

	@Test
	void whiteRookAtH1CannotMoveAtStartingPosition() {
		ChessGame gameState = new ChessGame(FEN_INITIAL_POSITION);
		assertTrue(gameState.getLegalMovesForPieceAtPosition(new Position(7, 7)).isEmpty());
	}

	@Test
	void blackRookAtA8LegalMovesNoCheck() {
		ChessGame gameState = new ChessGame(FEN_BLACK_ROOK_A8_NO_CHECK_POSITION);
		Collection<Move> rookLegalMoves = new ArrayList<>();
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(0,1)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(0,2)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(0,3)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(1,0)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(2,0)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(3,0)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(4,0)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(5,0)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(6,0)));
		rookLegalMoves.add(new StandardMove(new Position(0,0), new Position(7,0)));
		Collection<Move> computedRookMoves = gameState.getLegalMovesForPieceAtPosition(new Position(0, 0));
		assertTrue(rookLegalMoves.size() == computedRookMoves.size() &&
				rookLegalMoves.containsAll(computedRookMoves) &&
				computedRookMoves.containsAll(rookLegalMoves), "The expected list of moves: " + rookLegalMoves +
				" is not the same as the produced one: " + computedRookMoves);
	}

	@Test
	void blackRookAtH8LegalMovesNoCheck() {
		ChessGame gameState = new ChessGame(FEN_BLACK_ROOK_H8_NO_CHECK_POSITION);
		Collection<Move> rookLegalMoves = new ArrayList<>();
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(0,6)));
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(0,5)));
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(1,7)));
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(2,7)));
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(3,7)));
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(4,7)));
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(5,7)));
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(6,7)));
		rookLegalMoves.add(new StandardMove(new Position(0,7), new Position(7,7)));
		Collection<Move> computedRookMoves = gameState.getLegalMovesForPieceAtPosition(new Position(0, 7));
		assertTrue(rookLegalMoves.size() == computedRookMoves.size() &&
				rookLegalMoves.containsAll(computedRookMoves) &&
				computedRookMoves.containsAll(rookLegalMoves), "The expected list of moves: " + rookLegalMoves +
				" is not the same as the produced one: " + computedRookMoves);
	}

	@Test
	void whiteRookAtA1LegalMovesNoCheck() {
		ChessGame gameState = new ChessGame(FEN_WHITE_ROOK_A1_NO_CHECK_POSITION);
		Collection<Move> rookLegalMoves = new ArrayList<>();
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(7,1)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(7,2)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(7,3)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(1,0)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(2,0)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(3,0)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(4,0)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(5,0)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(6,0)));
		rookLegalMoves.add(new StandardMove(new Position(7,0), new Position(0,0)));
		Collection<Move> computedRookMoves = gameState.getLegalMovesForPieceAtPosition(new Position(7, 0));
		assertTrue(rookLegalMoves.size() == computedRookMoves.size() &&
				rookLegalMoves.containsAll(computedRookMoves) &&
				computedRookMoves.containsAll(rookLegalMoves), "The expected list of moves: " + rookLegalMoves +
				" is not the same as the produced one: " + computedRookMoves);
	}

	@Test
	void whiteRookAtH1LegalMovesNoCheck() {
		ChessGame gameState = new ChessGame(FEN_WHITE_ROOK_H1_NO_CHECK_POSITION);
		Collection<Move> rookLegalMoves = new ArrayList<>();
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(7,6)));
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(7,5)));
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(1,7)));
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(2,7)));
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(3,7)));
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(4,7)));
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(5,7)));
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(6,7)));
		rookLegalMoves.add(new StandardMove(new Position(7,7), new Position(0,7)));
		Collection<Move> computedRookMoves = gameState.getLegalMovesForPieceAtPosition(new Position(7, 7));
		assertTrue(rookLegalMoves.size() == computedRookMoves.size() &&
				rookLegalMoves.containsAll(computedRookMoves) &&
				computedRookMoves.containsAll(rookLegalMoves), "The expected list of moves: " + rookLegalMoves +
				" is not the same as the produced one: " + computedRookMoves);
	}

	@Test
	void rookA1PseudoLegalMoves() {
		List<Position> allPseudoLegalRookPositions = getPositions();
		List<List<Position>> computedPseudoLegalRookTrajectories =
				PiecesReachableSquares.getRookPseudoLegalPositions(new Position(7,0));
		List<Position> allComputedPseudoLegalRookPositions = new ArrayList<>();
		for (List<Position> rookTrajectory : computedPseudoLegalRookTrajectories) {
            allComputedPseudoLegalRookPositions.addAll(rookTrajectory);
		}
		assertEquals(allPseudoLegalRookPositions.size(), allComputedPseudoLegalRookPositions.size(),
				"The expected sizes of allPseudoLegalRookPositions and allComputedPseudoLegalRookPositions should be equal.");
		assertTrue(allPseudoLegalRookPositions.containsAll(allComputedPseudoLegalRookPositions) &&
				allComputedPseudoLegalRookPositions.containsAll(allPseudoLegalRookPositions),
				"allPseudoLegalRookPositions and allComputedPseudoLegalRookPositions should contain the same elements.");
	}

	private ArrayList<Position> getPositions() {
		ChessGame gameState = new ChessGame(FEN_ROOK_A1_PSEUDO_LEGAL_MOVES);
		ArrayList<Position> rookPseudoLegalPositions1 = new ArrayList<>();
		rookPseudoLegalPositions1.add(new Position(7,1));
		rookPseudoLegalPositions1.add(new Position(7,2));
		rookPseudoLegalPositions1.add(new Position(7,3));
		rookPseudoLegalPositions1.add(new Position(7,4));
		rookPseudoLegalPositions1.add(new Position(7,5));
		rookPseudoLegalPositions1.add(new Position(7,6));
		rookPseudoLegalPositions1.add(new Position(7,7));
		ArrayList<Position> allPseudoLegalRookPositions = new ArrayList<>(rookPseudoLegalPositions1);
		ArrayList<Position> rookPseudoLegalPositions2 = new ArrayList<>();
		rookPseudoLegalPositions2.add(new Position(6,0));
		rookPseudoLegalPositions2.add(new Position(5,0));
		rookPseudoLegalPositions2.add(new Position(4,0));
		rookPseudoLegalPositions2.add(new Position(3,0));
		rookPseudoLegalPositions2.add(new Position(2,0));
		rookPseudoLegalPositions2.add(new Position(1,0));
		rookPseudoLegalPositions2.add(new Position(0,0));
		allPseudoLegalRookPositions.addAll(rookPseudoLegalPositions2);
		return allPseudoLegalRookPositions;
	}
}
