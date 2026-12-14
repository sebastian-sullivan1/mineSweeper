import java.util.ArrayList;
public class Run {
    private static boolean[][] knownMineMap;
    public static ArrayList<MinePoint> findCoords(int[][]input, boolean[][] mapInput, int numMines){
        if(knownMineMap==null){
            knownMineMap=new boolean[input.length][input[0].length];
        }
        boolean[][] mineList=mapInput;//map of the mines
        ArrayList<MinePoint> storage=new ArrayList<MinePoint>();
        boolean[][]checkMap=findLocs(input,mineList);
        //System.out.println(toString(checkMap));
        ArrayList<boolean[]> uncrossedMaps=getMaps(input,mineList);
        boolean[] guesses = crossMaps(uncrossedMaps);
        //System.out.println(guesses.length+" guess length, guesses are: "+toString(guesses));
        Tile[][] finalBoard= converter(input,checkMap,guesses);
        for(int i=0;i<input.length;i++){
            for(int j=0;j<input[i].length;j++){
                if(finalBoard[i][j] instanceof UnkSpace){
                    if(!finalBoard[i][j].isMine()){
                        storage.add(new MinePoint(i,j,false,false));
                    }
                }
            }
        }
        Tile[][] mineChecker=converter(input, checkMap, mineCrossMaps(uncrossedMaps));
        for(int i=0;i<input.length;i++){
            for(int j=0;j<input[i].length;j++){
                if(mineChecker[i][j] instanceof UnkSpace){
                    if(mineChecker[i][j].isMine()){
                        storage.add(new MinePoint(i,j,true,false));
                    }
                }
            }
        }
        System.out.println(toString(mineCrossMaps(uncrossedMaps)));
        knownMineMap=updateMines(knownMineMap,checkMap,mineCrossMaps(uncrossedMaps));
        if(storage.size()==0){
            GuessResult temp=ProbabilitySolver.findSafestGuess(input,numMines,knownMineMap);
            storage.add(new MinePoint(temp.coord.x,temp.coord.y,false,true));
        }
        return storage;      
    }

    private static boolean[][] updateMines(boolean[][] prevMineList, boolean[][] checkMap,boolean[] map){
        int count=0;
        for(int i=0;i<prevMineList.length;i++){
            for(int j=0;j<prevMineList.length;j++){
                if(checkMap[i][j]){//if it's an edge
                    if(prevMineList[i][j]||map[count]){//if allready marked as a mine or is newily marked as a mine
                        prevMineList[i][j]=true;
                        count++;
                    }

                }
            }
        }
        return prevMineList;
    }

    private static boolean[] mineCrossMaps(ArrayList<boolean[]> input){
        //System.out.println("in cross maps"+input);
        if(input.size()==0 || input.get(0)==null){
            return null; 
        }
        boolean[] constructor= input.get(0);
        for(int i=0;i<input.size();i++){
            if(constructor==null){
                return null;
            }
            constructor=mineCross(constructor,input.get(i));
        }
        return constructor;
    }
    /*
    Merges two equal-length mine arrays via element-wise logical OR (true if either has a mine), returning null on length mismatch.
    */
    private static boolean[] mineCross(boolean[] rhs, boolean[] lhs){
        if(lhs.length!=rhs.length){
            return null;
        }
        boolean[] constructor = new boolean[rhs.length]; /* all falses */
        for(int i=0;i<constructor.length;i++){
            constructor[i]=rhs[i]||lhs[i];// true unless both are false
        }
        return constructor;
    }

    private static boolean[] crossMaps(ArrayList<boolean[]> input){
        //System.out.println("in cross maps"+input);
        if(input.size()==0 || input.get(0)==null){
            return null; 
        }
        boolean[] constructor= input.get(0);
        for(int i=0;i<input.size();i++){
            if(constructor==null){
                return null;
            }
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
            constructor[i]=rhs[i]||lhs[i];// true unless both are false
        }
        return constructor;
    }

    private static String toString(boolean[] input){
        String constructor="[";
        for(int i=0;i<input.length;i++){
            constructor+= input[i] +" , ";
        }
        return constructor.substring(0,constructor.length()-1)+"]";
    }
    @SuppressWarnings("unused")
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
    public static ArrayList<boolean[]> getMaps(int [][] board, boolean[][] mines){
        boolean[][] locs = findLocs(board,mines);
        //System.out.println(toString(locs));
        int countSpaces=0;
        for(int i=0;i<board.length;i++){
            for(int j=0;j<board[i].length;j++){
                if (locs[i][j])
                    countSpaces++;
            }
        }
        //System.out.println("countSpaces = "+countSpaces);
        ArrayList<boolean[]> maps = generateMaps(countSpaces);
        //System.out.println("in get maps "+maps);
        for(int i=maps.size()-1;i>=0;i--){
            if(!mapCheck(converter(board,locs,maps.get(i))))
                maps.remove(i);
        }
        //System.out.println(maps);
        return maps;
    }
/*
generates maps
*/
    private static Tile[][] converter(int[][] board, boolean[][] mapCheck, boolean[] map){//the problem
        //System.out.println(toString(mapCheck));
        int count =0;
        Tile[][] constructor = new Tile[board.length][board[0].length];
        for(int i=0;i<board.length;i++){
            for(int j=0;j<board[i].length;j++){
                if(mapCheck[i][j]){//if undiscoverd
                    constructor[i][j]=new UnkSpace(i,j,map[count]);
                    count++;
                }else if(board[i][j]!=9&&board[i][j]!=10){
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
                if(inbounds(board,x+i,y+j)&&!(i==0&&j==0)){
                    temp.add(board[x+i][y+j]);
                }
            }
        }
        return temp.toArray(new Tile[temp.size()]);
    }

    public static ArrayList<boolean[]> generateMaps(int count) {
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
        if(known.getValue()==0){
            return true;
        }
        int count = 0;
        for(Tile tile : known.getConnecting()){
            if(tile instanceof Mine){//if a mine
                count++;
            }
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
    public static boolean[][] findLocs(int [][] board, boolean[][] mines){
        boolean[][] finish = new boolean[board.length][board[0].length];
        for(int i=0;i<board.length;i++){
            for(int j=0;j<board[i].length;j++){
                if(board[i][j]==10)
                    finish[i][j]=helperForAssign(board,i,j);
            }
        }
        //System.out.println(toString(finish));
        return finish;
    }
    /*
    not sure what this does tbh
    */
    private static boolean helperForAssign(int[][] board, int x, int y){
        for(int i=-1;i<2;i++){
            for(int j=-1;j<2;j++){
                if(inbounds(board, x+i, y+j)){
                    if(board[x+i][y+j]>0&&board[x+i][y+j]<9){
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
    public static String toString(Tile[][] input){
        String constructor="";
        for(int i=0;i<input.length;i++){
            for(int j=0;j<input[i].length;j++){
                constructor+=input[i][j];
            }
            constructor+="\n";
        }
        return constructor;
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
    }
}