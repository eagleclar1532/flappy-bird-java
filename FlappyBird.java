import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {

    int boardWidth = 360;
    int boardHeight = 640;

    // IMAGES
    Image backgroundImg;
    Image birdImg;
    Image topPipeImg;
    Image bottomPipeImg;

    int birdX = boardWidth / 8;
    int birdY = boardHeight / 2;
    int birdWidth = 34;
    int birdHeight = 24;

    class Bird {
        int x = birdX;
        int y = birdY;
        int width = birdWidth;
        int height = birdHeight;
        Image img;

        Bird(Image img) {
            this.img = img;
        }
    }

    int pipeX = boardWidth;
    int pipeY = 0;
    int pipeWidth = 64;
    int pipeHeight = 512;

    class Pipe {
        int x = pipeX;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false;

        Pipe(Image img) {
            this.img = img;
        }
    }

    Bird bird;
    int velocityX = -4;
    int velocityY = 0;
    int gravity = 1;
    boolean spacePressed = false;
    boolean gameStarted = false;

    ArrayList<Pipe> pipes;
    Random random = new Random();

    Timer gameLoop;
    Timer placePipesTimer;
    boolean gameOver = false;
    double score = 0;
    double bestScore = 0;

    // Play again button geometry
    int btnW = 220;
    int btnH = 64;
    int btnX = (boardWidth - btnW) / 2;
    int btnY = (boardHeight - btnH) / 2;

    public FlappyBird() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        addKeyListener(this);

        // Görseller
        backgroundImg = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
        birdImg = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
        topPipeImg = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
        bottomPipeImg = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();

        bird = new Bird(birdImg);
        pipes = new ArrayList<>();

        placePipesTimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(gameStarted) placePipes();
            }
        });
        placePipesTimer.start();

        gameLoop = new Timer(1000 / 60, this);
        gameLoop.start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (gameOver) {
                    int mx = e.getX();
                    int my = e.getY();
                    if (mx >= btnX && mx <= btnX + btnW && my >= btnY && my <= btnY + btnH) {
                        resetGame();
                    }
                }
            }
        });
    }

    public void placePipes() {
        int randomPipeY = (int) (pipeY - pipeHeight / 4 - Math.random() * (pipeHeight / 2));
        int openingSpace = boardHeight / 4;

        Pipe topPipe = new Pipe(topPipeImg);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);

        Pipe bottomPipe = new Pipe(bottomPipeImg);
        bottomPipe.y = topPipe.y + pipeHeight + openingSpace;
        pipes.add(bottomPipe);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.drawImage(backgroundImg, 0, 0, boardWidth, boardHeight, null);
        g2.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);

        for (Pipe pipe : pipes) {
            g2.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        // Skor ve en iyi skor
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.setColor(Color.white);
        g2.drawString("Skor: " + (int) score, 10, 30);
        g2.setColor(Color.red);
        g2.drawString("En İyi: " + (int) bestScore, 10, 55);

        // Başlangıç mesajı
        if(!gameStarted && !gameOver){
            String msg = "Başlamak için SPACE tuşuna bas";
            int msgW = g2.getFontMetrics().stringWidth(msg);
            g2.setColor(Color.white);
            g2.drawString(msg, (boardWidth - msgW)/2, boardHeight/2 - 50);
        }

        if (gameOver) {
            g2.setColor(new Color(0,0,0,140));
            g2.fillRect(0,0,boardWidth,boardHeight);

            RoundRectangle2D.Float shadow = new RoundRectangle2D.Float(btnX+4, btnY+8, btnW, btnH,24,24);
            g2.setColor(new Color(0,0,0,120));
            g2.fill(shadow);

            RoundRectangle2D.Float button = new RoundRectangle2D.Float(btnX, btnY, btnW, btnH,24,24);
            Color topColor = new Color(255,102,102);
            Color bottomColor = new Color(204,0,0);
            g2.setPaint(topColor);
            g2.fill(new RoundRectangle2D.Float(btnX, btnY, btnW, btnH/2,24,24));
            g2.setPaint(bottomColor);
            g2.fill(new RoundRectangle2D.Float(btnX, btnY+btnH/2, btnW, btnH/2,24,24));

            g2.setColor(new Color(255,255,255,90));
            g2.draw(new RoundRectangle2D.Float(btnX, btnY, btnW, btnH,24,24));

            g2.setFont(new Font("Arial", Font.BOLD, 28));
            String goText = "GAME OVER";
            int goW = g2.getFontMetrics().stringWidth(goText);
            g2.drawString(goText,(boardWidth-goW)/2, btnY-30);

            g2.setFont(new Font("Arial", Font.BOLD, 18));
            String scoreText = "Skorun: "+(int)score;
            int scW = g2.getFontMetrics().stringWidth(scoreText);
            g2.drawString(scoreText,(boardWidth-scW)/2, btnY-8);

            g2.setFont(new Font("Arial", Font.BOLD, 18));
            String btnText = "TEKRAR OYNA";
            int tw = g2.getFontMetrics().stringWidth(btnText);
            int th = g2.getFontMetrics().getAscent();
            g2.setColor(Color.white);
            g2.drawString(btnText, btnX+(btnW-tw)/2, btnY+(btnH+th)/2-6);
        }
    }

    public void move() {
        if(!gameStarted || gameOver) return;

        velocityY += gravity;
        bird.y += velocityY;
        bird.y = Math.max(bird.y, 0);

        for (Pipe pipe : pipes) {
            pipe.x += velocityX;

            if (!pipe.passed && bird.x > pipe.x + pipe.width) {
                pipe.passed = true;
                score += 0.5;

                // Hızlanma her 10 skor %10
                if((int)score % 10 == 0 && score>0){
                    velocityX = (int)(velocityX*1.1);
                }
            }

            if (collision(bird, pipe)) gameOver=true;
        }

        if(bird.y + bird.height > boardHeight) gameOver=true;
    }

    public boolean collision(Bird a, Pipe b){
        return a.x < b.x+b.width &&
               a.x+a.width > b.x &&
               a.y < b.y+b.height &&
               a.y+a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e){
        move();
        repaint();
        if(gameOver){
            placePipesTimer.stop();
            gameLoop.stop();
            if(score > bestScore) bestScore = score; // En iyi skor sadece oyun bittikten sonra
        }
    }

    @Override
    public void keyPressed(KeyEvent e){
        if(e.getKeyCode() == KeyEvent.VK_SPACE && !spacePressed){
            if(!gameStarted) gameStarted=true;
            velocityY=-9;
            spacePressed=true;
        }
    }

    @Override
    public void keyTyped(KeyEvent e){}

    @Override
    public void keyReleased(KeyEvent e){
        if(e.getKeyCode() == KeyEvent.VK_SPACE) spacePressed=false;
    }

    private void resetGame(){
        pipes.clear();
        bird.x=birdX;
        bird.y=birdY;
        velocityY=0;
        score=0;
        gameOver=false;
        gameStarted=false;
        velocityX=-4;
        placePipesTimer.start();
        gameLoop.start();
    }
}
