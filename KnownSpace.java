public class KnownSpace extends Tile{
    private int value;
    private Tile[] unkTiles;
    public KnownSpace(int x,int y,int value){
        super(x,y);
        this.value=value;
    }
    public KnownSpace(int x, int y, int value, Tile[] input){
        super(x,y);
        unkTiles=input;
        this.value=value;
    }
    public Tile[] getConnecting(){return unkTiles;}
    public int getValue(){return value;}
    public void setConnecting(Tile[] input){unkTiles=input;}
    public boolean isMine(){
        throw new IllegalStateException("Method not aplicable to Known Space");
    }
}