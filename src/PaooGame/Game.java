package PaooGame;


import PaooGame.Entities.*;
import PaooGame.Entities.Objects.InteractableObjects.Chest;
import PaooGame.Entities.Objects.InteractableObjects.Gate;
import PaooGame.Entities.Objects.InteractableObjects.WineBarrel;
import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.FogOfWar;
import PaooGame.Graphics.Map;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;

public class Game implements Runnable {
    private GameWindow wnd;
    private boolean runState;
    private Thread gameThread;
    private BufferStrategy bs;
    private Player player;
    private EntityManager entityManager;

    private KeyManager keyManager;
    private Graphics g;

    private Map[] maps;
    private Map currentMap;
    private Gate gate;
    private Chest chest;
    private ArrayList<WineBarrel> wine = new ArrayList<>();
    private Camera camera;
    private FogOfWar fogOfWar;
    public enum GameState{
        MENU,
        PLAYING
    }
    private GameState currentState = GameState.MENU;
    private MenuButton btnStart;
    private MenuButton btnExit;
    private LevelManager levelManager;

    public Game(String title, int width, int height) {
        // Obiectul GameWindow este creat initial, dar fereastra e construita in InitGame()
        wnd = new GameWindow(title, width, height);
        runState = false;
    }

    private void InitGame() {
        // Construim fereastra si setam focus-ul pentru tastatura
        wnd.BuildGameWindow();

        keyManager = new KeyManager();
        wnd.GetCanvas().addKeyListener(keyManager);
        wnd.GetCanvas().setFocusable(true);
        wnd.GetCanvas().requestFocus();

        // Incarcam resursele grafice
        Assets.Init();
        maps = new Map[2];
        maps[0] = new Map("/Maps/mainMenu.json");
        maps[1] = new Map("/Maps/Level1.json");

        levelManager = new LevelManager(this);
        currentMap = maps[0];
        player = new Player(this, 445, 285);
        entityManager = new EntityManager(player);


        btnStart = new MenuButton(this, player, 300, 300, 150, 50, "START");
        btnExit = new MenuButton(this, player, 500, 300, 150, 50, "EXIT");

        camera = new Camera(1920, 1080);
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
        if (currentState == GameState.MENU) {
            if (player != null) player.Update();
            if (btnStart != null) btnStart.Update();
            if (btnExit != null) btnExit.Update();

        } else if (currentState == GameState.PLAYING) {

            if (entityManager != null) entityManager.Update();
            if (chest != null) chest.Update();
            if (gate != null) gate.Update();
            if (fogOfWar != null && player != null) fogOfWar.Update(player);
            if(wine != null)
                for (WineBarrel i : wine)
                    i.Update();
        }


        if (currentMap != null && player != null) {
            camera.centerOnPlayer(player, currentMap.getWidthInPixels(), currentMap.getHeightInPixels());
        }
    //System.out.println("x: " + player.getX());
    //System.out.println("y: " + player.getY());

    }

    public void resetWine()
    {
        this.wine.clear();
    }
    public void setCurrentState(GameState state) { this.currentState = state; }
    public void setCurrentMap(Map map) { this.currentMap = map; }
    public Map getMap() {
        return currentMap;
    }
    public Player getPlayer() { return player;}
    public void setGate(Gate gate) { this.gate = gate; }
    public void setChest(Chest chest) { this.chest = chest; }
    public void setWine(WineBarrel barrel){this.wine.add(barrel); }
    public LevelManager getLevelManager() {return levelManager; }
    public Map[] getMaps() {return maps;}
    public void setFogOfWar(FogOfWar fow) { this.fogOfWar = fow; }

    private void Draw() {
        bs = wnd.GetCanvas().getBufferStrategy();
        if (bs == null) {
            wnd.GetCanvas().createBufferStrategy(3);
            return;
        }
        g = bs.getDrawGraphics();
        Graphics2D g2d = (Graphics2D) g;

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, wnd.GetWndWidth(), wnd.GetWndHeight());


        java.awt.geom.AffineTransform oldTransform = g2d.getTransform();


        g2d.scale(camera.getZoom(), camera.getZoom());
        g2d.translate(-camera.getXOffset(), -camera.getYOffset());

        if(currentMap!=null) {
            currentMap.DrawLayer(g, 0, null, camera);
            currentMap.DrawLayer(g, 1, null, camera);
        }

        if (currentState == GameState.MENU) {
            if (btnStart != null) btnStart.Draw(g);
            if (btnExit != null) btnExit.Draw(g);
            if (player != null) player.Draw(g); // Desenăm jucătorul peste podea
        }
        else if (currentState == GameState.PLAYING) {
            if (gate != null) gate.Draw(g);
            if (chest != null) chest.Draw(g);
            g.drawImage(Assets.closedSteelGate, 144,96, 96,96 , null);
            if (entityManager != null) entityManager.Draw(g);
            if (currentMap != null && currentMap.getLayerCount() == 3) {
                currentMap.DrawLayer(g, 2, player, camera);
            }
            if(wine != null)
                for (WineBarrel i : wine)
                    i.Draw(g);
            if (fogOfWar != null) {
                fogOfWar.Draw(g, camera);
            }
        }

            g2d.setTransform(oldTransform);

            if (player != null)
                player.drawHUD(g);

        if (levelManager != null) {
            levelManager.Draw(g2d, wnd.GetWndWidth(), wnd.GetWndHeight());
        }

            bs.show();
            g.dispose();

        }

    public EntityManager getEntityManager() {
        return entityManager;
    }

    public KeyManager GetKeyManager() {
        return keyManager;
    }
}