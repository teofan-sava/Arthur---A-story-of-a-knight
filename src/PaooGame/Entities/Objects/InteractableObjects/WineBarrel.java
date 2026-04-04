package PaooGame.Entities.Objects.InteractableObjects;

import PaooGame.Entities.Player;
import PaooGame.Game;
import PaooGame.Graphics.Assets;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Timer;
import java.util.TimerTask;

public class WineBarrel extends InteractiveEntity {
    private int state = 0;

    public WineBarrel(Game game, int x, int y) {
        super(game, x, y, 30, 60, 10);
    }

    @Override
    protected void onInteract(Player player) {
        if (state == 0 && player.getHealth() < player.getMaxHealth()) {
            state = 1;
            System.out.println("You have drunk the wine");
            int newHp = player.getHealth() + 1;
            player.setHealth(newHp);
            player.setDrunkness();
            Timer timer = new Timer();
            TimerTask task = new TimerTask(){
                int seconds = 10;
                @Override
                public void run() {
                    if( seconds > 0)
                    {
                        System.out.println("Timp rămas: " + seconds + " secunde.");
                        seconds--;
                    }
                    else
                    {
                        player.setDrunkness();
                        timer.cancel();
                    }
                }
            };
            timer.schedule(task, 0, 1000);
        }
    }

    @Override
    public void Draw(Graphics g) {
        BufferedImage wineBarrelImg = (state == 0) ? Assets.unusedWineBarrel : Assets.usedWineBarrel;
        if (wineBarrelImg != null) {
            g.drawImage(wineBarrelImg, x, y, width, height, null);
        }

        if (isPlayerNear && state < 2) {
            String mesaj = (state == 0) ? "[E] Drink some wine" : "You've already drunk the wine!";
            g.setColor(Color.BLACK);
            g.drawString(mesaj, x - 3, y - 10);
            g.setColor(Color.WHITE);
            g.drawString(mesaj, x - 5, y - 11);
        }
        g.setColor(Color.RED);
        g.drawRect(interactBounds.x, interactBounds.y, interactBounds.width, interactBounds.height);
    }
}