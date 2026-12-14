import java.awt.Point;
public class GuessResult {
        public Point coord;
        public double mProb;

        public GuessResult(Point coord, double mProb) {
            this.coord = coord;
            this.mProb = mProb;
        }

        public String toString() {
            return "GuessResult:" +
                    "coord = " + coord +
                    ", mProb = " + mProb * 100 + "%";
        }


    }