public abstract class Tile {
    private int x;
    private int y;
    
    public Tile(int x, int y){
        this.x=x;
        this.y=y;
    }
    public int getX(){return x;}
    public int getY(){return y;}
    /*
     im like 50% sure this checks is next to another tile??
    */
    public boolean nextTo(Tile check){
        return check.getX()-x>=-1&&check.getX()-x<=1&&check.getY()-y>=-1&&check.getY()-y<=1;
    }
    public abstract void setConnecting(Tile[] input);
    public abstract boolean isMine();
    
}