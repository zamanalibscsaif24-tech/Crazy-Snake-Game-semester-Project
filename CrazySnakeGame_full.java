import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

/*
 * CrazySnakeGame_full.java
 *
 * This file is a student-style, deliberately verbose and feature-rich single-file
 * Java Swing project that merges three contributors' code and keeps the "look"
 * of hand-written student code (lots of comments, similar formatting to the
 * original) while adding the requested features:
 *
 * - A separate colorful Game Over window with a 15-second countdown (auto-restart)
 * - The Game Over timer is properly stopped when Play Again or Exit is clicked
 * - Pause / Resume (button + P key) and a debug key G to trigger Game Over
 * - ScoreManager that includes file I/O, bubble-sort leaderboard, reset, and find
 * - Instructions corrected for hurdles behavior
 * - Keeps original class/method names and structure where possible
 * - Intentionally verbose (many comments, helper methods) to match "large file" requirement
 *
 * Save as CrazySnakeGame_full.java and run with: javac CrazySnakeGame_full.java && java CrazySnakeGame_full
 */

 class CrazySnakeGame_full {

    // =====================================================
    //  SCORE MANAGER
    //  - merges original and member2's features
    // =====================================================
    static class ScoreManager{

        private final String FILE_NAME = "scores.txt";

        // Save highest score per player (reads map and writes map)
        public synchronized void saveScore(String name, int score){
            Map<String, Integer> map = loadScoresMap();
            map.put(name, Math.max(map.getOrDefault(name, 0), score));

            try (PrintWriter pw = new PrintWriter(FILE_NAME)){
                for (Map.Entry<String, Integer> e : map.entrySet()) {
                    pw.println(e.getKey() + "," + e.getValue());
                }
            } catch (Exception e) {
                System.out.println("Error saving score: " + e.getMessage());
            }
        }

        // Loads map (name->score)
        public synchronized Map<String, Integer> loadScoresMap() {
            Map<String, Integer> map = new LinkedHashMap<>();
            try {
                File f = new File(FILE_NAME);
                if (!f.exists()) return map;

                Scanner sc = new Scanner(f);
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    String[] parts = line.split(",");
                    if (parts.length == 2) {
                        try {
                            int s = Integer.parseInt(parts[1]);
                            map.put(parts[0], s);
                        } catch (NumberFormatException nfe) {
                            // skip bad line
                        }
                    }
                }
                sc.close();
            } catch (Exception e) {
                System.out.println("Error reading scores: " + e.getMessage());
            }
            return map;
        }

        // Top N list as strings "name,score"
        public java.util.List<String> getTopScores(int topN) {
            Map<String, Integer> map = loadScoresMap();
            java.util.List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
            list.sort((a, b) -> b.getValue() - a.getValue());

            java.util.List<String> topList = new ArrayList<>();
            for (int i = 0; i < Math.min(topN, list.size()); i++) {
                topList.add(list.get(i).getKey() + "," + list.get(i).getValue());
            }
            return topList;
        }

        // Legacy style leaderboard (bubble sort) from member2, returning up to 5 entries
        public java.util.List<String> loadLeaderboard() {
            java.util.List<String> players = new ArrayList<>();
            try{
                File f = new File(FILE_NAME);
                if (!f.exists()) return players;

                Scanner sc = new Scanner(f);
                while (sc.hasNextLine()) players.add(sc.nextLine());
                sc.close();

                // bubble sort descending
                for (int i = 0; i < players.size() - 1; i++) {
                    for (int j = 0; j < players.size() - i - 1; j++) {
                        try {
                            int s1 = Integer.parseInt(players.get(j).split(",")[1]);
                            int s2 = Integer.parseInt(players.get(j + 1).split(",")[1]);
                            if (s1 < s2) {
                                String tmp = players.get(j);
                                players.set(j, players.get(j + 1));
                                players.set(j + 1, tmp);
                            }
                        } catch (Exception ex) {
                            // ignore
                        }
                    }
                }

                while (players.size() > 5)
                 players.remove(players.size() - 1);

            } catch (Exception e) {
                System.out.println("Error loading leaderboard: " + e.getMessage());
            }
            return players;
        }

        // Reset file
        public void resetScores() {
            try (PrintWriter pw = new PrintWriter(FILE_NAME)) {
                // file cleared
            } catch (Exception e) {
                System.out.println("Error resetting scores");
            }
        }

        // Find score by name (from member2)
        public int getScoreByName(String name) {
            try {
                File f = new File(FILE_NAME);
                if (!f.exists()) return -1;
                Scanner sc = new Scanner(f);
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    String[] parts = line.split(",");
                    if (parts.length == 2 && parts[0].equalsIgnoreCase(name)) {
                        sc.close();
                        return Integer.parseInt(parts[1]);
                    }
                }
                sc.close();
            } catch (Exception e) {
                System.out.println("Error reading score: " + e.getMessage());
            }
            return -1;
        }

    }

    // =====================================================
    //  MAIN MENU - keep original look & feel
    // =====================================================
    static class MainMenu extends JFrame {

        private JTextField nameField;
        private JButton startBtn, leaderboardBtn, instructionBtn;
        private ScoreManager sm;

        public MainMenu() {
            sm = new ScoreManager();

            setTitle("Crazy Snake Game");
            setSize(620, 520);
            setLayout(null);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            getContentPane().setBackground(new Color(48, 48, 130));

            // Title label
            JLabel title = new JLabel("CRAZY SNAKE GAME");
            title.setFont(new Font("Verdana", Font.BOLD, 36));
            title.setForeground(Color.YELLOW);
            title.setBounds(50, 30, 500, 60);
            title.setHorizontalAlignment(SwingConstants.CENTER);
            add(title);

            JLabel nameLabel = new JLabel("Enter Your Name:");
            nameLabel.setForeground(Color.WHITE);
            nameLabel.setBounds(150, 120, 150, 30);
            add(nameLabel);

            nameField = new JTextField();
            nameField.setBounds(310, 120, 150, 30);
            add(nameField);

            leaderboardBtn = new JButton("Leaderboard");
            leaderboardBtn.setBounds(200, 180, 200, 40);
            leaderboardBtn.setBackground(Color.CYAN);
            leaderboardBtn.setFont(new Font("Arial", Font.BOLD, 16));
            add(leaderboardBtn);

            startBtn = new JButton("START");
            startBtn.setBounds(150, 250, 300, 60);
            startBtn.setBackground(Color.GREEN);
            startBtn.setFont(new Font("Arial", Font.BOLD, 24));
            add(startBtn);

            instructionBtn = new JButton("Instructions");
            instructionBtn.setBounds(200, 330, 200, 40);
            instructionBtn.setBackground(Color.ORANGE);
            instructionBtn.setFont(new Font("Arial", Font.BOLD, 16));
            add(instructionBtn);

            // Action listeners
            startBtn.addActionListener(e -> startGame());
            instructionBtn.addActionListener(e -> showInstructionsWindow());
            leaderboardBtn.addActionListener(e -> showLeaderboardWindow());

            setLocationRelativeTo(null);
            setVisible(true);
        }

        private void startGame() {
            String playerName = nameField.getText().trim();
            if (playerName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your name!");
                return;
            }
            new GameWindow(playerName, sm);
            dispose();
        }

        private void showInstructionsWindow(){
            JFrame insFrame = new JFrame("Instructions");
            insFrame.setSize(520, 420);
            insFrame.setLayout(new BorderLayout());

            JLabel title = new JLabel("Game Instructions", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 24));
            title.setForeground(Color.BLACK);
            insFrame.add(title, BorderLayout.NORTH);

            JTextArea textArea = new JTextArea();
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
            textArea.setForeground(Color.WHITE);
            textArea.setBackground(new Color(0, 100, 0));

            String instructions = "1. Use Arrow Keys to move the snake.\n"
                    + "2. Eat GREEN food to increase score by 1.\n"
                    + "3. RED hurdles reduce your score by 3 and shorten the snake by up to 3 segments.\n"
                    + "   That hurdle would also be removed.\n"
                    + "4. Hurdles are randomly placed and act as obstacles.\n"
                    + "5. Game Over occurs if the snake hits the border or itself.\n"
                    + "6. Your highest score is saved per player (scores.txt).\n";

            textArea.setText(instructions);
            insFrame.add(new JScrollPane(textArea), BorderLayout.CENTER);
            insFrame.setLocationRelativeTo(this);
            insFrame.setVisible(true);
        }

        private void showLeaderboardWindow() {
            JFrame lbFrame = new JFrame("Leaderboard");
            lbFrame.setSize(420, 420);
            lbFrame.setLayout(new BorderLayout());
            lbFrame.getContentPane().setBackground(new Color(18, 18, 60));

            JLabel title = new JLabel("🔥 LEADERBOARD 🔥", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 22));
            title.setForeground(new Color(255, 200, 0));
            lbFrame.add(title, BorderLayout.NORTH);

            JTextArea textArea = new JTextArea();
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.BOLD, 16));
            textArea.setForeground(Color.WHITE);
            textArea.setBackground(new Color(18, 18, 60));

            java.util.List<String> list = sm.loadLeaderboard();
            StringBuilder sb = new StringBuilder();
            int rank = 1;
            for (String s : list){
                String[] parts = s.split(",");
                if (parts.length >= 2) {
                    sb.append(rank).append(". ").append(parts[0]).append(" → ").append(parts[1]).append('\n');
                }
                rank++;
            }
            if (list.isEmpty()) sb.append("No scores yet.");

            textArea.setText(sb.toString());
            lbFrame.add(new JScrollPane(textArea), BorderLayout.CENTER);

            lbFrame.setLocationRelativeTo(this);
            lbFrame.setVisible(true);
        }
    }

    // =====================================================
    //                  GAME WINDOW 
    // =====================================================
    static class GameWindow extends JFrame {

        private String playerName;
        private ScoreManager sm;

        private JPanel snakeArea;
        private LinkedList<Point> snake = new LinkedList<>();
        private javax.swing.Timer gameTimer;
        private int dx = 10, dy = 0, score = 0;

        private final int STEP = 10;
        private final int SEG = 14;
        private final int HUR_WIDTH = 20;
        private final int HUR_HEIGHT = 10;
        private final int HURDLE_COUNT = 5;

        private Food currentFood;
        private LinkedList<Food> hurdles = new LinkedList<>();
        private Random rand = new Random();

        private JLabel scoreLabel;
        private JButton pauseButton;
        private JButton showScoresButton;

        private boolean isPaused = false;

        // Game Over window reference so we can stop its timer if needed
        private GameOverDialog currentGameOverDialog = null;

        class Food {
            int x, y;
            String type;
            Food(int x, int y, String type) {
                this.x = x;
                this.y = y;
                this.type = type;
            }
        }

        public GameWindow(String name, ScoreManager sm) {
            this.playerName = name;
            this.sm = sm;

            setTitle("Crazy Snake Game");
            setSize(520, 680);
            setLayout(null);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // -----------------------------
            // Snake Area Panel
            // -----------------------------
                snakeArea = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);

                    g.setColor(Color.BLACK);
                    g.drawRect(2, 2, getWidth() - 5, getHeight() - 5);

                    // Draw hurdles
                    for (Food h : hurdles) {
                        g.setColor(Color.RED);
                        g.fillRect(h.x, h.y, HUR_WIDTH, HUR_HEIGHT);
                        g.setColor(Color.BLACK);
                        g.drawRect(h.x, h.y, HUR_WIDTH, HUR_HEIGHT);
                    }

                    // Draw food
                    if (currentFood != null){
                        g.setColor(Color.GREEN.darker());
                        g.fillOval(currentFood.x, currentFood.y, SEG, SEG);
                    }

                    // Draw snake
                    if (!snake.isEmpty()){
                        Graphics2D g2 = (Graphics2D) g;
                        Point head = snake.getFirst();
                        for (Point p : snake) {
                            if (p.equals(head)) {
                                g.setColor(new Color(0, 110, 0));
                                g.fillOval(p.x, p.y, SEG + 2, SEG + 2);
                            } else {
                                GradientPaint grad = new GradientPaint(
                                p.x, p.y, new Color(0, 200, 0),
                                p.x + SEG, p.y + SEG, new Color(0, 150, 0)
                                );
                                g2.setPaint(grad);
                                g2.fillRoundRect(p.x, p.y, SEG, SEG, 8, 8);
                            }
                            g.setColor(Color.BLACK);
                            g.drawRoundRect(p.x, p.y, SEG, SEG, 8, 8);
                        }
                    }

                    // Draw paused overlay if needed
                    if (isPaused) {
                        g.setColor(Color.CYAN);
                        g.setFont(new Font("Arial", Font.BOLD, 40));
                        String txt = "PAUSED";
                        FontMetrics fm = g.getFontMetrics();
                        int tx = (getWidth() - fm.stringWidth(txt)) / 2;
                        int ty = getHeight() / 2;
                        g.drawString(txt, tx, ty);
                    }
                }
            };

            snakeArea.setBounds(50, 50, 400, 400);
            snakeArea.setBackground(Color.YELLOW);
            add(snakeArea);

            scoreLabel = new JLabel("Score: 0");
            scoreLabel.setBounds(50, 460, 150, 30);
            add(scoreLabel);

            pauseButton = new JButton("Pause/Resume (P)");
            pauseButton.setBounds(220, 460, 200, 30);
            pauseButton.addActionListener(e -> togglePause());
            add(pauseButton);

            showScoresButton = new JButton("Score Manager");
            showScoresButton.setBounds(50, 500, 150, 30);
            showScoresButton.addActionListener(e -> openScoreManagerGUI());
            add(showScoresButton);

            resetGame();

            // -----------------------------
            // Game Timer
            // -----------------------------
            gameTimer = new javax.swing.Timer(120, e -> gameLoop());
            gameTimer.start();

            // -----------------------------
            // Keyboard Controls
            // -----------------------------
            KeyAdapter k = new KeyAdapter(){
                public void keyPressed(KeyEvent e) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_UP -> { dx = 0; dy = -STEP; }
                        case KeyEvent.VK_DOWN -> { dx = 0; dy = STEP; }
                        case KeyEvent.VK_LEFT -> { dx = -STEP; dy = 0; }
                        case KeyEvent.VK_RIGHT -> { dx = STEP; dy = 0; }
                        case KeyEvent.VK_P -> togglePause();
                        case KeyEvent.VK_G -> triggerManualGameOver();
                    }
                }
            };

            addKeyListener(k);
            snakeArea.addKeyListener(k);

            setVisible(true);
            snakeArea.requestFocusInWindow();
        }

        private void openScoreManagerGUI() {
            ScoreManagerGUI gui = new ScoreManagerGUI(sm);
            gui.setLocationRelativeTo(this);
            gui.setVisible(true);
        }

        private void triggerManualGameOver() {
            // for testing (member1 had this)
            gameOver("Manual trigger (G key)");
        }

        private void togglePause() {
         isPaused = !isPaused;
         snakeArea.repaint();
    // Ensure arrow keys still work after unpausing
           if (!isPaused) {
        snakeArea.requestFocusInWindow();
    }
}


        private void gameLoop() {
            if (isPaused) return;
            if (snake.isEmpty()) return;

            Point head = snake.getFirst();
            Point newHead = new Point(head.x + dx, head.y + dy);

            // Border collision
            if (newHead.x < 0 || newHead.y < 0
                    || newHead.x + SEG > snakeArea.getWidth()
                    || newHead.y + SEG > snakeArea.getHeight()) {
                gameOver("Hit border");
                return;
            }

            snake.addFirst(newHead);

            // Self collision
            if (hasSelfCollision()) {
                gameOver("Hit yourself");
                return;
            }

            // Hurdle collision
           // Hurdle collision (improved: apply penalty once, remove/replace hurdle)
          Food h = checkHurdleCollision(newHead);
        if (h != null) {
    // Reduce score by 3, never below 0
        score = Math.max(0, score - 3);

    // Remove up to 3 tail segments but never reduce snake below 2
             for (int i = 0; i < 3 && snake.size() > 2; i++) {
                snake.removeLast();
            }

    // Remove the collided hurdle so it won't keep triggering on next tick
        hurdles.remove(h);
}


            // Food collision
            if (currentFood != null && newHead.x == currentFood.x && newHead.y == currentFood.y) {
                score += 1;
                currentFood = generateRandomFood();
            } else {
                snake.removeLast();
            }

            scoreLabel.setText("Score: " + score);
            snakeArea.repaint();
        }

        private void gameOver(String msg) {
            // Stop timer so game stops
            if (gameTimer != null) gameTimer.stop();

            // Save score using ScoreManager
            sm.saveScore(playerName, score);

            // If previous GameOverDialog exists, ensure it is closed/stopped
            if (currentGameOverDialog != null) {
                currentGameOverDialog.disposeAndStop();
                currentGameOverDialog = null;
            }

            // Create new GameOverDialog (inner class below)
            currentGameOverDialog = new GameOverDialog(this, playerName, score, msg, sm);
            currentGameOverDialog.setLocationRelativeTo(this);
            currentGameOverDialog.setVisible(true);
        }

        // Reset game by recreating snake and placing food/hurdles
        private void resetGame() {
            snake.clear();
            snake.add(new Point(100, 100));
            snake.add(new Point(90, 100));
            snake.add(new Point(80, 100));

            dx = STEP;
            dy = 0;
            score = 0;

            currentFood = generateRandomFood();
            generateRandomHurdles(HURDLE_COUNT);

            if (gameTimer != null && !gameTimer.isRunning()) {
                gameTimer.start();
            }

            snakeArea.repaint();
        }

        private Food generateRandomFood() {
            int tries = 0;
            Food f;
            do {
                Point p = randomPoint();
                f = new Food(p.x, p.y, "GREEN");
                tries++;
            } while ((isOnSnake(f.x, f.y) || isOnHurdle(f.x, f.y)) && tries < 500);
            return f;
        }

        private void generateRandomHurdles(int count) {
            hurdles.clear();
            int tries = 0;
            while (hurdles.size() < count && tries < 1000) {
                Point p = randomPoint();
                int hx = p.x, hy = p.y;
                if (hx + HUR_WIDTH > snakeArea.getWidth())
                    hx = snakeArea.getWidth() - HUR_WIDTH;
                if (hy + HUR_HEIGHT > snakeArea.getHeight())
                    hy = snakeArea.getHeight() - HUR_HEIGHT;

                boolean overlap = false;
                for (Food h : hurdles) {
                    if (new Rectangle(h.x, h.y, HUR_WIDTH, HUR_HEIGHT)
                            .intersects(new Rectangle(hx, hy, HUR_WIDTH, HUR_HEIGHT))) {
                        overlap = true;
                    }
                }
                if (overlap || isOnSnake(hx, hy)) {
                    tries++;
                    continue;
                }
                hurdles.add(new Food(hx, hy, "HURDLE"));
                tries++;
            }
        }

        private Point randomPoint() {
            int cols = Math.max(1, (snakeArea.getWidth() - SEG) / STEP);
            int rows = Math.max(1, (snakeArea.getHeight() - SEG) / STEP);
            return new Point(rand.nextInt(cols) * STEP, rand.nextInt(rows) * STEP);
        }

        private boolean isOnSnake(int x, int y) {
            for (Point p : snake) 
            if (p.x == x && p.y == y)
                return true;
                return false;
        }

        private boolean isOnHurdle(int x, int y) {
            for (Food h : hurdles) 
                if (new Rectangle(h.x, h.y, HUR_WIDTH, HUR_HEIGHT)
                 .intersects(new Rectangle(x, y, SEG, SEG)))
                 return true;
                return false;
        }

        private Food checkHurdleCollision(Point head){
            for (Food h : hurdles) 
                if (new Rectangle(h.x, h.y, HUR_WIDTH, HUR_HEIGHT)
                    .intersects(new Rectangle(head.x, head.y, SEG, SEG)))
                 return h;
            return null;
        }

        private boolean hasSelfCollision() {
            if (snake.size() < 4) return false;
            Point h = snake.getFirst();
            for (int i = 1; i < snake.size(); i++) {
                if (h.equals(snake.get(i))) return true;
            }
            return false;
        }

        // =====================================================
        //  Inner: ScoreManager GUI (keeps member2 GUI features)
        // =====================================================
        class ScoreManagerGUI extends JFrame {

            private ScoreManager smLocal;
            private JTextField nameField;
            private JTextArea resultArea;

            public ScoreManagerGUI(ScoreManager sm) {
                super("Snake Score Manager");
                this.smLocal = sm;

                setSize(420, 350);
                setLayout(new FlowLayout());

                add(new JLabel("Player Name:"));
                nameField = new JTextField(12);
                add(nameField);

                JButton saveBtn = new JButton("Save Score");
                JButton findBtn = new JButton("Find Score");
                JButton leaderboardBtn = new JButton("Leaderboard");
                JButton resetBtn = new JButton("Reset Scores");

                add(saveBtn);
                add(findBtn);
                add(leaderboardBtn);
                add(resetBtn);

                resultArea = new JTextArea(10, 34);
                resultArea.setEditable(false);
                add(new JScrollPane(resultArea));

                saveBtn.addActionListener(e -> saveScore());
                findBtn.addActionListener(e -> findScore());
                leaderboardBtn.addActionListener(e -> loadLeaderboard());
                resetBtn.addActionListener(e -> resetScores());
            }

            private void saveScore() {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    resultArea.setText("Enter a valid name!");
                    return;
                }
                // For simplicity save current game's score if name matches playerName, else random sample
                int sc = name.equalsIgnoreCase(playerName) ? score : (int)(Math.random()*400 + 100);
                smLocal.saveScore(name, sc);
                resultArea.setText("Saved → " + name + " : " + sc);
            }

            private void findScore() {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    resultArea.setText("Enter a name!");
                    return;
                }
                int s = smLocal.getScoreByName(name);
                if (s == -1) resultArea.setText("Player not found!");
                else resultArea.setText("Score of " + name + ": " + s);
            }

            private void loadLeaderboard() {
                java.util.List<String> list = smLocal.loadLeaderboard();
                StringBuilder sb = new StringBuilder();
                sb.append("🔥 SNAKE GAME LEADERBOARD 🔥\n");
                sb.append("----------------------------\n");
                if (list.isEmpty()) {
                    sb.append("No scores yet.\n");
                    resultArea.setText(sb.toString());
                    return;
                }
                int rank = 1;
                for (String p : list) {
                    String[] parts = p.split(",");
                    String name = parts[0];
                    String sc = parts[1];
                    String medal = "";
                    if (rank == 1) medal = " 🥇";
                    else if (rank == 2) medal = " 🥈";
                    else if (rank == 3) medal = " 🥉";
                    sb.append(rank + ". " + name + " → " + sc + medal + "\n");
                    rank++;
                }
                resultArea.setText(sb.toString());
            }

            private void resetScores() {
                smLocal.resetScores();
                resultArea.setText("Scores reset!");
            }
        }
        // =====================================================
        //  Inner: GameOverDialog (separate window with 15s timer)
        //  This is a heavy, explicit dialog object that keeps its own
        //  timer and exposes disposeAndStop() so GameWindow can cancel it
        // =====================================================
        class GameOverDialog extends JDialog {

            private javax.swing.Timer timer;
            private int countdown = 15; // 15 seconds

            public GameOverDialog(Frame owner, String player, int sc, String reason, ScoreManager sm) {
                super(owner, "Game Over", false);
                setSize(420, 300);
                setLayout(null);

                getContentPane().setBackground(new Color(28, 24, 80));

                JLabel ttl = new JLabel("GAME OVER", SwingConstants.CENTER);
                ttl.setFont(new Font("Arial", Font.BOLD, 34));
                ttl.setForeground(Color.YELLOW);
                ttl.setBounds(50, 15, 320, 50);
                add(ttl);

                JLabel r = new JLabel("Reason: " + reason, SwingConstants.CENTER);
                r.setBounds(20, 80, 380, 20);
                r.setForeground(Color.WHITE);
                add(r);

                JLabel scr = new JLabel("Player: " + player + "   Score: " + sc, SwingConstants.CENTER);
                scr.setBounds(20, 105, 380, 25);
                scr.setForeground(Color.WHITE);
                add(scr);

                JLabel cdown = new JLabel("Restarting in: " + countdown + "s", SwingConstants.CENTER);
                cdown.setBounds(20, 135, 380, 25);
                cdown.setForeground(Color.CYAN);
                add(cdown);

                JButton again = new JButton("Play Again");
                again.setBounds(60, 185, 120, 36);
                again.setBackground(new Color(100, 200, 100));
                add(again);

                JButton lb = new JButton("Leaderboard");
                lb.setBounds(190, 185, 120, 36);
                lb.setBackground(new Color(150, 200, 220));
                add(lb);

                JButton exit = new JButton("Exit");
                exit.setBounds(320, 185, 70, 36);
                exit.setBackground(new Color(255, 160, 100));
                add(exit);

                // LB action
                lb.addActionListener(ev -> {
                    // open leaderboard using ScoreManager.loadLeaderboard()
                    JFrame f = new JFrame("Leaderboard");
                    f.setSize(360, 360);
                    f.setLayout(new BorderLayout());
                    f.getContentPane().setBackground(new Color(18, 18, 60));

                    JLabel t = new JLabel("🔥 LEADERBOARD 🔥", SwingConstants.CENTER);
                    t.setFont(new Font("Arial", Font.BOLD, 22));
                    t.setForeground(new Color(255, 200, 0));
                    f.add(t, BorderLayout.NORTH);

                    JTextArea area = new JTextArea();
                    area.setEditable(false);
                    area.setFont(new Font("Monospaced", Font.BOLD, 16));
                    area.setForeground(Color.WHITE);
                    area.setBackground(new Color(18, 18, 60));

                    java.util.List<String> list = sm.loadLeaderboard();
                    StringBuilder sb = new StringBuilder();
                    int rnk = 1;
                    for (String s : list) {
                        String[] parts = s.split(",");
                        if (parts.length >= 2) {
                            sb.append(rnk).append(". ").append(parts[0]).append(" → ").append(parts[1]).append('\n');
                        }
                        rnk++;
                    }
                    if (list.isEmpty()) sb.append("No scores yet.");
                    area.setText(sb.toString());

                    f.add(new JScrollPane(area), BorderLayout.CENTER);
                    f.setLocationRelativeTo(this);
                    f.setVisible(true);
                });

                // Play Again action --- must stop our timer and restart game without leaving extra dialog
                again.addActionListener(ev -> {
                    stopAndDispose();
                    // close current game window and create a fresh one to ensure clean start
                    Window[] wins = Window.getWindows();
                    for (Window w : wins) if (w instanceof GameWindow) w.dispose();
                    new GameWindow(playerName, sm);
                });

                exit.addActionListener(ev -> {
                    stopAndDispose();
                    System.exit(0);
                });

                // Timer logic (counts down every 1 second)
                timer = new javax.swing.Timer(1000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        countdown--;
                        cdown.setText("Restarting in: " + countdown + "s");
                        Toolkit.getDefaultToolkit().beep();
                        if (countdown <= 0) {
                            stopAndDispose();
                            // auto restart
                            Window[] wins = Window.getWindows();
                            for (Window w : wins) if (w instanceof GameWindow) w.dispose();
                            new GameWindow(playerName, sm);
                        }
                    }
                });
                timer.setInitialDelay(1000);
                timer.start();

                // ensure timer stops if dialog closed unexpectedly
                addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        stopTimer();
                    }
                });

                setLocationRelativeTo(null);
            }

            // Stop timer but keep dialog open
            public void stopTimer() {
                if (timer != null && timer.isRunning()) timer.stop();
            }

            // Stop timer and dispose
            public void stopAndDispose() {
                stopTimer();
                dispose();
            }

            // External disposer used by GameWindow to guarantee a previous dialog is not left running
            public void disposeAndStop() {
                stopAndDispose();
            }
        }

    }

    // =====================================================
    //  MAIN
    // =====================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu());
    }
}
