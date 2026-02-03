import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

public class GamePanel extends JPanel implements KeyListener, ActionListener {

    int cellSize = 40;
    int cols, rows;

    boolean[][] visited;
    boolean[][] hWall; // horizontal walls
    boolean[][] vWall; // vertical walls

    Image playerImg;
    Image goalImg;

    Player player;
    Rectangle goal;
    ArrayList<Rectangle> walls = new ArrayList<>();
    ArrayList<Rectangle> points = new ArrayList<>();

    int score = 0;
    int timeLeft = 60;

    boolean up, down, left, right;

    Timer gameTimer;
    Timer movementTimer;

    public GamePanel() {
        setPreferredSize(new Dimension(600, 400));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        player = new Player(40, 40);
        goal = new Rectangle(520, 320, 40, 40);
        playerImg = new ImageIcon("images/player.png").getImage();
        goalImg = new ImageIcon("images/goal.png").getImage();


        createMaze();
        createPoints();

        // Load move sound ONCE
        SoundPlayer.initMoveSound("sounds/move.wav");

        // Countdown timer
        gameTimer = new Timer(1000, this);
        gameTimer.start();

        // Game loop for movement
        movementTimer = new Timer(40, e -> {
            int dx = 0, dy = 0;

            if (up) dy -= 5;
            if (down) dy += 5;
            if (left) dx -= 5;
            if (right) dx += 5;

            if (dx != 0 || dy != 0) {
                movePlayer(dx, dy);
                SoundPlayer.startMove();
            } else {
                SoundPlayer.stopMove();
            }

            repaint();
        });
        movementTimer.start();
    }

   void createMaze() {
    walls.clear();

    cols = getPreferredSize().width / cellSize;
    rows = getPreferredSize().height / cellSize;

    visited = new boolean[rows][cols];
    hWall = new boolean[rows + 1][cols];
    vWall = new boolean[rows][cols + 1];

    // Initialize all walls
    for (int r = 0; r <= rows; r++)
        for (int c = 0; c < cols; c++)
            hWall[r][c] = true;

    for (int r = 0; r < rows; r++)
        for (int c = 0; c <= cols; c++)
            vWall[r][c] = true;

    // Generate maze using DFS
    generateMazeDFS(0, 0);

    // Convert maze walls to rectangles
    for (int r = 0; r <= rows; r++) {
        for (int c = 0; c < cols; c++) {
            if (hWall[r][c]) {
                walls.add(new Rectangle(
                        c * cellSize,
                        r * cellSize,
                        cellSize,
                        5
                ));
            }
        }
    }

    for (int r = 0; r < rows; r++) {
        for (int c = 0; c <= cols; c++) {
            if (vWall[r][c]) {
                walls.add(new Rectangle(
                        c * cellSize,
                        r * cellSize,
                        5,
                        cellSize
                ));
            }
        }
    }
}

void generateMazeDFS(int r, int c) {
    visited[r][c] = true;

    int[] dirs = {0, 1, 2, 3}; // U D L R
    shuffle(dirs);

    for (int d : dirs) {
        int nr = r, nc = c;

        switch (d) {
            case 0 -> nr = r - 1; // up
            case 1 -> nr = r + 1; // down
            case 2 -> nc = c - 1; // left
            case 3 -> nc = c + 1; // right
        }

        if (nr < 0 || nc < 0 || nr >= rows || nc >= cols)
            continue;

        if (!visited[nr][nc]) {
            // Remove wall between cells
            if (d == 0) hWall[r][c] = false;
            if (d == 1) hWall[r + 1][c] = false;
            if (d == 2) vWall[r][c] = false;
            if (d == 3) vWall[r][c + 1] = false;

            generateMazeDFS(nr, nc);
        }
    }
}
void shuffle(int[] arr) {
    for (int i = arr.length - 1; i > 0; i--) {
        int j = (int) (Math.random() * (i + 1));
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}


    void createPoints() {
        points.add(new Rectangle(150, 50, 15, 15));
        points.add(new Rectangle(250, 200, 15, 15));
        points.add(new Rectangle(350, 50, 15, 15));
    }

    void movePlayer(int dx, int dy) {
        Rectangle next = new Rectangle(
                player.x + dx,
                player.y + dy,
                player.size,
                player.size
        );

        for (Rectangle wall : walls) {
            if (wall.intersects(next)) return;
        }

        player.x += dx;
        player.y += dy;

        // Collect points
        points.removeIf(p -> {
            if (p.intersects(player.getBounds())) {
                score += 10;
                SoundPlayer.playOnce("sounds/point.wav");
                return true;
            }
            return false;
        });

        // Win condition
        if (goal.intersects(player.getBounds())) {
            SoundPlayer.stopMove();
            SoundPlayer.playOnce("sounds/win.wav");

            JOptionPane.showMessageDialog(this,
                    "YOU WIN!\nScore: " + score);
            System.exit(0);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(playerImg, player.x, player.y,
        player.size, player.size, null);

        g.drawImage(goalImg, goal.x, goal.y,
        goal.width, goal.height, null);


        g.setColor(Color.RED);
        for (Rectangle w : walls)
            g.fillRect(w.x, w.y, w.width, w.height);

        g.setColor(Color.CYAN);
        for (Rectangle p : points)
            g.fillOval(p.x, p.y, p.width, p.height);

        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, 10, 15);
        g.drawString("Time: " + timeLeft, 520, 15);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> up = true;
            case KeyEvent.VK_DOWN -> down = true;
            case KeyEvent.VK_LEFT -> left = true;
            case KeyEvent.VK_RIGHT -> right = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> up = false;
            case KeyEvent.VK_DOWN -> down = false;
            case KeyEvent.VK_LEFT -> left = false;
            case KeyEvent.VK_RIGHT -> right = false;
        }
    }

    @Override public void keyTyped(KeyEvent e) {}

    @Override
    public void actionPerformed(ActionEvent e) {
        timeLeft--;
        if (timeLeft <= 0) {
            SoundPlayer.stopMove();
            JOptionPane.showMessageDialog(this,
                    "TIME UP!\nScore: " + score);
            System.exit(0);
        }
    }
}
