package PaooGame;

import PaooGame.Entities.*;
import PaooGame.Entities.Objects.InteractableObjects.Chest;
import PaooGame.Entities.Objects.InteractableObjects.Gate;
import PaooGame.Entities.Objects.InteractableObjects.WineBarrel;
import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.FogOfWar;
import PaooGame.Graphics.Map;
import PaooGame.MouseManager;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;
import java.util.Properties;

public class Game implements Runnable {
    private GameWindow wnd;
    private boolean runState;
    private Thread gameThread;
    private BufferStrategy bs;
    private Player player;
    private EntityManager entityManager;
    private LevelManager levelManager;
    private Graphics g;
    private SoundManager backgroundMusic;

    private KeyManager keyManager;
    private MouseManager mouseManager;
    private boolean escPressedLastFrame = false;

    private Map[] maps;
    private Map currentMap;
    private Gate gate;
    private Chest chest;
    private ArrayList<WineBarrel> wine = new ArrayList<>();
    private Camera camera;
    private FogOfWar fogOfWar;

    public enum GameState{
        MENU,
        PLAYING,
        PAUSE,
        SETTINGS
    }

    private GameState currentState = GameState.MENU;
    private GameState previousState = GameState.MENU;
    private boolean isMuted = false;
    private boolean isFullscreen = false;

    // Main Menu Buttons
    private MenuButton btnStart, btnLoad, btnSettingsMenu, btnExit;
    // Pause Menu Buttons
    private MenuButton btnResume, btnSave, btnSettingsPause, btnMainMenu;
    // Settings Menu Buttons
    private MenuButton btnBack;
    // Butoanele din Settings
    private MenuButton btnToggleSound, btnToggleFS;

    public Game(String title, int width, int height) {
        // Obiectul GameWindow este creat initial, dar fereastra e construita in InitGame()
        wnd = new GameWindow(title, width, height);
        runState = false;
    }

    private void initUI() {
        int centerX = (wnd.GetWndWidth() / 2) - 105;

        // Butoane Meniu Principal
        btnStart = new MenuButton(this, centerX, 400, 210, 70, "NEW GAME");
        btnLoad = new MenuButton(this, centerX, 500, 210, 70, "LOAD GAME");
        btnSettingsMenu = new MenuButton(this, centerX, 600, 210, 70, "SETTINGS");
        btnExit = new MenuButton(this, centerX, 700, 210, 70, "EXIT");

        // Butoane Meniu Pauză
        btnResume = new MenuButton(this, centerX, 300, 210, 70, "RESUME");
        btnSave = new MenuButton(this, centerX, 400, 210, 70, "SAVE GAME");
        btnSettingsPause = new MenuButton(this, centerX, 500, 210, 70, "SETTINGS");
        btnMainMenu = new MenuButton(this, centerX, 600, 210, 70, "MAIN MENU");

        // Butoane Setări
        btnToggleSound = new MenuButton(this, centerX, 400, 210, 70, "SOUND: ON");
        btnToggleFS    = new MenuButton(this, centerX, 500, 210, 70, "FULL SCREEN");
        btnBack = new MenuButton(this, centerX, 800, 210, 70, "BACK");
    }

    private void InitGame() {
        wnd.BuildGameWindow();

        // Inițializare Input
        keyManager = new KeyManager();
        mouseManager = new MouseManager();
        wnd.GetCanvas().addKeyListener(keyManager);
        wnd.GetCanvas().addMouseListener(mouseManager);
        wnd.GetCanvas().addMouseMotionListener(mouseManager);
        wnd.GetCanvas().setFocusable(true);
        wnd.GetCanvas().requestFocus();

        // Inițializare Resurse și Hărți
        Assets.Init();
        maps = new Map[1];
        maps[0] = new Map("/Maps/Level1.json");
        currentMap = maps[0];

        // Inițializare Manageri și Entități
        levelManager = new LevelManager(this);
        player = new Player(this, 445, 285);
        entityManager = new EntityManager(player);
        camera = new Camera(1920, 1080);

        // Inițializare Muzică
        backgroundMusic = new SoundManager();
        backgroundMusic.load("/audio/soundtrack.wav");
        backgroundMusic.loop();
        initUI();
    }

    public boolean isLocationOccupied(Rectangle newBounds) {
        // Verificăm dacă se suprapune cu jucătorul
        if (newBounds.intersects(player.getCollisionBounds(0, 0))) {
            return true;
        }

        // Verificăm dacă se suprapune cu orice inamic deja spawnat
        for (Enemy e : entityManager.getEnemies()) {
            if (newBounds.intersects(e.getCollisionBounds(0, 0))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void run() {
        InitGame();

        int fps = 60;
        double timePerTick = 1000000000.0 / fps; // Nanosecunde per cadru
        double delta = 0;
        long now;
        long lastTime = System.nanoTime();

        while (runState) {
            now = System.nanoTime();
            delta += (now - lastTime) / timePerTick;
            lastTime = now;

            // Dacă a trecut destul timp pentru un "tick" (update logic)
            if (delta >= 1) {
                Update(); // Actualizăm starea jocului
                Draw();   // Randăm imaginea
                delta--;
            }

            // Reducem consumul de CPU (evităm busy-waiting)
            try {
                // Lăsăm procesorul să facă și altceva pentru o milisecundă
                Thread.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        StopGame(); // Oprim thread-ul corect
    }

    public synchronized void StartGame() {
        if (!runState) {
            runState = true;
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    public synchronized void StopGame() {
        if (runState) {
            runState = false;
            try {
                gameThread.join();
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void Update() {
        keyManager.Update();

        if (levelManager != null) {
            levelManager.Update();
        }

        if (keyManager.esc) {
            if (!escPressedLastFrame) {
                if (currentState == GameState.PLAYING) {
                    currentState = GameState.PAUSE;
                } else if (currentState == GameState.PAUSE) {
                    currentState = GameState.PLAYING;
                }
            }
            escPressedLastFrame = true;
        } else {
            escPressedLastFrame = false;
        }

        // Logică separată clar pe stări
        switch (currentState) {
            case MENU:
                btnStart.Update();
                btnLoad.Update();
                btnSettingsMenu.Update();
                btnExit.Update();
                break;

            case PAUSE:
                btnResume.Update();
                btnSave.Update();
                btnSettingsPause.Update();
                btnMainMenu.Update();
                break;

            case SETTINGS:
                btnToggleSound.Update();
                btnToggleFS.Update();
                btnBack.Update();
                break;

            case PLAYING:
                if (levelManager != null) levelManager.Update();
                if (entityManager != null) entityManager.Update();
                if (chest != null) chest.Update();
                if (gate != null) gate.Update();
                if (fogOfWar != null && player != null) fogOfWar.Update(player);
                if (wine != null) {
                    for (WineBarrel i : wine) i.Update();
                }

                if (currentMap != null && player != null) {
                    camera.centerOnPlayer(player, currentMap.getWidthInPixels(), currentMap.getHeightInPixels());
                }
                break;
        }
    }

    private void goToMenu() {
        setCurrentState(GameState.MENU);
        setCurrentMap(maps[0]);

        if (entityManager != null) {
            entityManager.getEnemies().clear();
        }
    }

    private void Draw() {
        bs = wnd.GetCanvas().getBufferStrategy();
        if (bs == null) {
            wnd.GetCanvas().createBufferStrategy(3);
            return;
        }
        g = bs.getDrawGraphics();
        Graphics2D g2d = (Graphics2D) g;

        int currentWidth = wnd.GetCanvas().getWidth();
        int currentHeight = wnd.GetCanvas().getHeight();

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, wnd.GetWndWidth(), wnd.GetWndHeight());

        java.awt.geom.AffineTransform oldTransform = g2d.getTransform();

        if (currentState == GameState.PLAYING || currentState == GameState.PAUSE) {
            g2d.scale(camera.getZoom(), camera.getZoom());
            g2d.translate(-camera.getXOffset(), -camera.getYOffset());

            if (currentMap != null) {
                currentMap.DrawLayer(g, 0, null, camera);
                currentMap.DrawLayer(g, 1, null, camera);
            }
            if (gate != null) gate.Draw(g);
            if (chest != null) chest.Draw(g);
            g.drawImage(Assets.closedSteelGate, 144, 96, 96, 96, null);
            if (entityManager != null) entityManager.Draw(g);
            if (currentMap != null && currentMap.getLayerCount() == 3) {
                currentMap.DrawLayer(g, 2, player, camera);
            }
            if (wine != null) {
                for (WineBarrel i : wine) i.Draw(g);
            }
            if (fogOfWar != null) fogOfWar.Draw(g, camera);

            // Resetează transformările camerei pentru a desena UI pe ecran fix
            g2d.setTransform(oldTransform);

            // Desenare HUD Player
            if (player != null) player.drawHUD(g);

            // Desenare Overlay de Pauză (Efect semi-transparent de întunecare a jocului)
            if (currentState == GameState.PAUSE) {
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, currentWidth, currentHeight);

                // Desenăm butoanele de pauză peste acest overlay
                btnResume.Draw(g);
                btnSave.Draw(g);
                btnSettingsPause.Draw(g);
                btnMainMenu.Draw(g);
            }
        } else {
            // Dacă nu e PLAYING sau PAUSE, sigur e MENU sau SETTINGS, deci setăm camera normală
            g2d.setTransform(oldTransform);
        }

        if (currentState == GameState.MENU) {
            g.drawImage(Assets.menuBackground, 0, 0, currentWidth, currentHeight, null);
            btnStart.Draw(g);
            btnLoad.Draw(g);
            btnSettingsMenu.Draw(g);
            btnExit.Draw(g);
        } else if (currentState == GameState.SETTINGS) {
            g.drawImage(Assets.menuBackground, 0, 0, currentWidth, currentHeight, null);
            btnToggleSound.Draw(g);
            btnToggleFS.Draw(g);
            btnBack.Draw(g);
        }

        if (levelManager != null) {
            levelManager.Draw(g2d, currentWidth, currentHeight);
        }

        bs.show();
        g.dispose();
    }

    public void saveProgress() {
        SaveManager.save(
                player.getX(),
                player.getY(),
                player.getHealth(),
                levelManager.getCurrentLevelIndex(),
                entityManager.getEnemies(),
                getFogOfWar()
        );
    }

    public void loadProgress() {
        Properties props = SaveManager.load();
        if (props == null) return;

        // Restaurăm Jucătorul și Nivelul
        int level = Integer.parseInt(props.getProperty("currentLevel"));
        levelManager.loadLevelDirect(level); // Încarcă harta

        player.setX(Float.parseFloat(props.getProperty("playerX")));
        player.setY(Float.parseFloat(props.getProperty("playerY")));
        int health = (Integer.parseInt(props.getProperty("playerHealth")));
        player.setHealth(health);

        player.setAttacking(false);
        player.setHurt(false);

        if (health > 0) {
            player.setDead(false);
            player.setCurrentKey("IDLE_DOWN");
        } else {
            player.setDead(true);
            player.setCurrentKey("DIE_DOWN");
            if(player.getAnimations().containsKey("DIE_DOWN")) {
                player.getAnimations().get("DIE_DOWN").Reset();
            }
        }

        // Restaurăm starea ceții
        FogOfWar loadedFog = new FogOfWar(currentMap.getWidthInPixels() / 48, currentMap.getHeightInPixels() / 48);
        String fogData = props.getProperty("fogData");
        if (fogData != null && !fogData.isEmpty()) {
            int[][] state = loadedFog.getFogState();
            int index = 0;
            for (int y = 0; y < loadedFog.getRows(); y++) {
                for (int x = 0; x < loadedFog.getColumns(); x++) {
                    if (index < fogData.length()) {
                        // Extragem caracterul ('0', '1' sau '2') și îl transformăm în int
                        state[x][y] = fogData.charAt(index) - '0';
                        index++;
                    }
                }
            }
        }
        // Setăm ceața în joc
        setFogOfWar(loadedFog);

        // Restaurăm Inamicii
        entityManager.getEnemies().clear(); // Ștergem inamicii generați automat de hartă
        int enemyCount = Integer.parseInt(props.getProperty("enemyCount"));

        for (int i = 0; i < enemyCount; i++) {
            float ex = Float.parseFloat(props.getProperty("enemy_" + i + "_x"));
            float ey = Float.parseFloat(props.getProperty("enemy_" + i + "_y"));
            String type = props.getProperty("enemy_" + i + "_type");

            // Folosim Factory-ul nostru pentru a crea inamicul la locul salvat
            EnemyType eType = type.equals("ORC1") ? EnemyType.ORC_WARRIOR : EnemyType.ORC_BRUTE;
            Enemy newEnemy = EnemyFactory.createEnemy(eType, this, ex, ey);
            entityManager.addEnemy(newEnemy);
        }

        setCurrentState(GameState.PLAYING);
    }

    public void toggleSound() {
        isMuted = !isMuted;
        if (backgroundMusic != null) {
            backgroundMusic.setMute(isMuted);
        }
    }

    public void toggleFullscreen() {
        isFullscreen = !isFullscreen;
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();

        if (isFullscreen) {
            // Trecem la Fullscreen
            wnd.getFrame().dispose(); // Distrugem temporar fereastra pentru a schimba stilul
            wnd.getFrame().setUndecorated(true);
            gd.setFullScreenWindow(wnd.getFrame());
            wnd.getFrame().setVisible(true);
        } else {
            // Revenim la 1920x1080 (Windowed)
            gd.setFullScreenWindow(null);
            wnd.getFrame().dispose();
            wnd.getFrame().setUndecorated(false);
            wnd.getFrame().setSize(1920, 1080);
            wnd.getFrame().setLocationRelativeTo(null);
            wnd.getFrame().setVisible(true);
        }
    }

    public boolean isMuted() {
        return isMuted;
    }

    public boolean isFullscreen() {
        return isFullscreen;
    }

    public void setPreviousState(GameState state) {
        this.previousState = state;
    }

    public GameState getPreviousState() {
        return previousState;
    }
    public GameState getCurrentState() {
        return currentState;
    }

    public EntityManager getEntityManager() {
        return entityManager;
    }

    public KeyManager GetKeyManager() {
        return keyManager;
    }

    public void resetWine() {
        this.wine.clear();
    }

    public void setCurrentState(GameState state) {
        this.currentState = state;
    }

    public void setCurrentMap(Map map) {
        this.currentMap = map;
    }

    public Map getMap() {
        return currentMap;
    }

    public Player getPlayer() {
        return player;
    }

    public void setGate(Gate gate) {
        this.gate = gate;
    }

    public void setChest(Chest chest) {
        this.chest = chest;
    }

    public void setWine(WineBarrel barrel) {
        this.wine.add(barrel);
    }

    public LevelManager getLevelManager() {
        return levelManager;
    }

    public Map[] getMaps() {
        return maps;
    }

    public void setFogOfWar(FogOfWar fow) {
        this.fogOfWar = fow;
    }

    public FogOfWar getFogOfWar() {
        return fogOfWar;
    }

    public MouseManager getMouseManager() {
        return mouseManager;
    }

}