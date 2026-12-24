package com.marcopiccionitraining.parkychess.model.utils;

import com.marcopiccionitraining.parkychess.model.PlayerColor;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.util.Collection;
import java.util.HashMap;

public class MoveGeneratorStatistics {

    @Getter @Setter
    private long numberOfLeaves;
  //  private final HashMap<PlayerColor, HashMap<String, Long>> movesMap;
    /**
     * key: depth.
     * values: number of positions associated to each legal black move.
     */
    private final HashMap<Integer, HashMap<String, Long>>  blackMovesPerDepth = new HashMap<>();
   // private final HashMap<String, Long> blackMovesMap;
    /**
     * key: depth.
     * value: map key: a legal white move
     *            value: the number of positions associated to key.
     */
  //  private final HashMap<Integer, HashMap<String, Long>>  whiteMovesPerDepth = new HashMap<>();
    private final HashMap<String, Long> movesMap;

    private final HashMap<Integer, Long> numberOfCapturesPerDepth;
    @Getter @Setter
    private long numberOfCaptures;
    @Getter @Setter
    private long numberOfEnPassantCaptures;
    @Getter @Setter
    private long numberOfChecks;
    @Getter @Setter
    private long numberOfDiscoveryChecks;
    @Getter @Setter
    private long numberOfDoubleChecks;
    @Getter @Setter
    private long numberOfCheckmates;
    @Getter @Setter
    private long numberOfStalemates;
    @Getter @Setter
    private long numberOfCastles;
    @Getter @Setter
    private long numberOfPromotions;

    public MoveGeneratorStatistics(){
        numberOfCapturesPerDepth = new HashMap<>();
   //     blackMovesMap = new HashMap<>();
   //     whiteMovesMap = new HashMap<>();
        movesMap = new HashMap<>();
  //    HashMap<String, Long> whiteMovesMap = new HashMap<>();
    //    movesMap.put(PlayerColor.WHITE, whiteMovesMap);
    //    HashMap<String, Long> blackMovesMap = new HashMap<>();
    //    movesMap.put(PlayerColor.BLACK, blackMovesMap);
    }
  /*  public void addMoveNodes(PlayerColor superKey, String key, Long numNodes){
        HashMap<String, Long> coloredMovesMap = movesMap.get(superKey);
        if (coloredMovesMap.containsKey(key)) {
            Long currentValue = coloredMovesMap.get(key);
            currentValue = currentValue + numNodes;
            coloredMovesMap.put(key, currentValue);
        } else {
            coloredMovesMap.put(key, numNodes);
        }
        movesMap.put(superKey, coloredMovesMap);
    } */

  //  private HashMap<String, Long> getMovesMap() {
  //      return movesMap;
  //  }

    public void addMoveNodes(@NonNull String keyMove, @NonNull Long numNodes){
        if (movesMap.containsKey(keyMove)){
            long currentValue = movesMap.get(keyMove);
            currentValue = currentValue + numNodes;
            movesMap.put(keyMove, currentValue);
        } else {
            movesMap.put(keyMove, numNodes);
        }
    }
        /*
        public void addMoveNodes(@NonNull PlayerColor mapColor,
                             @NonNull String keyMove, @NonNull Long numNodes){
           if (mapColor.equals(PlayerColor.BLACK)) {
            if (blackMovesMap.containsKey(keyMove)) {
            long currentValue = blackMovesMap.get(keyMove);
            currentValue = currentValue + numNodes;
            blackMovesMap.put(keyMove, currentValue);
        } else {
                blackMovesMap.put(keyMove, numNodes);
            }
        }  else {
            if (whiteMovesMap.containsKey(keyMove)) {
                long currentValue = whiteMovesMap.get(keyMove);
                currentValue = currentValue + numNodes;
                whiteMovesMap.put(keyMove, currentValue);
            }  else {
                whiteMovesMap.put(keyMove, numNodes);
            }
        }
    }
      */
/*
    public String getMovesMapAsString(PlayerColor mapColor){
        if (PlayerColor.BLACK.equals(mapColor)) {
            return blackMovesMap.toString();
        } else{
            return whiteMovesMap.toString();
        }
    }
*/
    public String getMovesMapAsString(){
        return movesMap.toString();
    }

    public void incrementNumberOfEnPassantCaptures(){
        numberOfEnPassantCaptures++;
    }

    public void incrementNumberOfChecks() {
        numberOfChecks++;
    }

    public void incrementNumberOfStalemates() {
        numberOfStalemates++;
    }

    public void incrementNumberOfDoubleChecks() {
        numberOfDoubleChecks++;
    }

    public void incrementNumberOfDiscoveryChecks() {
        numberOfDiscoveryChecks++;
    }

    public Collection<Long> getMapValues(PlayerColor color) {
        return movesMap.values();
    }

    @Override
    public String toString() {
        return "Move Generator Statistics: " +
                "\nnumberOfLeafNodes="  + numberOfLeaves +
            //    "\nBlack moves map: " + getMapValues(PlayerColor.BLACK).toString() +
            //    "\nWhite moves map: " + getMapValues(PlayerColor.WHITE).toString() +
                "\nmovesMap=" + movesMap +
                "\nnumberOfCaptures=" + numberOfCaptures +
                ", numberOfEnPassantCaptures=" + numberOfEnPassantCaptures +
                ",\nnumberOfChecks=" + numberOfChecks +
                ", numberOfDiscoveryChecks=" + numberOfDiscoveryChecks +
                ", numberOfDoubleChecks=" + numberOfDoubleChecks +
                ", numberOfCheckmates=" + numberOfCheckmates +
                ", numberOfStalemates=" + numberOfStalemates +
                ",\nnumberOfCastles=" + numberOfCastles +
                ", numberOfPromotions=" + numberOfPromotions +
                '}';
    }
    public void addNumberOfCapturesPerDepth(Integer depth, Long numberOfCaptures) {
        numberOfCapturesPerDepth.put(depth, numberOfCaptures);
    }

 /*   public long getNumberOfDepthRelatedLeaves(int currentDepth) {
        if (whiteMovesMap.get(currentDepth) == null) {
            return 0;
        }
        return whiteMovesMap.get((long)currentDepth);
    }

  */
    public void incrementNumberOfCheckmates() {
        numberOfCheckmates++;
    }

    public void incrementNumberOfCaptures() {
        numberOfCaptures++;
    }

    public void resetNumberOfCaptures() {
        numberOfCaptures = 0;
    }

    public void resetNumberOfCapturesAtDepth(int currentDepth) {
        numberOfCapturesPerDepth.put(currentDepth, 0L);
    }

    public void resetNumberOfLeavesAtDepth(int currentDepth) {
        movesMap.clear();
    }


    public void decrementNumberOfChecks() {
        numberOfChecks--;
    }
}