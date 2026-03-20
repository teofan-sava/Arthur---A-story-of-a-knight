package PaooGame.Entities;

import PaooGame.Graphics.Assets;
import java.awt.*;

public class Gate {
    private float x, y;
    private int width, height;
    private boolean isOpen = false;


    private Rectangle bounds;

    public Gate(float x, float y) {
        this.x = x;
        this.y = y;
        //2 tileuri lungime si 2 latime
        this.width = 96;
        this.height = 96;

        this.bounds = new Rectangle((int)x, (int)y, width, height);
    }

    public void Update() {

    }

    public void Draw(Graphics g) {

        if (isOpen) {
            g.drawImage(Assets.openedGate, (int)x, (int)y, width, height, null);
        } else {
            g.drawImage(Assets.closedGate, (int)x, (int)y, width, height, null);
        }

        //g.setColor(Color.BLUE);
        //g.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }


    public boolean isSolid() {
        return !isOpen;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void openTheGate() {
        isOpen = true;
    }
}