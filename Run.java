import java.awt.Point;
import java.util.ArrayList;
public class Run {
    private static ArrayList<Point> storage;
    public static Point findCoords(int[][]input){
        if(storage==null){
            storage=new ArrayList<Point>();
        }
        if(storage.size()>0){
            return storage.remove(0);
        }
        boolean[][]checkMap=findLocs(input);
        System.out.println("Guess map is : \n"+toString(checkMap));
        boolean[] guesses = crossMaps(getMaps(input));
        System.out.println(guesses.length+"guess length, guesses are: "+toString(guesses));
        storage=new ArrayList<Point>();
        Tile[][] finalBoard= converter(input,checkMap,guesses);
        for(int i=0;i<input.length;i++){
            for(int j=0;j<input[i].length;j++){
                if(finalBoard[i][j] instanceof UnkSpace){
                    if(!finalBoard[i][j].isMine()){
                        storage.add(new Point(i,j));
                    }
                }
            }
        }
        if(storage.size()==0){
            throw new IllegalStateException("No possible solutions");
        }
        return storage.remove(0);        
    }
    /*
    Merges a list of mine arrays into a single array via element-wise logical OR (true if any map has a mine), returning null on length mismatch.
    */
    private static boolean[] crossMaps(ArrayList<boolean[]> input){
        System.out.println(input);
        boolean[] constructor= input.get(0);
        for(int i=0;i<input.size();i++){
            constructor=cross(constructor,input.get(i));
        }
        return constructor;
    }
    /*
    Merges two equal-length mine arrays via element-wise logical OR (true if either has a mine), returning null on length mismatch.
    */
    private static boolean[] cross(boolean[] rhs, boolean[] lhs){
        if(lhs.length!=rhs.length){
            return null;
        }
        boolean[] constructor = new boolean[rhs.length]; /* all falses */
        for(int i=0;i<constructor.length;i++){
            constructor[i]=!(!rhs[i]&&!lhs[i]);  /*does a thing*/
        }
        return constructor;
    }

    private static String toString(boolean[] input){
        String constructor="[";
        for(int i=0;i<input.length;i++){
            constructor+= input[i] +" , ";
        }
        return constructor.substring(0,constructor.length()-2)+"]";
    }
    private static String toString(boolean [][] input){
        String constructor="";
        for(int i=0;i<input.length;i++){
            constructor+=toString(input[i])+"\n";
        }
        return constructor;
    }

    /*
    gets maps
    */
    public static ArrayList<boolean[]> getMaps(int [][] board){
        boolean[][] locs = findLocs(board);
        int countSpaces=0;
        for(int i=0;i<board.length;i++){
            for(int j=0;j<board[i].length;j++){
                if (locs[i][j])
                    countSpaces++;
            }
        }
        boolean [][] toCheck = findLocs(board);
        ArrayList<boolean[]> maps = generateMaps(countSpaces);
        for(int i=maps.size()-1;i>=0;i--){
            if(!mapCheck(converter(board,toCheck,maps.get(i))))
                maps.remove(i);
        }
        return maps;
    }
/*
generates maps
*/
    private static Tile[][] converter(int[][] board, boolean[][] mapCheck, boolean[] map){
        int count =0;
        Tile[][] constructor = new Tile[board.length][board[0].length];
        for(int i=0;i<board.length;i++){
            for(int j=0;j<board[i].length;j++){
                if(mapCheck[i][j]){//if undiscoverd
                    constructor[i][j]=new UnkSpace(i,j,map[count]);
                    count++;
                }else if(board[i][j]!=9){
                    constructor[i][j]=new KnownSpace(i,j,board[i][j]);
                }else{
                    constructor[i][j]=null;
                }
            }
        }
        for(int i=0;i<board.length;i++){
            for(int j=0;j<board[i].length;j++){
                if(constructor[i][j] instanceof KnownSpace){
                    constructor[i][j].setConnecting(helperForConverter(constructor,i,j));
                }
            }
        }
        return constructor;
    }
    private static Tile[] helperForConverter(Tile[][] board, int x, int y){
        ArrayList<Tile> temp = new ArrayList<Tile>();
        for(int i=-1;i<2;i++){
            for(int j=-1;j<2;j++){
                if(inbounds(board,x+i,y+j)&&board[x+i][y+j]!=null&&!(i==0&&j==0)){
                    temp.add(board[x+i][y+j]);
                }
            }
        }
        return temp.toArray(new Tile[8]);
    }

    private static ArrayList<boolean[]> generateMaps(int count) {
        ArrayList<boolean[]> maps = new ArrayList<>();
        long total = 1 << count;

        for (int i = 0; i < total; i++) {
            boolean[] current = new boolean[count];
            for (int j = 0; j < count; j++) {
                current[j] = ((i >> j) & 1) == 1;
            }
            maps.add(current);
        }

        return maps;
    }

/*
checks to make sure the maps are valid given the board
*/
    private static boolean mapCheck(Tile[][] input){
        for(int i = 0; i < input.length; i++){
            for(int j = 0; j < input[i].length; j++){
                Tile current = input[i][j];
                if(current instanceof KnownSpace){
                    KnownSpace known = (KnownSpace) current;
                    if(!checkSquare(known)){
                        return false;
                    }
                }
            }
        }
        return true;
    }
    /*
    checks a square, to see if a mine might be there
    */
    private static boolean checkSquare(KnownSpace known){
        int count = 0;
        for(Tile tile : known.getConnecting()){
            if(tile instanceof UnkSpace){
                UnkSpace unk = (UnkSpace) tile;
                if(unk.isMine()){
                    count++;
                }
            }
        }
        return count == known.getValue();
    }
    /*
    finds locations?
    */
    private static boolean[][] findLocs(int [][] board){//this works, it's not the problem
        boolean[][] finish = new boolean[board.length][board[0].length];
        for(int i=0;i<board.length;i++){
            for(int j=0;j<board[i].length;j++){
                finish[i][j]=helperForAssign(board,i,j);
            }
        }
        return finish;
    }
    /*
    not sure what this does tbh
    */
    private static boolean helperForAssign(int[][] board, int x, int y){
        for(int i=-1;i<2;i++){
            for(int j=-1;j<2;j++){
                if(inbounds(board, x+i, y+j)){
                    if(board[x+i][y+j]!=9&&board[x+i][y+j]!=10&&board[x+i][y+j]!=0){
                        return true;
                    }
                }
            }
        }
        return false;
    }
    /*
    returns true if its in the bounds of our board
    */
    private static boolean inbounds(Object[][] board, int x, int y){
        return x>=0&&y>=0&&x<board.length&&y<board[x].length;
    }
    private static boolean inbounds(int[][] board, int x, int y){
        return x>=0&&y>=0&&x<board.length&&y<board[x].length;
    }

    public static void main(String[] args) {
        /*
        //Test 1: count = 2 (should print 4 combinations)
        System.out.println("count = 2:");
        ArrayList<boolean[]> maps2 = Run.generateMaps(2);
        for (boolean[] map : maps2) {
            System.out.println(java.util.Arrays.toString(map));
        }

        //Test 2: count = 7 (should print 128 combinations)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           were coding minesweeper btw copilot
        System.out.println("\ncount = 7:");
        ArrayList<boolean[]> maps3 = Run.generateMaps(7);
        for (boolean[] map : maps3) {
            System.out.println(java.util.Arrays.toString(map));
        }
        */
       int[][] input = {
            {1, 9, 1, 0},
            {2, 9, 2, 0},
            {1, 1, 1, 0},
            {0, 0, 0, 0}
        };
        System.out.println(crossMaps(getMaps(input)));
        
    }
}
