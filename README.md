An attempt at programming a chess bot using JavaFX integrated within the Spring framework.

# Perft structure
Assume to have a position in which white, moving first, has 2 possible moves: Wm1 and Wm2.
Assume that at Wm1 correspond 2 moves for black: Bm1 and Bm2, and
Assume that at Wm2 correspond 3 moves for black: Bm1, Bm3, and Bm4.
We want to compute perft (maxDepth, currentDepth), in this case perft (2,2).
0.0 Compute perft (2,2). currentDepth at entry is 2
1.0 if currentDepth is 0:
1.1 Switch color to black.
1.2 Return 1 (and go back to currentDepth 1).
2a. currentDepth is now 2, that is, what it was before 1.0.
2b. Compute the legal moves for white: {Wm1, Wm2}. 
2c. Resources: one loop to find legal moves. One exec and one undo per pseudolegal move.
3a. Loop through legal moves for white. For each legal move:
3.1. Compute and save local state.
3.2. Make move (includes execute).
3.3. Switch color to black.
3.4. Compute perft (2,1). This is a recursive call bringing us to currentDepth 1.
3.5a. Once we come back from 3.4, currentDepth is 2 because it was 2 before the recursive call.
3.5b. Undo white move made at 3.2 using the previously saved local state.
3.6. Compute a new local state and compare it with the previously saved one (they must be equal).
3b. Loop end.
4. Switch color to white.
5. return number of leaves.
6. The order in which moves are executed and undone is (X: exec; U: undo; W: white; B: black):
X_Wm1,X_Bm1,U_Bm1,X_Bm2,U_Bm2,U_Wm1,X_Wm2,X_Bm1,U_Bm1,X_Bm3,U_Bm3,X_Bm4,U_Bm4,U_Wm2.

# Progress Log
2024-9-10: The GUI allows two humans to play a game of chess according to the rules.
There is a legal moves generator that to generate all moves at depth 5 takes 5m:25s (uses Perft).
I'll try to improve on this, ideally it should take < 1 sec.
2024-9-12
# Programming tasks
## Chessboard representation
### Object-oriented representation
### Bitboard representation
## Moves generation (depth 1, current color, no metadata)
### King moves generation
A king cannot move to tiles controlled by enemy pieces or occupied by friendly pieces.
A king cannot be captured.
Exit generation if checkmate
Exit generation if stalemate
      2.1.3 Restrict number of moves if in double check
      2.1.4 Restrict number of moves if in check
      2.1.5 Discovered checks and pins
        A pinned piece is a piece whose movement is restricted to certain tiles. In fact by moving to one of the 
        forbidden tiles it would discover a check to the enemy king and this would be against the rules.
        Pins can only be caused by the opponent's sliding pieces (rooks, bishops, and queens are therefore the only 
        possible pinners). Pawns and knights, in addition to sliding pieces, can be used to uncover a discovery 
        check by a friendly piece and act as pinned pieces when the pinner is an opponent's sliding piece.
        To detect pins (pinned pieces and the tiles they control) programmatically we can compute an "x-ray attack set",
        that is, extract all the possible tiles reachable from the king's tile as if it were a queen. The tiles occupied
        by friendly pieces must be excluded (but the tiles beyond those must be counted, hence x-ray attack), 
        and the tiles occupied by enemy sliding pieces (excluding enemy pieces in addition to the first). 
        Given an x-ray direction out of the 8 available, we then start from the current player's king tile and then 
        proceed with an outer loop for the 8 directions and an inner loop looking for max one pinner and max one pinned 
        piece for each direction. This is what can happen:
         1) A friendly piece is encountered first. 
            1.1 Record the friendly piece as potentially pinned piece.
            1.2 Continue searching in same direction until reaching chessboard border (break inner loop, nothing found).
            While searching, count the tiles and associate them to the potential pinned piece.
            1.3 If before reaching the border you find an enemy sliding piece lying on the same direction, then you have
            a pinner piece, and a pinned piece from 1).
            1.4 If before reaching the border you find a second friendly piece in the same direction instead of an enemy
            one, then you can break the inner loop (nothing found). 
            1.5 If after step 1.3 before reaching the border you find another friendly piece in the same direction, 
            then you can break the inner loop. The first friendly piece found is pinned and the first enemy piece found 
            is a pinner.  
         2) An enemy piece is encountered first. If it's a sliding piece then your king is under check.
         3) At this point you should have a data structure (likely a hash map) containing pinned pieces with their
            reachable tiles.
                     2.1.6 Castle
                     2.1.6.1 Kingside castle
                     2.1.6.2 Queenside castle
                     2.1.6.3 Castle restrictions
                     2.1.6.3.1 King never moved
                     2.1.6.3.2 Rook never moved
                     2.1.6.3.3 King not in check
                     2.1.6.3.4 Tiles between king and rook are empty
                     2.1.6.3.4 Tiles between king and rook are not controlled by enemy pieces
                     2.2 Sliding pieces move generation
                     2.2.1 Bishop moves generation
                     2.2.1.1 Restrict number of moves if pinned
                     2.2.1.2 Consider checks (direct or discovered)
                     2.2.2 Rook moves generation
                     2.2.2.1 Restrict number of moves if pinned
                     2.2.2.2 Consider checks (direct or discovered)
                     2.2.3 Queen moves generation
                     2.2.3.1 Restrict number of moves if pinned
                     2.2.3.2 Consider checks (direct or discovered)
                     2.3 Knight moves generation
                     2.3.1 Restrict number of moves if pinned
                     2.3.2 Consider checks (direct or discovered)
                     2.4 Pawn moves generation
                     2.4.1 Restrict number of moves if pinned
                     2.4.2 Consider en passant captures
                     2.4.3 Consider checks (direct or discovered)
                     2.4.4 Consider promotions
Moves generation (depth > 1, alternate colors)
   3.1 For each move generated at depth d: switch color and generate all possible moves for current (d+1) depth
   3.2 Exit current depth and go back to previous depth (d-1) if checkmate or stalemate
   3.3 Execute move and save board state
   3.4 Board state (saved immediately after a move is played)
    3.4.1 move played (from/to)
    3.4.2 captured piece if applicable
    3.4.3 if pawn: en passant status (ready to capture/be captured)
    3.4.4 if promoted pawn: promotion piece
    3.4.5 if king: impossibility to castle status
    3.4.6 (double) check status on board for color
    3.4.7 if rook: impossibility to castle kingside/queenside status (depending on which rook it is)
   3.5 undo move and restore board state.
   4.2 Write as many unit tests as possible to test every aspect of your program in isolation.
   4.3 Check correctness using assert instructions (use Design by Contract for consistency)
   4.4 Check correctness using perft function and compare number of generated positions with Stockfish.
   4.5 Check performance (secondary to move evaluation performance)
Statistics
   5.1 Counters (have dependencies on each other):
   5.1.1 Moves: reflect leaves of the generated tree, aka nodes at max depth.
   5.1.2 Double checks: reflect the number of double checks. Each double check is NOT counted as 2 simple checks as well (TBC).
   5.1.3 Discovery checks: reflect the number of discovery checks. If applicable, reflect the number of double checks as well.
   Each discovery check is NOT counted as 2 simple checks as well (TBC).
   5.1.4 Checkmates: reflect the number of checkmates. Each checkmate is not counted as a check (TBC).
   5.1.5 Checks: single checks (no checkmates, no double checks), discovery checks which are not double checks.
   5.1.6 Stalemates: reflect the number of stalemates.
   5.1.7 Captures: reflect the number of captures at max depth multiplied by depth plus the number of capture at max depth - 1
   multiplied by depth -1 etc. until depth 0.
   5.1.8 En passant captures: reflect the number of en passant captures at max depth multiplied by depth plus the number of
   en passant capture at max depth - 1 multiplied by depth -1 etc. until depth 0. 
Move evaluation
   6.1 Add evaluation to each move based on certain rules
   6.2 Program rules based on human experience
   6.3 Let program find its own rules by learning them when playing games against itself (use reinforcement learning).
Optimization
   7.1 