public class MinePoint {
    public int x;
    public int y;
    public boolean isMine;
    public boolean isGuess;
    public MinePoint(int x, int y, boolean isMine, boolean isGuess){
        this.x=x;
        this.y=y;
        this.isMine=isMine;
        this.isGuess=isGuess;
    }
}
