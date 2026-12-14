import java.awt.Point;
import java.util.ArrayList;

public class ProbabilitySolver {
    private int[][] grid;
    private int n;

    /*  
     * The current Minesweeper board (10 = covered, 9 = flag, 0-8 = clues)
     * remainingMines Total unflagged mines left on the entire board (pass -1 if unknown)
     * returns the safest Point and its mine probability, or null if no covered tiles exist
    */

    public static GuessResult findSafestGuess(int[][] board, int remainingMines, boolean[][] mineMap) {
        // 1. Identify which covered tiles are on the active board
        boolean[][] fMask = findF(board);
        ArrayList<Point> frontierCoords = new ArrayList<>();
        ArrayList<Point> interiorCoords = new ArrayList<>();

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] == 10) {
                    if (fMask[i][j]) {
                        frontierCoords.add(new Point(i, j));
                    } else {
                        interiorCoords.add(new Point(i, j));
                    }
                }
            }
        }

        // 2. Get all valid mine configurations along the frontier
        ArrayList<boolean[]> validMaps = Run.getMaps(board, mineMap);
        if (validMaps == null || validMaps.isEmpty()) {
            throw new IllegalStateException("No valid board configurations found.");
        }

        // 3. Count how often each frontier tile is a mine across all valid maps
        int numFrontier = frontierCoords.size();
        int[] mineCounts = new int[numFrontier];
        double totalMinesInMaps = 0;

        for (boolean[] map : validMaps) {
            for (int i = 0; i < numFrontier; i++) {
                if (map[i]) {
                    mineCounts[i]++;
                    totalMinesInMaps++;
                }
            }
        }

        // 4. Find the safest tile on the frontier
        Point bestFrontierPoint = null;
        double lowestFrontierProb = 1.0;

        for (int i = 0; i < numFrontier; i++) {
            double prob = (double) mineCounts[i] / validMaps.size();
            if (prob < lowestFrontierProb) {
                lowestFrontierProb = prob;
                bestFrontierPoint = frontierCoords.get(i);
            }
        }

        // 5. Compare against non-frontier (interior) tiles if total remaining mines is known
        if (remainingMines >= 0 && !interiorCoords.isEmpty()) {
            double avgFrontierMines = totalMinesInMaps / validMaps.size();
            double expectedInteriorMines = Math.max(0, remainingMines - avgFrontierMines);
            double interiorProb = expectedInteriorMines / interiorCoords.size();

            if (interiorProb < lowestFrontierProb) {
                return new GuessResult(PickCornerOrEdge(interiorCoords, board), interiorProb);
            }
        }
        return new GuessResult(bestFrontierPoint, lowestFrontierProb);
    }

    public static boolean[][] findF(int[][] board) {
        boolean[][] frontier = new boolean[board.length][board[0].length];
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                if (board[i][j] == 10) {
                    frontier[i][j] = hasNumberedNeighbor(board, i, j);
                }
            }
        }
        return frontier;
    }

    public static boolean hasNumberedNeighbor(int[][] board, int x, int y) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int nx = x + i, ny = y + j;
                if (nx >= 0 && ny >= 0 && nx < board.length && ny < board[nx].length) {
                    if (board[nx][ny] > 0 && board[nx][ny] < 9) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static Point PickCornerOrEdge(ArrayList<Point> coords, int[][] board) {
        int maxR = board.length - 1;
        int maxC = board[0].length - 1;
        for (Point p : coords) {
            if ((p.x == 0 || p.x == maxR) && (p.y == 0 || p.y == maxC)) {
                return p; // Corner
            }
        }
        for (Point p : coords) {
            if (p.x == 0 || p.x == maxR || p.y == 0 || p.y == maxC) {
                return p; // Edge
            }
        }
        return coords.get(0);
    }

    public static void main(String[] args) {
        // Valid 4x4 board with 2 mines total (at (0, 3) and (3, 1)):
        // Every clue matches the true mine locations, and no 100% safe move exists yet.
        int[][] board = {
            { 10,  10,  10, 10},
            { 10,  10,  10, 10},
            { 10,  10,  10, 10},
            { 10,  10,  10, 1 }
        };

        boolean[][] mineMap = {
    {true, false, false, false},  // Mine at (0, 0)
    {false, false, false, false},
    {false, false, true, false},
    {false, false,  false, false}  // Mine at (2, 2)
};

        // Pass 2 for remainingMines (and remove mineMap from getMaps)
        GuessResult result = findSafestGuess(board, 10, mineMap);
    System.out.println("Safest guess: " + result.coord + " with probability: " + result.mProb * 100 + "%");
    }
}
