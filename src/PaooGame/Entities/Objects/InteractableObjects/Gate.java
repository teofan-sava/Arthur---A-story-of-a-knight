package PaooGame.Entities.Objects.InteractableObjects;

import PaooGame.Entities.Player;
import PaooGame.Game;
import PaooGame.Graphics.Assets;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Gate extends InteractiveEntity {
    private boolean isOpen = false;
    private boolean isSteel;

    public Gate(Game game, int x, int y) {
        super(game, x, y, 96, 96, 20);
    }
    public Gate(Game game, int x, int y, boolean isSteel) {
        super(game, x, y, 96, 96, 20);
        this.isSteel = isSteel;
    }
    @Override
    protected void onInteract(Player p) {
        if(isSteel)
            return;
        else
        if (!isOpen) {
            if (p.hasKey) {
                isOpen = true;
                p.hasKey = false;
                System.out.println("ai deschis poarta bai baiatule!");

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

        if (isSteel)
            gateImg = Assets.closedSteelGate;
        else
            gateImg = isOpen ? Assets.openedGate : Assets.closedGate;


        if (gateImg != null) {
            g.drawImage(gateImg, x, y, width, height, null);
        }
        if (isPlayerNear && !isOpen && !isSteel) {
            if (game.getPlayer().hasKey)
                mesaj = "[E] Open the gate";

            g.setColor(Color.BLACK);
            g.drawString(mesaj, x - 20, y - 10);
            g.setColor(Color.WHITE);
            g.drawString(mesaj, x - 21, y - 11);
        }
        g.setColor(Color.RED);
        g.drawRect(interactBounds.x, interactBounds.y, interactBounds.width, interactBounds.height);
    }
}