package PaooGame;

import PaooGame.Entities.*;
import PaooGame.Entities.Objects.InteractableObjects.Chest;
import PaooGame.Entities.Objects.InteractableObjects.Gate;
import PaooGame.Entities.Objects.InteractableObjects.StaticObjects;
import PaooGame.Entities.Objects.InteractableObjects.WineBarrel;
import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.FogOfWar;
import PaooGame.Graphics.Map;
import PaooGame.MouseManager;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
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
    private ArrayList<StaticObjects> objs = new ArrayList<>();
    public enum GameState{
        MENU,
        PLAYING,
        PAUSE,
        SETTINGS,
        CONTROLS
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
    private MenuButton btnBack, btnControls;
    // Butoanele din Settings
    private MenuButton btnToggleSound, btnToggleFS;

    private long startTime;
    private long pauseStart;

    private NPC npc;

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
        btnToggleFS = new MenuButton(this, centerX, 500, 210, 70, "FULL SCREEN");
        btnControls = new MenuButton(this, centerX, 600, 210, 70, "CONTROLS");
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
        maps = new Map[3];
        maps[0] = new Map("/Maps/Level1.json");
        maps[1] = new Map("/Maps/Level2.json");
        maps[2] = new Map("/Maps/Level3.json");
        currentMap = maps[0];
        objs.clear();
        addStaticObjects();
        // Inițializare Manageri și Entități
        levelManager = new LevelManager(this);
        player = new Player(this, 445, 285);
        npc = new NPC(this, 2540, 895);
        entityManager = new EntityManager(player);
        camera = new Camera(1920, 1080);

        // Inițializare Muzică
        backgroundMusic = new SoundManager();
        backgroundMusic.load("/audio/soundtrack.wav");
        backgroundMusic.loop();
        initUI();
        startTime = System.currentTimeMillis();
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

    public long getElapsedTime() {
        if (currentState == GameState.PAUSE) {
            // Dacă e pauză, returnăm timpul scurs până la momentul apăsării pauzei
            return pauseStart - startTime;
        }
        // Dacă suntem în meniu (înainte de start), returnăm 0
        if (currentState == GameState.MENU) {
            return 0;
        }
        // Altfel, timpul real minus timpul de start ajustat
        return System.currentTimeMillis() - startTime;
    }

    private void Update() {
        keyManager.Update();

        if (levelManager != null) {
            levelManager.Update();
        }

        if (keyManager.esc) {
            if (!escPressedLastFrame) {
                if (currentState == GameState.PLAYING) {
                    pauseGame(); // Apelăm metoda centralizată
                } else if (currentState == GameState.PAUSE) {
                    resumeGame(); // Apelăm metoda centralizată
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
                btnControls.Update();
                btnBack.Update();
                break;

            case CONTROLS:
                if (keyManager.esc) {
                    currentState = GameState.SETTINGS;
                }
                break;

            case PLAYING:
                if (levelManager != null) levelManager.Update();
                if (entityManager != null) entityManager.Update();
                if (npc != null) npc.Update();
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

    public void pauseGame() {
        if (currentState == GameState.PLAYING) {
            pauseStart = System.currentTimeMillis();
            currentState = GameState.PAUSE;
        }
    }

    public void resumeGame() {
        if (currentState == GameState.PAUSE) {
            long pauseDuration = System.currentTimeMillis() - pauseStart;
            startTime += pauseDuration;
            currentState = GameState.PLAYING;
        }
    }
    private void goToMenu() {
        setCurrentState(GameState.MENU);
        setCurrentMap(maps[0]);

        if (entityManager != null) {
            entityManager.getEnemies().clear();
        }
    }

    public void nextLevel()
    {
        int thisLevel = levelManager.getCurrentLevelIndex();
        levelManager.startTransition(thisLevel + 1);
        currentMap = maps[thisLevel + 1];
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

            ArrayList<Entity> renderList = new ArrayList<>();
            renderList.addAll(objs);
            if (gate != null) gate.Draw(g);
            if (chest != null) renderList.add(chest);
            if (wine != null) renderList.addAll(wine);
            if (entityManager != null) renderList.addAll(entityManager.getEnemies());
            if(player != null) renderList.add(player);
            if (npc != null) renderList.add(npc);

            renderList.sort((e1, e2) -> {
                float y1 = e1.getY() + e1.getHeight();
                float y2 = e2.getY() + e2.getHeight();
                return Float.compare(y1, y2);
            });

            for (Entity e : renderList) {
                e.Draw(g);
                if (e instanceof Enemy)
                    ((Enemy) e).drawHealthBar(g);
            }


            if (currentMap != null && currentMap.getLayerCount() == 3) {
                currentMap.DrawLayer(g, 2, player, camera);
            }
            if(levelManager.getCurrentLevelIndex()==0)
                g.drawImage(Assets.objectsMap.get("skull"), 2125,1050, 48*2,64*2 , null);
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
            btnControls.Draw(g);
            btnBack.Draw(g);
        } else if (currentState == GameState.CONTROLS) {
            g.drawImage(Assets.menuBackground, 0, 0, currentWidth, currentHeight, null);

            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, currentWidth, currentHeight);

            int originalW = Assets.tutorialImage.getWidth();
            int originalH = Assets.tutorialImage.getHeight();

            int imgW = 1100;
            int imgH = (imgW * originalH) / originalW;

            int xPos = (currentWidth - imgW) / 2;
            int yPos = (currentHeight - imgH) / 2;

            g.drawImage(Assets.tutorialImage, xPos, yPos, imgW, imgH, null);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Press ESC to return", currentWidth / 2 - 120, yPos + imgH + 40);
        }

        if (levelManager != null) {
            levelManager.Draw(g2d, currentWidth, currentHeight);
        }

        bs.show();
        g.dispose();
    }

    public void addStaticObjects()
    {
        objs.add(createStaticObject(2720, 192, 32*3, 48*3, Assets.objectsMap.get("redBanner")));
        objs.add(createStaticObject(2950, 192, 32*3, 48*3, Assets.objectsMap.get("redBanner")));
        objs.add(createStaticObject(1200-96, 3025, 48*2, 64*2, Assets.objectsMap.get("shelfWithSupplies")));
        objs.add(createStaticObject(1200, 3025, 48*2, 64*2, Assets.objectsMap.get("shelfWithSupplies")));
        objs.add(createStaticObject(1200+96, 3025, 48*2, 64*2, Assets.objectsMap.get("shelfWithSupplies")));
        objs.add(createStaticObject(1200+2*96, 3025, 48*2, 64*2, Assets.objectsMap.get("shelfWithSupplies")));
        objs.add(createStaticObject(1200+3*96, 3025, 48*2, 64*2, Assets.objectsMap.get("emptyShelf")));
        objs.add(createStaticObject(2225+96, 3025, 48*2, 64*2, Assets.objectsMap.get("weaponRack")));
        objs.add(createStaticObject(2225+2*96, 3025, 48*2, 64*2, Assets.objectsMap.get("weaponRack")));
        objs.add(createStaticObject(2225+3*96, 3025, 48*2, 64*2, Assets.objectsMap.get("weaponRack")));
        objs.add(createStaticObject(2225, 3025, 48*2, 64*2, Assets.objectsMap.get("emptyWeaponRack")));
        objs.add(createStaticObject(144, 96, 96, 96, Assets.objectsMap.get("closedSteelGate")));
    }

    public StaticObjects createStaticObject(int x, int y, int w, int h,BufferedImage image)
    {
        return new StaticObjects(this, x,y,w,h, image);
    }

    public void saveProgress() {
        SaveManager.save(
                player.getX(),
                player.getY(),
                player.getHealth(),
                player.getScore(),
                getElapsedTime(),
                player.isDrunk(),
                player.getDrunkTimer(),
                player.isHasKey(),
                levelManager.getCurrentLevelIndex(),
                entityManager.getEnemies(),
                getFogOfWar(),
                gate,
                chest,
                wine
        );
    }

    public void loadProgress() {
        Properties props = SaveManager.load();
        if (props == null) {
            System.out.println("Nu s-a găsit niciun fișier de salvare.");
            return;
        }

        // 1. Load Level
        int level = Integer.parseInt(props.getProperty("currentLevel"));
        levelManager.loadLevelDirect(level);

        // 2. Player Data
        player.setX(Float.parseFloat(props.getProperty("playerX")));
        player.setY(Float.parseFloat(props.getProperty("playerY")));
        player.setHealth(Integer.parseInt(props.getProperty("playerHealth")));
        player.setScore(Integer.parseInt(props.getProperty("playerScore")));
        player.setDrunk(Boolean.parseBoolean(props.getProperty("playerIsDrunk")));
        player.setHasKey(Boolean.parseBoolean(props.getProperty("playerHasKey")));

        int savedDrunkTimer = Integer.parseInt(props.getProperty("playerDrunkTimer"));
        if (savedDrunkTimer > 0) {
            player.setDrunk(true);
            player.startDrunk(savedDrunkTimer);
        } else {
            player.setDrunk(false);
            player.setDrunkTimer(0);
        }

        // 3. Timer
        long savedElapsed = Long.parseLong(props.getProperty("elapsedTime"));
        this.startTime = System.currentTimeMillis() - savedElapsed;

        // 4. Chest
        if (props.containsKey("chest_x")) {
            int cx = (int) Float.parseFloat(props.getProperty("chest_x"));
            int cy = (int) Float.parseFloat(props.getProperty("chest_y"));
            int chestState = Integer.parseInt(props.getProperty("chest_open"));

            chest = new Chest(this, cx, cy);
            chest.setState(chestState);
        }

        // 5. Gate
        if (gate != null && props.containsKey("gate_open")) {
            boolean gateOpen = Boolean.parseBoolean(props.getProperty("gate_open"));
            gate.setOpen(gateOpen);
        }

        // 6. WineBarrel
        this.wine.clear();
        int wineCount = Integer.parseInt(props.getProperty("wineCount"));
        for (int i = 0; i < wineCount; i++) {
            int wx = (int) Float.parseFloat(props.getProperty("wine_" + i + "_x"));
            int wy = (int) Float.parseFloat(props.getProperty("wine_" + i + "_y"));
            WineBarrel wb = new WineBarrel(this, wx, wy);
            wb.setState(Integer.parseInt(props.getProperty("wine_" + i + "_state")));
            this.wine.add(wb);
        }

        // 7. Enemies
        entityManager.getEnemies().clear();
        int enemyCount = Integer.parseInt(props.getProperty("enemyCount"));
        for (int i = 0; i < enemyCount; i++) {
            float ex = Float.parseFloat(props.getProperty("enemy_" + i + "_x"));
            float ey = Float.parseFloat(props.getProperty("enemy_" + i + "_y"));
            String type = props.getProperty("enemy_" + i + "_type");

            EnemyType eType;
            switch(type) {
                case "ORC_WARRIOR": eType = EnemyType.ORC_WARRIOR; break;
                case "ORC_BRUTE": eType = EnemyType.ORC_BRUTE; break;
                case "ORC_BOSS": eType = EnemyType.ORC_BOSS; break;
                case "NATURE_SLIME": eType = EnemyType.NATURE_SLIME; break;
                case "POISON_SLIME": eType = EnemyType.POISON_SLIME; break;
                case "FIRE_SLIME": eType = EnemyType.FIRE_SLIME; break;
                default: eType = EnemyType.ORC_WARRIOR; // Fallback de siguranță
            }

            Enemy newEnemy = EnemyFactory.createEnemy(eType, this, ex, ey);
            entityManager.addEnemy(newEnemy);
        }

        // 8. Fog of War
        String fogData = props.getProperty("fogData");

        if (fogData != null) {
            if (fogOfWar == null) {
                fogOfWar = new FogOfWar(currentMap.getWidthInPixels() / 48, currentMap.getHeightInPixels() / 48);
            }

            int[][] state = fogOfWar.getFogState();
            int index = 0;
            for (int y = 0; y < fogOfWar.getRows(); y++) {
                for (int x = 0; x < fogOfWar.getColumns(); x++) {
                    if (index < fogData.length()) {
                        state[x][y] = Character.getNumericValue(fogData.charAt(index));
                        index++;
                    }
                }
            }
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

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    public Gate getGate() { return gate; }
    public Chest getChest() { return chest; }
    public ArrayList<WineBarrel> getWine() { return wine; }
    public ArrayList<StaticObjects> getStaticObjects() {
        return objs;
    }
}