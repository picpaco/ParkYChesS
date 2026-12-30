package com.marcopiccionitraining.parkychess.model;

import com.marcopiccionitraining.parkychess.ObjectFactory;
import com.marcopiccionitraining.parkychess.model.moves.*;
import com.marcopiccionitraining.parkychess.model.pieces.*;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.regex.Pattern;

@Slf4j
public class ChessGame {
    /**
     * Pattern used to validate a FEN string.
     */
    private static final Pattern FEN_VALIDATOR_REGEX = Pattern.compile
            ("((([pnbrqkPNBRQK1-8]{1,8})/?){8})\\s+([bw])\\s+(-|K?Q?k?q?)\\s+(-|([a-h][3-6])?)\\s+(\\d+)\\s+(\\d+)\\s*");
    /**
     * The chessboard on which the current chess game is played.
     */
    @Getter
    private final Board chessboard;
    /**
     * The final result of the current chess game.
     */
    @Getter
    private GameResult gameResult;
    /**
     * Counts moves that are neither captures nor pawn moves.
     * It is used to check the 50-moves draw rule.
     */
    @Getter
    private int numberOfNonCaptureNonPawnMoves;

    @Getter @Setter
    private LocalGameState localGameState;

    /**
     * Counts all consecutive non-capture, non-pawn half-moves.
     * When a non-capture, non-pawn move is executed, this counter is reset to be 0.
     * It is used to check the 50 moves draw rule.
     */
    @Getter @Setter
    private int numberOfHalfMovesSinceLastCaptureOrPawnMove;
    /**
     * Counts all full moves in the game.
     * A full move is composed by a pair (white move, black move).
     */
    @Getter
    private int totalNumberOfFullMoves;
    /**
     * Contains non-capture, non-pawn consecutive moves.
     * When a non-capture, non-pawn move is executed, this list is reset to be empty.
     * It is used to check the 50 moves draw rule.
     * Check if it is a stack: if so, change the name accordingly.
     */
    private final LinkedList<Command> partialListOfExecutedMoves = new LinkedList<>();
    /**
     * Contains all moves which were executed and not undone.
     */
    private final LinkedList<Command> totalListOfExecutedMoves = new LinkedList<>();
    /**
     * Contains all moves which can be re-executed after the corresponding undo command.
     */
    private final LinkedList<Command> listOfReExecutableMoves = new LinkedList<>();
    /**
     * Stores all the commands used on the moves, including execute, undo, and redo.
     */
    private final LinkedList<String> commandHistory = new LinkedList<>();

    /**
     * Initializes an instance of a chess game.
     * @param externalFEN provides the initial position in FEN format.
     */
    public ChessGame(@NonNull String externalFEN) {
        log.debug("External FEN: {}", externalFEN);
        validateFEN(externalFEN);
        chessboard = new Board(PlayerColor.UNDEFINED);
        setPositionFromFEN(externalFEN);
        Long zobristKey = chessboard.getNewZobristKey(new LocalGameState(chessboard));
        chessboard.saveZobristEntry(zobristKey, 1);
        gameResult = new GameResult(PlayerColor.UNDEFINED, GameEndReason.UNDEFINED);
        log.debug("Initial position set and saved in memory with key {}.", zobristKey);
        assert !(chessboard.getPiecesPositions().isEmpty()) : "The chessboard should contain at least two pieces.";
        assert !(chessboard.isEmpty(chessboard.getKingPosition(PlayerColor.BLACK))) :
                "The black king should be on the chessboard.";
        assert !(chessboard.isEmpty(chessboard.getKingPosition(PlayerColor.WHITE))) :
                "The white king should be on the chessboard.";
        assert chessboard.getCurrentPlayerColor().equals(PlayerColor.WHITE) ||
                chessboard.getCurrentPlayerColor().equals(PlayerColor.BLACK) :
                "Player color must be either white or black.";
        log.debug("Color moving first: {}", chessboard.getCurrentPlayerColor());
        log.error("Finished constructing ChessGame instance.");
    }

    //TODO: Implement redo

    public List<Move> getLegalMovesForPieceAtPosition(@NonNull Position position){
        assert !(chessboard.isEmpty(position)) : "There must be a piece at position " + position;
        List<Move> legalMovesForPiece = new ArrayList<>();
        Piece piece = chessboard.getPiece(position);
        List<Move> pseudoLegalMoves = piece.getPseudoLegalMoves(position, chessboard);
        log.debug("PseudoLegalMoves for piece {}{}: {}", piece, position, pseudoLegalMoves);
        for (Move pseudoLegalMove : pseudoLegalMoves) {
            log.debug("Analyzing pseudoLegalMove: {} to see if it is legal:", pseudoLegalMove);
            if (pseudoLegalMove.isLegal(chessboard)){
                log.debug("PseudoLegalMove: {} is legal.", pseudoLegalMove);
                legalMovesForPiece.add(pseudoLegalMove);
            }
        }
        log.debug("Legal moves for piece {}{}: {}", chessboard.getPiece(position),position,legalMovesForPiece);
        return legalMovesForPiece;
    }

    /**
     * @param playerColor the color of the player for whom we compute the legal moves.
     * @return all the legal moves available to playerColor.
     */
    public List<Move> getLegalMovesForColor (PlayerColor playerColor) {
        List<Move> legalMovesForColor = new ArrayList<>();
        List<Position> piecesPositionsForColor = chessboard.getPiecesPositionsForColor(playerColor);
        log.debug("1. Loop across pieces positions for {}: {}.", playerColor, piecesPositionsForColor);
        //TODO: check if I can save computation time. Now I execute 3 loops:
        // - the first loop for checking legality in the ChessGame constructor;
        // - the second loop for checking legality (the same as the first loop) in the main loop;
        // - the third loop for executing/undoing a move, also in the main loop.
        // The idea is to use
        // - a check-legality-only loop in the constructor, and
        // - an execute-undo-legal-move" loop in the main loop.
        for (Position piecePositionForColor : piecesPositionsForColor) {
            Piece piece = chessboard.getPiece(piecePositionForColor);
            log.debug("2. The {} piece processed now is: {}{}", playerColor, piece, piecePositionForColor);
            legalMovesForColor.addAll(getLegalMovesForPieceAtPosition(piecePositionForColor));
        }
        log.debug("I have found the following legal moves for {}: {}", playerColor, legalMovesForColor);
        return legalMovesForColor;
    }

    private void validateFEN(String FENString) {
        if (!(FEN_VALIDATOR_REGEX.matcher(FENString).matches())) {
            throw new IllegalArgumentException("Invalid FEN: regex validator did not find a match: " + FENString);
        }
        log.trace("There are {} occurrences of '/'", StringUtils.countOccurrencesOf(FENString, "/"));
        if (StringUtils.countOccurrencesOf(FENString, "/") != 7) {
            throw new IllegalArgumentException("There are not 7 occurrences of '/' in the FEN: " + FENString);
        }
        String[] fenSections = FENString.split(" ");
        String[] rows = fenSections[0].split("/");
        if (rows[0].contains("p") || rows[0].contains("P") || rows[7].contains("p") || rows[7].contains("P")) {
            throw new IllegalArgumentException("Malformed FEN: en passant 2-char field contains wrong chars: " + FENString);
        }
        for (String row : rows) {
            int numberOfEmptySquaresPerRow = 0;
            int numberOfSquaresPerRow = 0;
            for (int j = 0; j < row.length(); j++) {
                char alfaNum = row.charAt(j);
                if (Character.isDigit(alfaNum)) {
                    log.trace("alfaNum = {}", Character.getNumericValue(alfaNum));
                    numberOfEmptySquaresPerRow += Character.getNumericValue(alfaNum);
                    numberOfSquaresPerRow += Character.getNumericValue(alfaNum);
                    log.trace("numberOfEmptySquaresPerRow = {}", numberOfEmptySquaresPerRow);
                    log.trace("numberOfSquaresPerRow = {}", numberOfSquaresPerRow);
                    if (numberOfEmptySquaresPerRow > 8) {
                        log.trace("Just before returning false: numberOfEmptySquaresPerRow = {}", numberOfEmptySquaresPerRow);
                        throw new IllegalArgumentException("Malformed FEN: numberOfEmptySquaresPerRow cannot be > 8: " + FENString);
                    }
                } else {
                    numberOfSquaresPerRow++;
                    log.trace("After a piece symbol: numberOfSquaresPerRow = {}", numberOfSquaresPerRow);
                    if (numberOfSquaresPerRow > 8) {
                        log.trace("Just before returning false: numberOfSquaresPerRow = {}", numberOfSquaresPerRow);
                        throw new IllegalArgumentException("Malformed FEN: number of squares per row cannot be > 8: " + FENString);
                    }
                }
            }
            if (numberOfSquaresPerRow < 8) {
                log.trace("numberOfSquaresPerRow < 8 after analizing the row. Just before returning false: numberOfSquaresPerRow = {}", numberOfSquaresPerRow);
                throw new IllegalArgumentException("Malformed FEN: number of squares per row cannot be < 8: " + FENString);
            }
        }
        if(fenSections[2].isEmpty()){
            log.debug("Malformed FEN: castling rights string is empty.");
            throw new IllegalArgumentException("Malformed FEN: castling rights string is empty: "
                    + FENString);
        }
        if(!fenSections[2].contains("-") && !fenSections[2].contains("K") &&
                !fenSections[2].contains("k") && !fenSections[2].contains("q") &&
                !fenSections[2].contains("Q")){
            log.debug("Malformed FEN: castling rights string contains invalid characters.");
            throw new IllegalArgumentException("Malformed FEN: castling rights string  contains invalid characters: "
                    + FENString);
        }
        if(!fenSections[3].contains("6") && !fenSections[3].contains("3") &&
                !fenSections[3].contains("-")){
            log.debug("Malformed FEN: castling rights string contains invalid characters.");
            throw new IllegalArgumentException("Malformed FEN: castling rights string contains invalid characters: "
                    + FENString);
        }
        int numBlackKings = 0;
        int numWhiteKings = 0;
        for (int i = 0; i < fenSections[0].length(); i++) {
            if (fenSections[0].charAt(i) == 'k') {
                numBlackKings++;
            }
            if (fenSections[0].charAt(i) == 'K') {
                numWhiteKings++;
            }
        }
        if(numBlackKings != 1 || numWhiteKings != 1){
            throw new IllegalArgumentException("Malformed FEN: a king is missing or there is one more than is legal: "
                    + FENString);
        }
    }

    @NonNull
    private Position fromAlgebraicToPosition(@NonNull String fenSection) {
        assert fenSection.length() == 2 : "The algebraic coordinate " + fenSection + " should be made of 2 characters.";
        assert fenSection.startsWith("a") || fenSection.startsWith("b") || fenSection.startsWith("c") ||
                fenSection.startsWith("d") || fenSection.startsWith("e") || fenSection.startsWith("f") ||
                fenSection.startsWith("g") || fenSection.startsWith("h") : "fenSection string must start with " +
                "a, b, c, d, e, f, g, or h";
        assert fenSection.endsWith("1") || fenSection.endsWith("2") || fenSection.endsWith("3") ||
                fenSection.endsWith("4") || fenSection.endsWith("5") || fenSection.endsWith("6") ||
                fenSection.endsWith("7") || fenSection.endsWith("8") : "fenSection string must end with " +
                "1, 2, 3, 4, 5, 6, 7, 8";
        return getPositionFromFENSection(fenSection);
    }

    private Position getPositionFromFENSection(@NonNull String fenSection) {
        assert fenSection.length() == 2 : "An algebraic chess coordinate is made of 2 chars.";
        int column = -1;
        switch (fenSection.charAt(0)) {
            case 'a' -> column = 0;
            case 'b' -> column = 1;
            case 'c' -> column = 2;
            case 'd' -> column = 3;
            case 'e' -> column = 4;
            case 'f' -> column = 5;
            case 'g' -> column = 6;
            case 'h' -> column = 7;
            default -> {
                assert false : "Unexpected character for column " + column;
            }
        }
        int row = Integer.parseInt(fenSection.substring(1, 2));
        return new Position(8 - row, column);
    }

    public void setPositionFromFEN(@NonNull String externalFEN) {
        String[] fenSections = externalFEN.split(" ");
        log.debug("fenSections: {}", Arrays.toString(fenSections));
        fromFENToChessboard(fenSections[0]);
        log.debug("{}", chessboard);
        log.trace("Setting current player color; color read on FEN: {}", fenSections[1]);
        if (fenSections[1].equals("w")) {
            chessboard.setCurrentPlayerColor(PlayerColor.WHITE);
        } else {
            if (fenSections[1].equals("b")) {
                chessboard.setCurrentPlayerColor(PlayerColor.BLACK);
            } else {
                throw new IllegalArgumentException("Unexpected character '" +
                        fenSections[1] + "' encountered in FEN string while analyzing which color moves first.");
            }
        }
        log.trace("Current color set: {}", chessboard.getCurrentPlayerColor());
        log.trace("Computing castling rights...");
        String trimmedCastlingRights = fenSections[2].trim();
        switch (trimmedCastlingRights) {
            case "":
                throw new RuntimeException("The input FEN string is not valid: no castling rights string found.");
            case "-":
                log.debug("Neither Black nor White can castle.");
                chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
                King whiteKing = chessboard.getKing(PlayerColor.WHITE);
                whiteKing.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                King blackKing = chessboard.getKing(PlayerColor.BLACK);
                blackKing.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                Piece blackQueensideRook = chessboard.getPiece(0,0);
                if (blackQueensideRook != null && blackQueensideRook.getName().equals(PieceNames.ROOK) &&
                blackQueensideRook.getColor().equals(PlayerColor.BLACK)) {
                    blackQueensideRook.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                }
                Piece blackKingsideRook = chessboard.getPiece(0,7);
                if (blackKingsideRook != null && blackKingsideRook.getName().equals(PieceNames.ROOK) &&
                        blackKingsideRook.getColor().equals(PlayerColor.BLACK)) {
                    blackKingsideRook.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                }
                Piece whiteQueensideRook = chessboard.getPiece(7,0);
                if (whiteQueensideRook != null && whiteQueensideRook.getName().equals(PieceNames.ROOK) &&
                        whiteQueensideRook.getColor().equals(PlayerColor.WHITE)) {
                    whiteQueensideRook.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                }
                Piece whiteKingsideRook = chessboard.getPiece(7,7);
                if (whiteKingsideRook != null && whiteKingsideRook.getName().equals(PieceNames.ROOK) &&
                        whiteKingsideRook.getColor().equals(PlayerColor.WHITE)) {
                    whiteKingsideRook.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                }
                break;
            case "K","Q","k","q":
                compute1charCastlingRights(trimmedCastlingRights);
                break;
            case "KQ", "Kk", "Kq", "Qk", "Qq", "kq":
                compute2CharCastlingRights(trimmedCastlingRights);
                break;
            case "KQk", "KQq", "Kkq", "Qkq":
                compute3CharCastlingRights(trimmedCastlingRights);
                break;
            case "KQkq":
                Piece piece = chessboard.getPiece(0,4);
                boolean expectedBlackKingStatus =
                        piece.getName().equals(PieceNames.KING) &&
                        piece.getColor().equals(PlayerColor.BLACK) &&
                        (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
                if (!expectedBlackKingStatus) {
                    throw new RuntimeException("The black king should be in e8 and should have never moved before.");
                }
                piece = chessboard.getPiece(7,4);
                boolean expectedWhiteKingStatus =
                        piece.getName().equals(PieceNames.KING) &&
                        piece.getColor().equals(PlayerColor.WHITE) &&
                        (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
                if (!expectedWhiteKingStatus) {
                    throw new RuntimeException("The white king should be in e1 and should have never moved before.");
                }
                piece = chessboard.getPiece(0, 0);
                boolean expectedBlackRooka8Status =
                        piece.getName().equals(PieceNames.ROOK) &&
                        piece.getColor().equals(PlayerColor.BLACK) &&
                        piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                if (!expectedBlackRooka8Status) {
                    throw new RuntimeException("There should be a black rook in a8 which has never moved before");
                }
                piece = chessboard.getPiece(0, 7);
                boolean expectedBlackRookh8Status =
                        piece.getName().equals(PieceNames.ROOK) &&
                        piece.getColor().equals(PlayerColor.BLACK) &&
                        piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                if (!expectedBlackRookh8Status) {
                    throw new RuntimeException("There should be a black rook in h8 which has never moved before");
                }
                piece = chessboard.getPiece(7, 0);
                boolean expectedWhiteRooka1Status =
                        piece.getName().equals(PieceNames.ROOK) &&
                        piece.getColor().equals(PlayerColor.WHITE) &&
                        piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                if (!expectedWhiteRooka1Status) {
                    throw new RuntimeException("There should be a white rook in a1 which has never moved before");
                }
                piece = chessboard.getPiece(7, 7);
                boolean expectedWhiteRookh1Status =
                        piece.getName().equals(PieceNames.ROOK) &&
                        piece.getColor().equals(PlayerColor.WHITE) &&
                        piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                if (!expectedWhiteRookh1Status) {
                    throw new RuntimeException("There should be a white rook in h1 which has never moved before");
                }
                chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
                chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
                break;
            default:
                throw new IllegalArgumentException("Unexpected castling rights FEN string: " + trimmedCastlingRights);
        }
        log.trace("Computing en passant capture position from FEN - aka skipped position.");
        if (!(fenSections[3].equals("-"))) {
            Position lastMoveWhiteFromPosition;
            Position lastMoveWhiteToPosition;
            Position lastMoveBlackFromPosition;
            Position lastMoveBlackToPosition;
            if (fenSections[3].equals("a6") || fenSections[3].equals("b6") || fenSections[3].equals("c6") ||
                    fenSections[3].equals("d6") || fenSections[3].equals("e6") || fenSections[3].equals("f6") ||
                    fenSections[3].equals("g6") || fenSections[3].equals("h6")) {
                log.trace("About to set the pawn skipped position for Black to {}", fenSections[3]);
                if(chessboard.getCurrentPlayerColor().equals(PlayerColor.BLACK)) {
                    throw new IllegalArgumentException("Move must be to white now.");
                }
                chessboard.setPawnSkippedPosition(PlayerColor.BLACK, fromAlgebraicToPosition(fenSections[3]));
                lastMoveBlackFromPosition = (new Position(chessboard.
                        getPawnSkippedPosition(PlayerColor.BLACK).getRow() - 1,
                        chessboard.getPawnSkippedPosition(PlayerColor.BLACK).getColumn()));
                lastMoveBlackToPosition = (new Position(chessboard.
                        getPawnSkippedPosition(PlayerColor.BLACK).getRow() + 1,
                        chessboard.getPawnSkippedPosition(PlayerColor.BLACK).getColumn()));
                log.debug("lastMoveBlackFromPosition: {} lastMoveBlackToPosition: {}", lastMoveBlackFromPosition, lastMoveBlackToPosition);
                createDoubleMoveFromFEN(lastMoveBlackFromPosition, lastMoveBlackToPosition);
            } else {
                if (fenSections[3].equals("a3") || fenSections[3].equals("b3") || fenSections[3].equals("c3") ||
                        fenSections[3].equals("d3") || fenSections[3].equals("e3") || fenSections[3].equals("f3") ||
                        fenSections[3].equals("g3") || fenSections[3].equals("h3")) {
                    log.trace("About to set the pawn skipped position for White to {}", fenSections[3]);
                    if(chessboard.getCurrentPlayerColor().equals(PlayerColor.WHITE)) {
                        throw new IllegalArgumentException("Move must be to black now.");
                    }
                    chessboard.setPawnSkippedPosition(PlayerColor.WHITE, fromAlgebraicToPosition(fenSections[3]));
                    lastMoveWhiteFromPosition = (new Position(chessboard.
                            getPawnSkippedPosition(PlayerColor.WHITE).getRow() + 1,
                            chessboard.getPawnSkippedPosition(PlayerColor.WHITE).getColumn()));
                    lastMoveWhiteToPosition = (new Position(chessboard.
                            getPawnSkippedPosition(PlayerColor.WHITE).getRow() - 1,
                            chessboard.getPawnSkippedPosition(PlayerColor.WHITE).getColumn()));
                    log.debug("lastMoveWhiteFromPosition: {} lastMoveWhiteToPosition: {}", lastMoveWhiteFromPosition, lastMoveWhiteToPosition);
                    createDoubleMoveFromFEN(lastMoveWhiteFromPosition, lastMoveWhiteToPosition);
                } else {
                    throw new RuntimeException("The en-passant capture positions in the FEN refers to an invalid position.");
                }
            }
        }
        log.trace("Last executed move while setting position from FEN: {}", chessboard.getLastExecutedMove());
        log.trace("Setting number of half moves since last capture or pawn move");
        if (fenSections[4] != null) {
            numberOfHalfMovesSinceLastCaptureOrPawnMove = Integer.parseInt(fenSections[4]);
        }
        log.trace("Setting number of full moves in the game.");
        if (fenSections[5] != null) {
            totalNumberOfFullMoves = Integer.parseInt(fenSections[5]);
        }
    }

    private void compute3CharCastlingRights(@NonNull String fenSection) {
        assert fenSection.length() == 3 : "Castle rights should be 3 chars long in this case";
        if (fenSection.equals("KQk")) {
            Piece piece = chessboard.getPiece(0,4);
            boolean expectedBlackKingStatus =
                    piece.getName().equals(PieceNames.KING) &&
                            piece.getColor().equals(PlayerColor.BLACK) &&
                            (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
            if (!expectedBlackKingStatus) {
                throw new RuntimeException("The black king should be in e8 and should have never moved before.");
            }
            piece = chessboard.getPiece(7,4);
            boolean expectedWhiteKingStatus =
                    piece.getName().equals(PieceNames.KING) &&
                            piece.getColor().equals(PlayerColor.WHITE) &&
                            (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
            if (!expectedWhiteKingStatus) {
                throw new RuntimeException("The white king should be in e1 and should have never moved before.");
            }
            piece = chessboard.getPiece(0, 7);
            boolean expectedBlackRookh8Status =
                    piece.getName().equals(PieceNames.ROOK) &&
                            piece.getColor().equals(PlayerColor.BLACK) &&
                            piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
            if (!expectedBlackRookh8Status) {
                throw new RuntimeException("There should be a black rook in h8 which has never moved before");
            }
            piece = chessboard.getPiece(7, 0);
            boolean expectedWhiteRooka1Status =
                    piece.getName().equals(PieceNames.ROOK) &&
                            piece.getColor().equals(PlayerColor.WHITE) &&
                            piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
            if (!expectedWhiteRooka1Status) {
                throw new RuntimeException("There should be a white rook in a1 which has never moved before");
            }
            piece = chessboard.getPiece(7, 7);
            boolean expectedWhiteRookh1Status =
                    piece.getName().equals(PieceNames.ROOK) &&
                            piece.getColor().equals(PlayerColor.WHITE) &&
                            piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
            if (!expectedWhiteRookh1Status) {
                throw new RuntimeException("There should be a white rook in h1 which has never moved before");
            }
            chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
            chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
            chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
            chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
        } else {
            if (fenSection.equals("KQq")) {
                Piece piece = chessboard.getPiece(0,4);
                boolean expectedBlackKingStatus =
                        piece.getName().equals(PieceNames.KING) &&
                                piece.getColor().equals(PlayerColor.BLACK) &&
                                (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
                if (!expectedBlackKingStatus) {
                    throw new RuntimeException("The black king should be in e8 and should have never moved before.");
                }
                piece = chessboard.getPiece(7,4);
                boolean expectedWhiteKingStatus =
                        piece.getName().equals(PieceNames.KING) &&
                                piece.getColor().equals(PlayerColor.WHITE) &&
                                (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
                if (!expectedWhiteKingStatus) {
                    throw new RuntimeException("The white king should be in e1 and should have never moved before.");
                }
                piece = chessboard.getPiece(0, 0);
                boolean expectedBlackRooka8Status =
                        piece.getName().equals(PieceNames.ROOK) &&
                                piece.getColor().equals(PlayerColor.BLACK) &&
                                piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                if (!expectedBlackRooka8Status) {
                    throw new RuntimeException("There should be a black rook in a8 which has never moved before");
                }
                piece = chessboard.getPiece(7, 0);
                boolean expectedWhiteRooka1Status =
                        piece.getName().equals(PieceNames.ROOK) &&
                                piece.getColor().equals(PlayerColor.WHITE) &&
                                piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                if (!expectedWhiteRooka1Status) {
                    throw new RuntimeException("There should be a white rook in a1 which has never moved before");
                }
                piece = chessboard.getPiece(7, 7);
                boolean expectedWhiteRookh1Status =
                        piece.getName().equals(PieceNames.ROOK) &&
                                piece.getColor().equals(PlayerColor.WHITE) &&
                                piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                if (!expectedWhiteRookh1Status) {
                    throw new RuntimeException("There should be a white rook in h1 which has never moved before");
                }
                chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
                chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
            } else {
                if (fenSection.equals("Kkq")) {
                    Piece piece = chessboard.getPiece(0,4);
                    boolean expectedBlackKingStatus =
                            piece.getName().equals(PieceNames.KING) &&
                                    piece.getColor().equals(PlayerColor.BLACK) &&
                                    (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
                    if (!expectedBlackKingStatus) {
                        throw new RuntimeException("The black king should be in e8 and should have never moved before.");
                    }
                    piece = chessboard.getPiece(7,4);
                    boolean expectedWhiteKingStatus =
                            piece.getName().equals(PieceNames.KING) &&
                                    piece.getColor().equals(PlayerColor.WHITE) &&
                                    (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
                    if (!expectedWhiteKingStatus) {
                        throw new RuntimeException("The white king should be in e1 and should have never moved before.");
                    }
                    piece = chessboard.getPiece(0, 0);
                    boolean expectedBlackRooka8Status =
                            piece.getName().equals(PieceNames.ROOK) &&
                                    piece.getColor().equals(PlayerColor.BLACK) &&
                                    piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                    if (!expectedBlackRooka8Status) {
                        throw new RuntimeException("There should be a black rook in a8 which has never moved before");
                    }
                    piece = chessboard.getPiece(0, 7);
                    boolean expectedBlackRookh8Status =
                            piece.getName().equals(PieceNames.ROOK) &&
                                    piece.getColor().equals(PlayerColor.BLACK) &&
                                    piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                    if (!expectedBlackRookh8Status) {
                        throw new RuntimeException("There should be a black rook in h8 which has never moved before");
                    }
                    piece = chessboard.getPiece(7, 7);
                    boolean expectedWhiteRookh1Status =
                            piece.getName().equals(PieceNames.ROOK) &&
                                    piece.getColor().equals(PlayerColor.WHITE) &&
                                    piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                    if (!expectedWhiteRookh1Status) {
                        throw new RuntimeException("There should be a white rook in h1 which has never moved before");
                    }
                    chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
                    chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
                    chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                    chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
                } else {
                    if (fenSection.equals("Qkq")) {
                        Piece piece = chessboard.getPiece(0,4);
                        boolean expectedBlackKingStatus =
                                piece.getName().equals(PieceNames.KING) &&
                                        piece.getColor().equals(PlayerColor.BLACK) &&
                                        (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
                        if (!expectedBlackKingStatus) {
                            throw new RuntimeException("The black king should be in e8 and should have never moved before.");
                        }
                        piece = chessboard.getPiece(7,4);
                        boolean expectedWhiteKingStatus =
                                piece.getName().equals(PieceNames.KING) &&
                                        piece.getColor().equals(PlayerColor.WHITE) &&
                                        (piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED));
                        if (!expectedWhiteKingStatus) {
                            throw new RuntimeException("The white king should be in e1 and should have never moved before.");
                        }
                        piece = chessboard.getPiece(0, 0);
                        boolean expectedBlackRooka8Status =
                                piece.getName().equals(PieceNames.ROOK) &&
                                        piece.getColor().equals(PlayerColor.BLACK) &&
                                        piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                        if (!expectedBlackRooka8Status) {
                            throw new RuntimeException("There should be a black rook in a8 which has never moved before");
                        }
                        piece = chessboard.getPiece(0, 7);
                        boolean expectedBlackRookh8Status =
                                piece.getName().equals(PieceNames.ROOK) &&
                                        piece.getColor().equals(PlayerColor.BLACK) &&
                                        piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                        if (!expectedBlackRookh8Status) {
                            throw new RuntimeException("There should be a black rook in h8 which has never moved before");
                        }
                        piece = chessboard.getPiece(7, 7);
                        boolean expectedWhiteRookh1Status =
                                piece.getName().equals(PieceNames.ROOK) &&
                                        piece.getColor().equals(PlayerColor.WHITE) &&
                                        piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED);
                        if (!expectedWhiteRookh1Status) {
                            throw new RuntimeException("There should be a white rook in h1 which has never moved before");
                        }
                        chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
                        chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                        chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                        chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
                    } else {
                        throw new RuntimeException("The 3-char arg string " + fenSection + " is wrong.");
                    }
                }
            }
        }
    }

    private void compute2CharCastlingRights(String fenSection) {
        log.debug("fenSection = " + fenSection);
        assert fenSection.trim().length() == 2 : "Castle rights should be 2 chars long in this case";
        if (fenSection.equals("KQ")) {
            assert chessboard.getPiece(7,4).getName().equals(PieceNames.KING) &&
                    chessboard.getPiece(7,4).getColor().equals(PlayerColor.WHITE) &&
                    chessboard.getPiece(7, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                            PieceStatus.WAS_NEVER_MOVED) :
                    "The white king should be at home and should have never moved before.";
            assert chessboard.getPiece(7, 0).getName().equals(PieceNames.ROOK) &&
                    chessboard.getPiece(7, 0).getColor().equals(PlayerColor.WHITE) &&
                    chessboard.getPiece(7, 0).getIsFlaggedAsHavingAlreadyMoved().equals(
                            PieceStatus.WAS_NEVER_MOVED) :
                    "There should be a black rook in (7,0) which has never moved before";
            assert chessboard.getPiece(7, 7).getName().equals(PieceNames.ROOK) &&
                    chessboard.getPiece(7, 7).getColor().equals(PlayerColor.WHITE) &&
                    chessboard.getPiece(7, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                            PieceStatus.WAS_NEVER_MOVED) :
                    "There should be black rook in (7,7) which has never moved before";
            chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
            chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
            chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
            chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
        } else {
            if (fenSection.equals("Kk")) {
                assert chessboard.getPiece(0,4).getName().equals(PieceNames.KING) &&
                        chessboard.getPiece(0,4).getColor().equals(PlayerColor.BLACK) &&
                        chessboard.getPiece(0, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "The black king should be at home and should have never moved before.";
                assert chessboard.getPiece(7,4).getName().equals(PieceNames.KING) &&
                        chessboard.getPiece(7,4).getColor().equals(PlayerColor.WHITE) &&
                        chessboard.getPiece(7, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "The white king should be at home and should have never moved before.";
                assert chessboard.getPiece(0, 7).getName().equals(PieceNames.ROOK) &&
                        chessboard.getPiece(0, 7).getColor().equals(PlayerColor.BLACK) &&
                        chessboard.getPiece(0, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "There should be a black rook in (0,7) which has never moved before";
                assert chessboard.getPiece(7, 7).getName().equals(PieceNames.ROOK) &&
                        chessboard.getPiece(7, 7).getColor().equals(PlayerColor.WHITE) &&
                        chessboard.getPiece(7, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "There should be black rook in (7,7) which has never moved before";
                chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
                chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
            } else {
                if (fenSection.equals("Kq")) {
                    assert chessboard.getPiece(0,4).getName().equals(PieceNames.KING) &&
                            chessboard.getPiece(0,4).getColor().equals(PlayerColor.BLACK) &&
                            chessboard.getPiece(0, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                    PieceStatus.WAS_NEVER_MOVED) :
                            "The black king should be at home and should have never moved before.";
                    assert chessboard.getPiece(7,4).getName().equals(PieceNames.KING) &&
                            chessboard.getPiece(7,4).getColor().equals(PlayerColor.WHITE) &&
                            chessboard.getPiece(7, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                    PieceStatus.WAS_NEVER_MOVED) :
                            "The white king should be at home and should have never moved before.";
                    assert chessboard.getPiece(0, 0).getName().equals(PieceNames.ROOK) &&
                            chessboard.getPiece(0, 0).getColor().equals(PlayerColor.BLACK) &&
                            chessboard.getPiece(0, 0).getIsFlaggedAsHavingAlreadyMoved().equals(
                                    PieceStatus.WAS_NEVER_MOVED) :
                            "There should be a black rook in (0,0) which has never moved before";
                    assert chessboard.getPiece(7, 7).getName().equals(PieceNames.ROOK) &&
                            chessboard.getPiece(7, 7).getColor().equals(PlayerColor.WHITE) &&
                            chessboard.getPiece(7, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                                    PieceStatus.WAS_NEVER_MOVED) :
                            "There should be black rook in (7,7) which has never moved before";
                    chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
                    chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                    chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
                    chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                } else {
                    if (fenSection.equals("Qk")) {
                        assert chessboard.getPiece(0,4).getName().equals(PieceNames.KING) &&
                                chessboard.getPiece(0,4).getColor().equals(PlayerColor.BLACK) &&
                                chessboard.getPiece(0, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                        PieceStatus.WAS_NEVER_MOVED) :
                                "The black king should be at home and should have never moved before.";
                        assert chessboard.getPiece(7,4).getName().equals(PieceNames.KING) &&
                                chessboard.getPiece(7,4).getColor().equals(PlayerColor.WHITE) &&
                                chessboard.getPiece(7, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                        PieceStatus.WAS_NEVER_MOVED) :
                                "The white king should be at home and should have never moved before.";
                        assert chessboard.getPiece(0, 7).getName().equals(PieceNames.ROOK) &&
                                chessboard.getPiece(0, 7).getColor().equals(PlayerColor.BLACK) &&
                                chessboard.getPiece(0, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                                        PieceStatus.WAS_NEVER_MOVED) :
                                "There should be a black rook in (0,7) which has never moved before";
                        assert chessboard.getPiece(7, 0).getName().equals(PieceNames.ROOK) &&
                                chessboard.getPiece(7, 0).getColor().equals(PlayerColor.WHITE) &&
                                chessboard.getPiece(7, 0).getIsFlaggedAsHavingAlreadyMoved().equals(
                                        PieceStatus.WAS_NEVER_MOVED) :
                                "There should be a white rook in (7,0) which has never moved before";
                        chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
                        chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                        chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                        chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
                    } else {
                        if (fenSection.equals("Qq")) {
                            assert chessboard.getPiece(0,4).getName().equals(PieceNames.KING) &&
                                    chessboard.getPiece(0,4).getColor().equals(PlayerColor.BLACK) &&
                                    chessboard.getPiece(0, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                            PieceStatus.WAS_NEVER_MOVED) :
                                    "The black king should be at home and should have never moved before.";
                            assert chessboard.getPiece(7,4).getName().equals(PieceNames.KING) &&
                                    chessboard.getPiece(7,4).getColor().equals(PlayerColor.WHITE) &&
                                    chessboard.getPiece(7, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                            PieceStatus.WAS_NEVER_MOVED) :
                                    "The white king should be at home and should have never moved before.";
                            assert chessboard.getPiece(0, 7).getName().equals(PieceNames.ROOK) &&
                                    chessboard.getPiece(0, 7).getColor().equals(PlayerColor.BLACK) &&
                                    chessboard.getPiece(0, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                                            PieceStatus.WAS_NEVER_MOVED) :
                                    "There should be a black rook in (0,7) which has never moved before";
                            assert chessboard.getPiece(7, 0).getName().equals(PieceNames.ROOK) &&
                                    chessboard.getPiece(7, 0).getColor().equals(PlayerColor.WHITE) &&
                                    chessboard.getPiece(7, 0).getIsFlaggedAsHavingAlreadyMoved().equals(
                                            PieceStatus.WAS_NEVER_MOVED) :
                                    "There should be a black rook in (7,0) which has never moved before";
                            chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
                            chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                            chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                            chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                        } else {
                            if (fenSection.equals("kq")) {
                                assert chessboard.getPiece(0,4).getName().equals(PieceNames.KING) &&
                                        chessboard.getPiece(0,4).getColor().equals(PlayerColor.BLACK) &&
                                        chessboard.getPiece(0, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                                PieceStatus.WAS_NEVER_MOVED) :
                                        "The black king should be at home and should have never moved before.";
                                assert chessboard.getPiece(0, 7).getName().equals(PieceNames.ROOK) &&
                                        chessboard.getPiece(0, 7).getColor().equals(PlayerColor.BLACK) &&
                                        chessboard.getPiece(0, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                                                PieceStatus.WAS_NEVER_MOVED) :
                                        "There should be a black rook in (0,7) which has never moved before";
                                assert chessboard.getPiece(0, 0).getName().equals(PieceNames.ROOK) &&
                                        chessboard.getPiece(0, 0).getColor().equals(PlayerColor.BLACK) &&
                                        chessboard.getPiece(0, 0).getIsFlaggedAsHavingAlreadyMoved().equals(
                                                PieceStatus.WAS_NEVER_MOVED) :
                                        "There should be a black rook in (0,0) which has never moved before";
                                chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
                                chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                                chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
                            } else {
                                assert false : "The 2-char arg string " + fenSection + " is wrong.";
                            }
                        }
                    }
                }
            }
        }
    }

    private void compute1charCastlingRights(String fenSection) {
        assert fenSection.length() == 1 : "Castle rights should be one char long in this case";
        switch (fenSection) {
            case "-" -> {
                log.info("This case is independent from a king or a rook having already moved.");
                chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
            }
            case "K" -> {
                Piece piece = chessboard.getPiece(7,4);
                assert piece.getName().equals(PieceNames.KING) &&
                        piece.getColor().equals(PlayerColor.WHITE) &&
                        piece.getIsFlaggedAsHavingAlreadyMoved().equals(PieceStatus.WAS_NEVER_MOVED) :
                        "The white king should be at home and should have never moved before.";
                assert chessboard.getPiece(7, 7).getName().equals(PieceNames.ROOK) &&
                        chessboard.getPiece(7, 7).getColor().equals(PlayerColor.WHITE) &&
                        chessboard.getPiece(7, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "There should be black rook in (7,7) which has never moved before";
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(true);
                chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
            }
            case "Q" -> {
                assert chessboard.getPiece(7, 4).getName().equals(PieceNames.KING) &&
                        chessboard.getPiece(7, 4).getColor().equals(PlayerColor.WHITE) &&
                        chessboard.getPiece(7, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "The white king should be at home and should have never moved before.";
                assert chessboard.getPiece(7, 0).getName().equals(PieceNames.ROOK) &&
                        chessboard.getPiece(7, 0).getColor().equals(PlayerColor.WHITE) &&
                        chessboard.getPiece(7, 0).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "There should be a white rook in (7,0) which has never moved before";
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(true);
                chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
            }
            case "k" -> {
                assert chessboard.getPiece(0, 4).getName().equals(PieceNames.KING) &&
                        chessboard.getPiece(0, 4).getColor().equals(PlayerColor.BLACK) &&
                        chessboard.getPiece(0, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED):
                        "The black king should be at home and should have never moved before.";
                assert chessboard.getPiece(0, 7).getName().equals(PieceNames.ROOK) &&
                        chessboard.getPiece(0, 7).getColor().equals(PlayerColor.BLACK) &&
                        chessboard.getPiece(0, 7).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "There should be a black rook in (0,7) which has never moved before";
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
                chessboard.setBlackQueensideCastlingPossibleFromFEN(false);
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
                chessboard.setBlackKingsideCastlingPossibleFromFEN(true);
            }
            case "q" -> {
                assert chessboard.getPiece(0, 4).getName().equals(PieceNames.KING) &&
                        chessboard.getPiece(0, 4).getColor().equals(PlayerColor.BLACK) &&
                        chessboard.getPiece(0, 4).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "The black king should be at home and should have never moved before.";
                assert chessboard.getPiece(0, 0).getName().equals(PieceNames.ROOK) &&
                        chessboard.getPiece(0, 0).getColor().equals(PlayerColor.BLACK) &&
                        chessboard.getPiece(0, 0).getIsFlaggedAsHavingAlreadyMoved().equals(
                                PieceStatus.WAS_NEVER_MOVED) :
                        "There should be a black rook in (0,0) which has never moved before";
                chessboard.setBlackQueensideCastlingPossibleFromFEN(true);
                chessboard.setBlackKingsideCastlingPossibleFromFEN(false);
                chessboard.setWhiteQueensideCastlingPossibleFromFEN(false);
                chessboard.setWhiteKingsideCastlingPossibleFromFEN(false);
            }
            default -> throw new IllegalStateException("The 1-char arg string " + fenSection + " is wrong.");
        }
    }

    private void fromFENToChessboard(String fenPosition) {
        int col = 0;
        int row = 0;
        for (char symbol : fenPosition.toCharArray()) {
            log.debug("Symbol just read: {}", symbol);
            if (symbol == '/') {
                col = 0;
                log.debug("Switching from row {} to row {}", row, row + 1);
                row++;
            } else {
                if (Character.isDigit(symbol)) {
                    int numOfEmptySquares = Integer.parseInt(String.valueOf(symbol));
                    log.debug("I am about to set {} empty squares.", numOfEmptySquares);
                    for (int i = 0; i < numOfEmptySquares; i++) {
                        log.debug("At coordinates {},{} I just created an empty square.", row, col);
                        chessboard.setEmpty(row, col);
                        col++;
                    }
                } else {
                    Piece piece = ObjectFactory.getPieceFromFENSymbol(symbol);
                    if (piece.getName().equals(PieceNames.KING)) {
                        King king = (King) piece;
                        if (king.getColor().equals(PlayerColor.BLACK)) {
                            chessboard.setBlackKingPosition(new Position(row, col));
                            if (!(row == 0 && col == 4)) {
                                king.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                                log.debug("Black King is flagged as having moved because it is not on e8.");
                                assert !chessboard.isBlackKingsideCastlingPossibleFromFEN() &&
                                        !chessboard.isBlackQueensideCastlingPossibleFromFEN() : "Black cannot castle.";
                            } else{
                                king.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_NEVER_MOVED);
                            }
                        } else {
                            chessboard.setWhiteKingPosition(new Position(row, col));
                            if (!(row == 7 && col == 4)) {
                                king.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                                log.debug("White King is flagged as having moved because it is not on e1.");
                                assert !chessboard.isWhiteKingsideCastlingPossibleFromFEN() &&
                                        !chessboard.isWhiteQueensideCastlingPossibleFromFEN() : "White cannot castle.";
                            } else{
                                king.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_NEVER_MOVED);
                            }
                        }
                    }
                    if (piece.getName().equals(PieceNames.ROOK)) {
                        Rook rook = (Rook) piece;
                        if (rook.getColor().equals(PlayerColor.BLACK)) {
                            if (row != 0 || (col != 0 && col != 7)){
                                rook.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                                log.debug("Black Rook {} is flaggedAsHavingAlreadyMoved because it is not " +
                                        "on any of its initial positions.", rook);
                            } else {
                                rook.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_NEVER_MOVED);
                            }
                        } else {
                            if (row != 7 || (col != 0 && col != 7)) {
                                rook.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_ALREADY_MOVED);
                                log.debug("White Rook {} is flaggedAsHavingAlreadyMoved because it is not on any of its initial positions.", rook);
                            } else{
                                rook.setIsFlaggedAsHavingAlreadyMoved(PieceStatus.WAS_NEVER_MOVED);
                            }
                        }
                    }
                    chessboard.setPiece(piece, row, col);
                    log.debug("At coordinates {}, {} I just placed a {} {}", row, col, piece.getColor(), piece.getName());
                    log.debug("Has piece moved already? {}", piece.getIsFlaggedAsHavingAlreadyMoved());
                    col++;
                }
            }
        }
    }

    private void createDoubleMoveFromFEN(Position lastMoveFromPosition, Position lastMoveToPosition) {
        log.debug("Last move from position: {}, last move to position: {}", lastMoveFromPosition, lastMoveToPosition);
        log.debug("{} has to move. Position: {}", chessboard.getCurrentPlayerColor(), chessboard);
        chessboard.setPiece(chessboard.getPiece(lastMoveToPosition), lastMoveFromPosition);
        log.debug("Position after setting piece: {}", chessboard);
        chessboard.setEmpty(lastMoveToPosition);
        log.debug("Position after setting empty: {}", chessboard);
        DoublePawnMove doublePawnMove = new DoublePawnMove(lastMoveFromPosition, lastMoveToPosition, chessboard);
        if (doublePawnMove.isLegal(chessboard)){
            doublePawnMove.execute(chessboard);
            chessboard.setLastExecutedMove(doublePawnMove);
        }
    }

    public void makeMove (@NonNull List<Move> legalMovesForColor, @NonNull Move move) {
        log.debug("About to execute {} move {}", move.getName(), move);
        boolean isCaptureOrPawnMove = move.execute(chessboard);
        if (isCaptureOrPawnMove) {
            log.debug("Reinitializing counter of non-capture and non-pawn moves to 1.");
            numberOfNonCaptureNonPawnMoves = 1;
            //TODO: re-introduce gameStateHistory for the 50 moves draw
            //gameStateHistory.clear();
        } else {
            numberOfNonCaptureNonPawnMoves++;
            log.debug("Incrementing numberOfNonCaptureNonPawnMoves counter to {}.", numberOfNonCaptureNonPawnMoves);
        }
        partialListOfExecutedMoves.add(move);
        totalListOfExecutedMoves.add(move);
        listOfReExecutableMoves.add(move);
        log.debug("Partial list of executed moves: {}", partialListOfExecutedMoves);
        log.debug("Total list of executed moves: {}", totalListOfExecutedMoves);
        log.debug("Total list of re-executable moves: {}", listOfReExecutableMoves);
        log.debug("About to set last executed move to {} for {}", move, chessboard.getCurrentPlayerColor());
        chessboard.setLastExecutedMove(move);
        listOfReExecutableMoves.clear();
        log.trace("Command history: {}", commandHistory);
        commandHistory.add (move.toString());
        LocalGameState localGameStateAfterMakeMove = new LocalGameState(chessboard);
        Long zobristKeyAfterMakeMove = chessboard.getNewZobristKey(localGameStateAfterMakeMove);
        log.debug("Local state after making move {}: {}", move, localGameStateAfterMakeMove);
        if (chessboard.containsZobristKey(zobristKeyAfterMakeMove)) {
            int numberOfOccurrences = chessboard.getZobristValue(zobristKeyAfterMakeMove);
            numberOfOccurrences++;
            log.debug("The current position has been reached {} times.", numberOfOccurrences);
            chessboard.saveZobristEntry(zobristKeyAfterMakeMove, numberOfOccurrences);
        } else {
            chessboard.saveZobristEntry(zobristKeyAfterMakeMove, 1);
        }
        checkGameOver(legalMovesForColor, chessboard, zobristKeyAfterMakeMove);
        if (isGameOver()) {
            commandHistory.add("Game over");
            log.debug("Game Over. Game result: {}. Analysis can continue if needed.", getGameResult());
        }  else {
            log.debug("No game ending condition found.");
        }
    }

    public void undo (@NonNull Move move, LocalGameState localGameStateBeforeMakeMove) {
        assert chessboard.isEmpty(move.getFrom()) : "To be able to undo move " + move +
                " the original 'from' position " + move.getFrom() + " should be empty." +
                " There is instead a " + chessboard.getPiece(move.getFrom());
        assert !(chessboard.isEmpty(move.getTo())): "To be able to undo move " + move +
                " the destination position " + move.getTo() + " should contain a piece." + chessboard;
        log.trace("chessboard before undo of move {}: {}", move, chessboard);
        log.debug("Move to undo: {}", move);
        log.debug("Key associated to local state before execute: {}.", localGameStateBeforeMakeMove.getZobristKey());
       // log.debug("List of keys saved in memory: {}", chessboard.getZobristListOfKeys());
        assert chessboard.containsZobristKey(localGameStateBeforeMakeMove.getZobristKey()) : "Zobrist key "
                 + localGameStateBeforeMakeMove.getZobristKey() + " must exist in memory before move " + move +
                " can be undone.";
        assert chessboard.getZobristValue(localGameStateBeforeMakeMove.getZobristKey()) >= 1 :
                "Value associated to key from localGameStateBeforeExecute must be at least 1.";;
      //  chessboard.switchCurrentPlayerColor();
        Command poppedNonCaptureNonPawnCommand = pop (partialListOfExecutedMoves);
        log.debug("poppedNonCaptureNonPawnCommand: {}", poppedNonCaptureNonPawnCommand);
        if(poppedNonCaptureNonPawnCommand != null){
            Move moveToUndoFromListOfExecuted = (Move) poppedNonCaptureNonPawnCommand;
            assert moveToUndoFromListOfExecuted.equals(move) :
                    "Move to undo should be the same as move on top of stack of executed moves." ;
    //        if (isGameOver()) {
    //            log.debug("Send 'game over' event to GUI, console, and/or evaluation engine.");
    //        }
            move.undo (chessboard, localGameStateBeforeMakeMove);
            numberOfNonCaptureNonPawnMoves--;
            log.debug("Decrementing numberOfNonCaptureNonPawnMoves counter to {}.", numberOfNonCaptureNonPawnMoves);
    //        chessboard.setLastExecutedMove((Move) totalListOfExecutedMoves.peek());
            chessboard.setLastExecutedMove(localGameStateBeforeMakeMove.getLastExecutedMove());
            log.info("After undoing move: {} last executed move is now {}", move, partialListOfExecutedMoves.peek());
            commandHistory.add (move + " undone");
        } else {
            commandHistory.add ("Undo not possible.");
            log.debug("There is no move to undo.");
        }
    }

    public boolean isGameOver(){
        return !(gameResult.winner().equals(PlayerColor.UNDEFINED));
    }

    public void checkGameOver(List<Move> legalMovesForColor, Board chessboard, Long zobristKey) {
        log.error("Looking for checkmates, stalemates, and different kinds of draws...");
        if (legalMovesForColor.isEmpty()) {
            log.error("{} has no legal moves.", chessboard.getCurrentPlayerColor());
            if (chessboard.isPlayerInCheck(chessboard.getCurrentPlayerColor())) {
                gameResult = new GameResult(PlayerColor.getOpponentColor(chessboard.getCurrentPlayerColor()),
                        GameEndReason.CHECKMATE);
            } else {
                gameResult = new GameResult(PlayerColor.GRAY, GameEndReason.STALEMATE_DRAW);
            }
        } else {
            if (chessboard.isPlayerInCheck(chessboard.getCurrentPlayerColor())) {
                log.error("{} is in check.", chessboard.getCurrentPlayerColor());
            } else {
                log.error("{} is not in check.", chessboard.getCurrentPlayerColor());
            }
            if (chessboard.isInsufficientMaterialDraw()) {
                gameResult = new GameResult(PlayerColor.GRAY, GameEndReason.INSUFFICIENT_MATERIAL_DRAW);
            }
            if (isThreefoldRepetitionDraw(zobristKey)) {
                gameResult = new GameResult(PlayerColor.GRAY, GameEndReason.THREEFOLD_REPETITION_DRAW);
            }
            if (isFiftyMovesRuleDraw()) {
                gameResult = new GameResult(PlayerColor.GRAY, GameEndReason.FIFTY_MOVES_RULE_DRAW);
            }
            //TODO add two more outcomes: resignation and agreed draw.
        }
        if (isGameOver()){
            log.debug("GAME OVER. Game result: {}", getGameResult());
        } else {
            log.debug("There are no checkmates, stalemates, or insufficient material on the board.");
        }
        log.debug("Checkers pieces: {}", ((chessboard.getCheckerPieces().isEmpty()) ?
                "None" : chessboard.getCheckerPieces().toString()));
    }

    private Command pop (List<Command> commandList) {
        if(!commandList.isEmpty()) {
            return commandList.remove(commandList.size() - 1);
        } else {
            return null;
        }
    }

    private boolean isFiftyMovesRuleDraw (){
        int fullMoves = numberOfNonCaptureNonPawnMoves / 2;
        return (fullMoves == 50);
    }

    private boolean isThreefoldRepetitionDraw(Long zobristKey){
        if (chessboard.containsZobristKey(zobristKey)) {
            int value = chessboard.getZobristValue(zobristKey);
            log.debug("zobristKey: {} encountered {} times.", zobristKey, value);
            return (value >= 3);
        }
        return  false;
    }
}