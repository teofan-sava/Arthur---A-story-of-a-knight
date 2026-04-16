package PaooGame.Entities.Objects.InteractableObjects;

import PaooGame.Entities.Player;
import PaooGame.Game;
import PaooGame.Graphics.Assets;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Chest extends InteractiveEntity {
    private int state = 0;

    public Chest(Game game, int x, int y) {
        super(game, x, y, 48, 48, 10);
    }

    @Override
    protected void onInteract(Player p) {
        if (state == 0) {
            state = 1;
            System.out.println("You have opened the chest");
        } else if (state == 1) {
            state = 2;
            p.hasKey = true;
            System.out.println("You have took the key");
        }
    }

    @Override
    public void Draw(Graphics g) {
        BufferedImage chestImg = (state == 0) ? Assets.chestClosed : Assets.chestOpen;
        if (chestImg != null) {
            g.drawImage(chestImg, x, y, width, height, null);
        }

        if (state == 1 && Assets.key != null) {
            g.drawImage(Assets.key, x + 8, y - 7, 32, 32, null);
        }

        if (isPlayerNear && state < 2) {
            String mesaj = (state == 0) ? "[E] Open" : "[E] take the key";
            g.setColor(Color.BLACK);
            g.drawString(mesaj, x - 3, y - 10);
            g.setColor(Color.WHITE);
            g.drawString(mesaj, x - 5, y - 11);
        }
        g.setColor(Color.RED);
        g.drawRect(interactBounds.x, interactBounds.y, interactBounds.width, interactBounds.height);
    }
}