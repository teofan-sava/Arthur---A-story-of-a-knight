package PaooGame;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyManager implements KeyListener {
    private boolean[] keys; // Tablou pentru toate tastele posibile
    public boolean up, down, left, right, run, attack; // Tastele noastre de interes

    /// ONLY FOR TEST
    public boolean hurt;

    public KeyManager() {
        keys = new boolean[256];
    }

    public void Update() {
        // Mapăm variabilele noastre pe codurile tastelor WASD sau Săgeți
        up = keys[KeyEvent.VK_W] || keys[KeyEvent.VK_UP];
        down = keys[KeyEvent.VK_S] || keys[KeyEvent.VK_DOWN];
        left = keys[KeyEvent.VK_A] || keys[KeyEvent.VK_LEFT];
        right = keys[KeyEvent.VK_D] || keys[KeyEvent.VK_RIGHT];
        run = keys[KeyEvent.VK_SHIFT];

        attack = keys[KeyEvent.VK_SPACE];

        /// ONLY FOR TEST
        hurt = keys[KeyEvent.VK_H];
    }

    @Override
    public void keyPressed(KeyEvent e) {
        keys[e.getKeyCode()] = true; // Tasta a fost apăsată
    }

    @Override
    public void keyReleased(KeyEvent e) {
        keys[e.getKeyCode()] = false; // Tasta a fost eliberată
    }

    @Override
    public void keyTyped(KeyEvent e) { }
}