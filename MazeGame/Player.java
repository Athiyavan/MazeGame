import java.awt.Rectangle;

public class Player {
    int x, y;
    final int size = 30;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
}
