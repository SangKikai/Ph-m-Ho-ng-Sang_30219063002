import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PongEX extends JFrame {
    private ControlWindow cw = new ControlWindow();

    public PongEX() {
        this.add(cw);
        this.pack();
        this.setTitle("PONG EX");
        this.setSize(Consts.WIDTH, Consts.HEIGHT);
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setVisible(true);
    }

    public static void main(String[] args) {
        new PongEX();
    }
}

class ControlWindow extends JPanel implements ActionListener, KeyListener {
    private Ball ball = new Ball(Consts.WIDTH / 2, Consts.HEIGHT / 2, 30);
    private Timer timer = new Timer(12, this);
    private Player lp = new Player(30, Consts.HEIGHT / 2, Color.BLUE);
    private Player rp = new Player(Consts.WIDTH - 60, Consts.HEIGHT / 2, Color.RED);
    private Font gameFont = new Font("Consolas", Font.PLAIN, 30);
    private int timeLeft = 45;
    private Timer countdown;

    public ControlWindow() {
        timer.start();
        this.setBackground(Color.BLACK);
        this.addKeyListener(this);
        this.setFocusable(true);
        countdown = new Timer(1000, e -> {
            timeLeft--;
            if (timeLeft <= 0) {
                timer.stop();
                countdown.stop();
            }
            repaint();
        });
        countdown.start();
    }

    @Override 
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, Consts.WIDTH, 10); 
        g.fillRect(0, Consts.HEIGHT - 10, Consts.WIDTH, 10); 
        g.fillRect(0, 0, 10, Consts.HEIGHT); 
        g.fillRect(Consts.WIDTH - 10, 0, 10, Consts.HEIGHT); 

        g.setColor(Color.GREEN);
        g.fillOval(ball.x, ball.y, ball.diameter, ball.diameter);

        g.setColor(lp.color);
        g.fillRect(lp.x, lp.y, lp.width, lp.height);

        g.setColor(rp.color);
        g.fillRect(rp.x, rp.y, rp.width, rp.height);

        g.setColor(Color.GRAY);
        for (int i = 20; i < Consts.HEIGHT - 20; i += 40) {
            g.fillRect(Consts.WIDTH / 2 - 5, i, 10, 20);
        }

        g.setColor(Color.WHITE);
        g.setFont(gameFont);
        g.drawString("LEFT: " + lp.score, 40, 40);
        g.drawString("RIGHT: " + rp.score, Consts.WIDTH - 220, 40);
        g.drawString("TIME: " + timeLeft, Consts.WIDTH / 2 - 60, 40);

        if (timeLeft <= 0) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Consolas", Font.BOLD, 50));
            if (lp.score > rp.score) {
                g.drawString("WINNER LEFT", Consts.WIDTH / 2 - 200, Consts.HEIGHT / 2);
            } else if (rp.score > lp.score) {
                g.drawString("WINNER RIGHT", Consts.WIDTH / 2 - 220, Consts.HEIGHT / 2);
            } else {
                g.drawString("DRAW", Consts.WIDTH / 2 - 100, Consts.HEIGHT / 2);
            }
        }
    }

    @Override 
    public void actionPerformed(ActionEvent e) {
        if (timeLeft <= 0) return;

        ball.x += ball.speedX;
        ball.y += ball.speedY;

        Rectangle rectBall = new Rectangle(ball.x, ball.y, ball.diameter, ball.diameter);
        Rectangle rectLp = new Rectangle(lp.x, lp.y, lp.width, lp.height);
        Rectangle rectRp = new Rectangle(rp.x, rp.y, rp.width, rp.height);

        if (rectBall.intersects(rectRp)) {
            ball.speedX = -Math.abs(ball.speedX);
        }

        if (rectBall.intersects(rectLp)) {
            ball.speedX = Math.abs(ball.speedX);
        }

        if (ball.y <= 10) {
            ball.y = 10;
            ball.speedY *= -1;
        }

        if (ball.y + ball.diameter >= Consts.HEIGHT - 10) {
            ball.y = Consts.HEIGHT - ball.diameter - 10;
            ball.speedY *= -1;
        }

        if (ball.x + ball.diameter >= Consts.WIDTH - 10) {
            lp.score++;
            ball.reset();
        }

        if (ball.x <= 10) {
            rp.score++;
            ball.reset();
        }

        repaint();
    }

    @Override 
    public void keyPressed(KeyEvent e) {
        if (timeLeft <= 0) return;

        if (e.getKeyCode() == KeyEvent.VK_W) {
            lp.y -= lp.speedY;
        }
        if (e.getKeyCode() == KeyEvent.VK_S) {
            lp.y += lp.speedY;
        }
        if (e.getKeyCode() == KeyEvent.VK_UP) {
            rp.y -= rp.speedY;
        }
        if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            rp.y += rp.speedY;
        }

        if (lp.y < 10) lp.y = 10;
        if (lp.y + lp.height > Consts.HEIGHT - 10) lp.y = Consts.HEIGHT - 10 - lp.height;
        if (rp.y < 10) rp.y = 10;
        if (rp.y + rp.height > Consts.HEIGHT - 10) rp.y = Consts.HEIGHT - 10 - rp.height;
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}
}

class Ball {
    public int x, y, diameter;
    public int speedX = 3, speedY = 3;

    public Ball(int x, int y, int diameter) {
        this.x = x;
        this.y = y;
        this.diameter = diameter;
    }

    public void reset() {
        this.x = Consts.WIDTH / 2;
        this.y = Consts.HEIGHT / 2;
    }
}

class Player {
    public int x, y;
    public int width = 30, height = 100;
    public int speedY = 15;
    public int score = 0;
    public Color color;

    public Player(int x, int y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;
    }
}

class Consts {
    public static final int WIDTH = 1000;
    public static final int HEIGHT = 550;
}
    