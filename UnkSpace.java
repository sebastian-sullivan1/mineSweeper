public class UnkSpace extends Tile{
    private boolean isMine;
    public UnkSpace(int x, int y, boolean mine){
        super(x,y);
        isMine=mine;
    }
    /*
    is it mine?????
    */
    public boolean isMine(){
        return isMine;
    }
    /*
        checks if it is not a callable function on an unkspace(shoutout chris paul and james harden, W uncs) foreelzees
    */
    public void setConnecting(Tile[] input){
        throw new IllegalStateException("not a callable function on an unkSpace");
    }


    

    
    
}