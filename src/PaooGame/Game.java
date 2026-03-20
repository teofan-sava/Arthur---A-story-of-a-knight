package PaooGame;

import PaooGame.Entities.Gate;
import PaooGame.Entities.Player;
import PaooGame.KeyManager;
import PaooGame.GameWindow.GameWindow;
import PaooGame.Graphics.Animation;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Map;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.awt.image.BufferStrategy;

public class Game implements Runnable {
    private GameWindow      wnd;
    private boolean         runState;
    private Thread          gameThread;
    private BufferStrategy  bs;
    private Player          player;

    private KeyManager      keyManager;
    private Graphics        g;
    private Map             map;
    private Gate gate;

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
        gate = new Gate(300,300);
    }
    public Map getMap()
    {
        return map;
    }

    public void run() {
        InitGame();

        long oldTime = System.nanoTime();
        long curentTime;

        final int framesPerSecond = 60;
        final double timeFrame = (double) 1000000000 / framesPerSecond;

        while (runState) {
            curentTime = System.nanoTime();
            if ((curentTime - oldTime) > timeFrame) {
                Update();
                Draw();
                oldTime = curentTime;
            }
        }
        StopGame();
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
        if (player != null) {
            player.Update();
        }
    }

    private void Draw() {

        bs = wnd.GetCanvas().getBufferStrategy();
        if (bs == null) {
            wnd.GetCanvas().createBufferStrategy(3);
            return;
        }
        g = bs.getDrawGraphics();


        //g.setColor(Color.WHITE);
      //  g.fillRect(0, 0, wnd.GetWndWidth(), wnd.GetWndHeight());

        if (map != null)
        {
            map.DrawLayer(g,0);
            map.DrawLayer(g,1);
        }
        if(gate!=null)
        {
            gate.Draw(g);
        }

        if (player != null)
        {
            player.Draw(g);
        }

        map.DrawLayer(g,2);

        bs.show();
        g.dispose();
    }

    public KeyManager GetKeyManager() {
        return keyManager;
    }
}