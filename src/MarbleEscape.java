import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class MarbleEscape extends JPanel implements ActionListener, KeyListener {
    private final Timer timer = new Timer(16, this);

    private double x, y, vx, vy;
    private final int size = 24;

    private boolean up, down, left, right;
    private int score = 0;
    private int lives = 3;
    private int level = 1;
    private boolean won = false;
    private boolean gameOver = false;

    private final ArrayList<Rectangle> walls = new ArrayList<>();
    private final ArrayList<Rectangle> coins = new ArrayList<>();
    private final ArrayList<Rectangle> traps = new ArrayList<>();
    private Rectangle goal;

    public MarbleEscape() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(new Color(30, 35, 45));
        setFocusable(true);
        addKeyListener(this);
        loadLevel(1);
        timer.start();
    }

    private void loadLevel(int levelNumber) {
        level = levelNumber;
        walls.clear();
        coins.clear();
        traps.clear();
//h
        x = 60;
        y = 60;
        vx = 0;
        vy = 0;
        score = 0;
        won = false;
        gameOver = false;

        walls.add(new Rectangle(0, 0, 800, 20));
        walls.add(new Rectangle(0, 0, 20, 600));
        walls.add(new Rectangle(0, 580, 800, 20));
        walls.add(new Rectangle(780, 0, 20, 600));

        if (level == 1) {
            goal = new Rectangle(700, 500, 60, 60);

            walls.add(new Rectangle(120, 80, 30, 400));
            walls.add(new Rectangle(250, 0, 30, 350));
            walls.add(new Rectangle(380, 200, 30, 380));
            walls.add(new Rectangle(520, 60, 30, 380));
            walls.add(new Rectangle(640, 220, 30, 360));

            coins.add(new Rectangle(180, 40, 20, 20));
            coins.add(new Rectangle(310, 500, 20, 20));
            coins.add(new Rectangle(450, 120, 20, 20));
            coins.add(new Rectangle(590, 500, 20, 20));

            traps.add(new Rectangle(300, 380, 60, 60));
            traps.add(new Rectangle(560, 450, 50, 80));
        } else {
            goal = new Rectangle(700, 40, 60, 60);

            walls.add(new Rectangle(100, 100, 550, 25));
            walls.add(new Rectangle(100, 100, 25, 380));
            walls.add(new Rectangle(100, 455, 550, 25));
            walls.add(new Rectangle(250, 200, 25, 280));
            walls.add(new Rectangle(400, 100, 25, 280));
            walls.add(new Rectangle(550, 200, 25, 280));

            coins.add(new Rectangle(160, 520, 20, 20));
            coins.add(new Rectangle(180, 150, 20, 20));
            coins.add(new Rectangle(320, 400, 20, 20));
            coins.add(new Rectangle(470, 150, 20, 20));
            coins.add(new Rectangle(650, 500, 20, 20));

            traps.add(new Rectangle(300, 260, 50, 50));
            traps.add(new Rectangle(470, 380, 50, 50));
            traps.add(new Rectangle(650, 250, 50, 50));
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(70, 80, 100));
        for (Rectangle wall : walls) {
            g2.fill(wall);
        }

        g2.setColor(new Color(220, 55, 55));
        for (Rectangle trap : traps) {
            g2.fill(trap);
            g2.setColor(Color.WHITE);
            g2.drawString("X", trap.x + trap.width / 2 - 4, trap.y + trap.height / 2 + 5);
            g2.setColor(new Color(220, 55, 55));
        }

        g2.setColor(new Color(255, 215, 70));
        for (Rectangle coin : coins) {
            g2.fillOval(coin.x, coin.y, coin.width, coin.height);
        }

        g2.setColor(new Color(80, 220, 120));
        g2.fill(goal);
        g2.setColor(Color.WHITE);
        g2.drawString("GOAL", goal.x + 12, goal.y + 35);

        g2.setColor(new Color(120, 190, 255));
        g2.fillOval((int) x, (int) y, size, size);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.drawString("Level: " + level, 25, 35);
        g2.drawString("Coins: " + score + "/" + totalCoinsNeeded(), 130, 35);
        g2.drawString("Lives: " + lives, 260, 35);
        g2.drawString("Use WASD or arrow keys", 25, 560);

        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString("Collect all coins before entering the goal.", 450, 560);

        if (won) {
            g2.setFont(new Font("Arial", Font.BOLD, 42));
            g2.setColor(Color.WHITE);
            g2.drawString("YOU ESCAPED!", 245, 280);
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            g2.drawString("Press SPACE to restart", 295, 325);
        }

        if (gameOver) {
            g2.setFont(new Font("Arial", Font.BOLD, 48));
            g2.setColor(Color.WHITE);
            g2.drawString("GAME OVER", 260, 280);
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            g2.drawString("Press SPACE to try again", 290, 325);
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (!won && !gameOver) {
            double accel = 0.45;

            if (up) vy -= accel;
            if (down) vy += accel;
            if (left) vx -= accel;
            if (right) vx += accel;

            vx *= 0.92;
            vy *= 0.92;

            move(vx, 0);
            move(0, vy);

            Rectangle player = new Rectangle((int) x, (int) y, size, size);

            coins.removeIf(coin -> {
                if (player.intersects(coin)) {
                    score++;
                    return true;
                }
                return false;
            });

            for (Rectangle trap : traps) {
                if (player.intersects(trap)) {
                    loseLife();
                    break;
                }
            }

            if (player.intersects(goal) && score == totalCoinsNeeded()) {
                if (level == 1) {
                    loadLevel(2);
                } else {
                    won = true;
                }
            }
        }

        repaint();
    }

    private int totalCoinsNeeded() {
        return level == 1 ? 4 : 5;
    }

    private void loseLife() {
        lives--;

        if (lives <= 0) {
            gameOver = true;
        } else {
            x = 60;
            y = 60;
            vx = 0;
            vy = 0;
        }
    }

    private void move(double dx, double dy) {
        x += dx;
        y += dy;

        Rectangle player = new Rectangle((int) x, (int) y, size, size);

        for (Rectangle wall : walls) {
            if (player.intersects(wall)) {
                x -= dx;
                y -= dy;
                vx = 0;
                vy = 0;
                break;
            }
        }
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();

        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) up = true;
        if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) down = true;
        if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) left = true;
        if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) right = true;

        if ((won || gameOver) && k == KeyEvent.VK_SPACE) {
            lives = 3;
            loadLevel(1);
        }
    }

    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();

        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) up = false;
        if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) down = false;
        if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) left = false;
        if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) right = false;
    }

    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Marble Escape");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new MarbleEscape());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
