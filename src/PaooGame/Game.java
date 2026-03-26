package PaooGame;


import PaooGame.Entities.*;
import PaooGame.KeyManager;
import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Map;

import java.awt.*;
import java.awt.image.BufferStrategy;

public class Game implements Runnable {
    private GameWindow wnd;
    private boolean runState;
    private Thread gameThread;
    private BufferStrategy bs;
    private Player player;
    private EntityManager entityManager;

    private KeyManager keyManager;
    private Graphics g;
    private Map map;
    private Gate gate;
    private Camera camera;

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

        // Initializam harta si jucatorul
        map = new Map("/acesta_este_un_test_Ba.json");
        player = new Player(this, 200, 200);
        entityManager = new EntityManager(player);

        /// INAMICI DE TEST
        int numarInamici = 10;
        int orciSpawnati = 0; // Contorizăm câți orci am pus cu succes pe hartă
        while (orciSpawnati < numarInamici) {
            // Generăm coordonate aleatorii
            float randomX = (float) (Math.random() * 1000 + 200);
            float randomY = (float) (Math.random() * 800 + 200);


            float randomX2 = (float) (Math.random() * 1000 + 200);
            float randomY2 = (float) (Math.random() * 800 + 200);

            // Creăm orcul temporar
            Orc1 testOrc = new Orc1(this, randomX, randomY);
            Orc2 testOrc2 = new Orc2(this, randomX2, randomY2);

            // Verificăm dacă locația este validă (dacă picioarele lui nu sunt în perete)
            if (testOrc.canMove(randomX, randomY) && !isLocationOccupied(testOrc.getCollisionBounds(0, 0))) {
                entityManager.addEnemy(testOrc);
                orciSpawnati++; // Am adăugat unul cu succes, trecem la următorul
            }

            if (testOrc2.canMove(randomX2, randomY2) && !isLocationOccupied(testOrc2.getCollisionBounds(0, 0))) {
                entityManager.addEnemy(testOrc2);
                orciSpawnati++; // Am adăugat unul cu succes, trecem la următorul
            }
        }

        gate = new Gate(300, 300);
        camera = new Camera(1920, 1080);
    }

    private boolean isLocationOccupied(Rectangle newBounds) {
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

    public Map getMap() {
        return map;
    }

    @Override
    public void run() {
        InitGame();

        int fps = 60;
        double timePerTick = 1000000000.0 / fps; // Nanosecunde per cadru
        double delta = 0;
        long now;
        long lastTime = System.nanoTime();

        while (runState) { // Verificăm starea de rulare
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
        if (entityManager != null) {
            entityManager.Update();
        }

        if (map != null && player != null) {
            camera.centerOnPlayer(player, map.getWidthInPixels(), map.getHeightInPixels());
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

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, wnd.GetWndWidth(), wnd.GetWndHeight());


        java.awt.geom.AffineTransform oldTransform = g2d.getTransform();


        g2d.scale(camera.getZoom(), camera.getZoom());
        g2d.translate(-camera.getXOffset(), -camera.getYOffset());


        if (map != null) {
            map.DrawLayer(g, 0, null);
            map.DrawLayer(g, 1, null);

            if (gate != null) {
                gate.Draw(g);
            }

            if (entityManager != null) {
                entityManager.Draw(g);

            }
            if (map != null) {
                map.DrawLayer(g, 2, player);
            }

            g2d.setTransform(oldTransform);

            if (player!=null)
                player.drawHUD(g);

            bs.show();
            g.dispose();

        }
    }

    public EntityManager getEntityManager() {
        return entityManager;
    }

    public KeyManager GetKeyManager() {
        return keyManager;
    }
}