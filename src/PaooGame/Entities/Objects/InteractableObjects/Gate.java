package PaooGame.Entities.Objects.InteractableObjects;

import PaooGame.Entities.Player;
import PaooGame.Game;
import PaooGame.Graphics.Assets;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Gate extends InteractiveEntity {
    private boolean isOpen = false;

    public Gate(Game game, int x, int y) {
        super(game, x, y, 96, 96, 20);
    }

    @Override
    protected void onInteract(Player p) {
        if (!isOpen) {
            if (p.hasKey) {
                isOpen = true;
                p.hasKey = false;
                System.out.println("ai deschis poarta bai băiatule!");

                // schimbarea nivelului

            } else {
                System.out.println("ce vreri?");
            }
        }
    }
    @Override
    public void Draw(Graphics g) {

        BufferedImage gateImg;
        String mesaj = "";
        gateImg = isOpen ? Assets.objectsMap.get("openedGate") : Assets.objectsMap.get("closedGate");

        if (gateImg != null) {
            g.drawImage(gateImg, (int) x, (int) y, width, height, null);
        }
        if (isPlayerNear && !isOpen) {
            if (game.getPlayer().hasKey)
                mesaj = "[E] Open the gate";

            g.setColor(Color.BLACK);
            g.drawString(mesaj, (int) x - 20, (int) y - 10);
            g.setColor(Color.WHITE);
            g.drawString(mesaj, (int) x - 21, (int) y - 11);
        }
        g.setColor(Color.RED);
        g.drawRect(interactBounds.x, interactBounds.y, interactBounds.width, interactBounds.height);
    }



    public boolean getIsOpen(){return isOpen;}
    public void setOpen(boolean open) { this.isOpen= open; }
}