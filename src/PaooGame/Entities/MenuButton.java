package PaooGame.Entities;

import PaooGame.Game;
import PaooGame.Graphics.Assets;
import PaooGame.LevelManager;

import java.awt.*;
import java.awt.image.BufferedImage;

public class MenuButton {
    private Game game;
    private Player player;
    private int x, y, width, height;
    private String actionType;

    private Rectangle bounds;
    private boolean isSteppedOn = false;

    public MenuButton(Game game, Player player, int x, int y, int width, int height, String actionType) {
        this.game = game;
        this.player = player;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.actionType = actionType;

        this.bounds = new Rectangle(x, y, width, height);
    }

    public void Update() {

        if (player.getCollisionBounds(0, 0).intersects(bounds)) {
            isSteppedOn = true;
            if (game.GetKeyManager().attack || game.GetKeyManager().interact) {
                triggerAction();
            }
        } else {
            isSteppedOn = false;
        }
    }

    private void triggerAction() {
        if (actionType.equals("START")) {
            System.out.println("SA INCEAPA AVENTURA!");
                game.getLevelManager().startTransition(1);
        } else if (actionType.equals("EXIT")) {
            System.out.println("VALEA");
            System.exit(0);
        }
    }

    public void Draw(Graphics g) {

        BufferedImage currentImg = actionType.equals("START") ? Assets.btnStart : Assets.btnExit;

        if (currentImg != null) {
            g.drawImage(currentImg, x, y, width, height, null);
            if (isSteppedOn) {
                g.setColor(new Color(255, 255, 255, 60));
                g.fillRect(x, y, width, height);

            }
        }
        g.setColor(Color.WHITE);
        g.drawString("WASD || SAGETI  pentru a-ti folosi picioarele!", 100, 200);
        g.drawString("SHIFT pentru a-ti folosi picioarele intr-un mod mai intens!", 100, 250);
        g.drawString("SPACE pentru a ataca", 100, 300);
        g.drawString("E pentru a interactiona", 100, 350);

    }
}