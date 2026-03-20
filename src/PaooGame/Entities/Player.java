package PaooGame.Entities;

import PaooGame.Game;
import PaooGame.Graphics.Animation;
import PaooGame.Graphics.Assets;
import PaooGame.Tiles.Tile;
import PaooGame.Graphics.Map;
import java.awt.*;
import java.util.HashMap;

public class Player {

    private Game game;                      // Referință către joc pentru a accesa tastatura
    private float x, y;                     // Poziția personajului

    private final int walkSpeed = 3;        // Viteze de mers
    private final int runSpeed = 6;         // și alergat

    private int health = 10;                // Personajul moare la 0 hp
    private boolean isHurt = false;
    private boolean isDead = false;
    private boolean isAttacking = false;    // Flag pentru a gestiona starea de atac

    private HashMap<String, Animation> animations;
    private String currentKey;
    private String lastDirection = "DOWN";  // Memorează ultima direcție pentru Idle

    public Player(Game game, float x, float y) {
        this.game = game;
        this.x = x;
        this.y = y;

        animations = new HashMap<>();

        // Adăugăm animațiile în HashMap
        animations.put("WALK_DOWN", new Animation(100, Assets.playerWalk[0]));
        animations.put("WALK_LEFT", new Animation(100, Assets.playerWalk[1]));
        animations.put("WALK_RIGHT", new Animation(100, Assets.playerWalk[2]));
        animations.put("WALK_UP", new Animation(100, Assets.playerWalk[3]));

        animations.put("RUN_DOWN", new Animation(70, Assets.playerRun[0]));
        animations.put("RUN_LEFT", new Animation(70, Assets.playerRun[1]));
        animations.put("RUN_RIGHT", new Animation(70, Assets.playerRun[2]));
        animations.put("RUN_UP", new Animation(70, Assets.playerRun[3]));

        animations.put("IDLE_DOWN", new Animation(200, Assets.playerIdle[0]));
        animations.put("IDLE_LEFT", new Animation(200, Assets.playerIdle[1]));
        animations.put("IDLE_RIGHT", new Animation(200, Assets.playerIdle[2]));
        animations.put("IDLE_UP", new Animation(200, Assets.playerIdle[3]));

        // ATAC (Când stai pe loc)
        animations.put("IDLE_ATTACK_DOWN", new Animation(80, Assets.playerAttack[0]));
        animations.put("IDLE_ATTACK_LEFT", new Animation(80, Assets.playerAttack[1]));
        animations.put("IDLE_ATTACK_RIGHT", new Animation(80, Assets.playerAttack[2]));
        animations.put("IDLE_ATTACK_UP", new Animation(80, Assets.playerAttack[3]));

        // ATAC DIN MERS
        animations.put("WALK_ATTACK_DOWN", new Animation(80, Assets.playerWalkAndAttack[0]));
        animations.put("WALK_ATTACK_LEFT", new Animation(80, Assets.playerWalkAndAttack[1]));
        animations.put("WALK_ATTACK_RIGHT", new Animation(80, Assets.playerWalkAndAttack[2]));
        animations.put("WALK_ATTACK_UP", new Animation(80, Assets.playerWalkAndAttack[3]));

        // ATAC DIN ALERGARE
        animations.put("RUN_ATTACK_DOWN", new Animation(80, Assets.playerRunAndAttack[0]));
        animations.put("RUN_ATTACK_LEFT", new Animation(80, Assets.playerRunAndAttack[1]));
        animations.put("RUN_ATTACK_RIGHT", new Animation(80, Assets.playerRunAndAttack[2]));
        animations.put("RUN_ATTACK_UP", new Animation(80, Assets.playerRunAndAttack[3]));

        animations.put("HURT_DOWN", new Animation(100, Assets.playerHurt[0]));
        animations.put("HURT_LEFT", new Animation(100, Assets.playerHurt[1]));
        animations.put("HURT_RIGHT", new Animation(100, Assets.playerHurt[2]));
        animations.put("HURT_UP", new Animation(100, Assets.playerHurt[3]));

        animations.put("DIE_DOWN", new Animation(100, Assets.playerDie[0]));
        animations.put("DIE_LEFT", new Animation(100, Assets.playerDie[1]));
        animations.put("DIE_RIGHT", new Animation(100, Assets.playerDie[2]));
        animations.put("DIE_UP", new Animation(100, Assets.playerDie[3]));

        currentKey = "IDLE_DOWN";
    }

    public void Update() {

        if (isDead) {
            currentKey = "DIE_" + lastDirection;
            if (!animations.get(currentKey).IsFinished()) {
                animations.get(currentKey).Update();
            }
            return; // Oprim orice altă logică (nu se mai poate mișca/ataca)
        }

        /// DOAR PENTRU VERIFICARE
        if (game.GetKeyManager().hurt && !isHurt) {
            TakeDamage(1);
        }

        // Calculăm starea de bază (Mers sau Fugă)
        boolean moved = handleMovement(); // Modifică x, y și returnează dacă s-a mișcat
        String baseState = game.GetKeyManager().run ? "RUN" : "WALK";
        if (!moved) {
            baseState = "IDLE";
        }

        // Verificăm dacă se apasă atac (SPACE)
        if (game.GetKeyManager().attack && !isAttacking && !isHurt) {
            isAttacking = true;
            animations.get(baseState + "_ATTACK_" + lastDirection).Reset(); //
        }

        // Stabilim ce animație afișăm (currentKey)
        if (isHurt) {
            currentKey = "HURT_" + lastDirection;
            if (animations.get(currentKey).IsFinished()) {
                isHurt = false;
            }
        } else if (isAttacking) {
            currentKey = baseState + "_ATTACK_" + lastDirection;
            if (animations.get(currentKey).IsFinished()) {
                isAttacking = false;
            }
        } else {
            currentKey = baseState + "_" + lastDirection;
        }

        // Update la animația aleasă
        animations.get(currentKey).Update();
    }

    public void TakeDamage(int damage) {
        if (isDead) {
            return;
        }

        health -= damage;
        isHurt = true;
        isAttacking = false; // Întrerupem atacul dacă suntem loviți
        animations.get("HURT_" + lastDirection).Reset();

        if (health <= 0) {
            health = 0;
            isDead = true;
            animations.get("DIE_" + lastDirection).Reset();
        }

        System.out.println("Health: " + health); // Depanare în consolă
    }

    private boolean onStairs() {
        //verificam mijlocul partii de jos a personajului
        int centerX = (int) (x + 32);
        int footY = (int) (y + 64 - 20);

        int numLayers = game.getMap().getLayerCount();


        for (int i = 0; i < numLayers; i++) {
            Tile currentTile = game.getMap().GetTile(centerX, footY, i);


            if (currentTile != null && currentTile.IsStairs()) {
                return true;
            }
        }

        return false;
    }

    private boolean canMove(float nextX, float nextY) {


        //Facem un hitbox la piciorele personajului
        int hitboxWidth = 6;
        int hitboxHeight = 10;
        float offsetX = (64.0f - hitboxWidth)/2;
        float offsetY = 40;


        return !isSolid(nextX + offsetX, nextY + offsetY) &&                //  stanga sus
                !isSolid(nextX + offsetX + hitboxWidth, nextY + offsetY) && // dreapta sus
                !isSolid(nextX + offsetX, nextY + offsetY + hitboxHeight) && // stanga jos
                !isSolid(nextX + offsetX + hitboxWidth, nextY + offsetY + hitboxHeight); // dreapta jos
    }

    private boolean isSolid(float px, float py) {

       //aflam pe ce pixeli ai tileului se afla persoanjul pentru a sti daca partea respectiva este solida sau nu
        int tileX = (int)(px / Tile.TILE_WIDTH);
        int tileY = (int)(py / Tile.TILE_HEIGHT);

        float relX = px - (tileX * Tile.TILE_WIDTH);
        float relY = py - (tileY * Tile.TILE_HEIGHT);

        int numLayers = game.getMap().getLayerCount() - 1;

        for (int i = 0; i < numLayers; i++) {
            Tile t = game.getMap().GetTile((int)px, (int)py, i);

            if (t != null && t.IsSolidAt(relX, relY)) {
                return true;
            }
        }

        return false;
    }
    private boolean handleMovement() {

        float oldX = x;
        float oldY = y;
        float speed = game.GetKeyManager().run ? runSpeed : walkSpeed;

        if (onStairs()) speed *= 0.75f;

        float nextX = x;
        float nextY = y;

        if (game.GetKeyManager().up) {
            nextY -= speed;
            lastDirection = "UP";
        } else if (game.GetKeyManager().down) {
            nextY += speed;
            lastDirection = "DOWN";
        }

        if (game.GetKeyManager().left) {
            nextX -= speed;
            lastDirection = "LEFT";
        } else if (game.GetKeyManager().right) {
            nextX += speed;
            lastDirection = "RIGHT";
        }

        if (canMove(nextX, y)) {
            x = nextX;

        }
        if (canMove(x, nextY)) {
            y = nextY;

        }

        return (x != oldX || y != oldY);
    }

    public void Draw(Graphics g) {
        // Personajul se desenează singur folosind contextul grafic primit
        g.drawImage(animations.get(currentKey).GetCurrentFrame(), (int)x, (int)y, null);

        g.setColor(Color.RED);
        g.drawRect((int)x + (int)((64.0f - 6)/2), (int)y + 40, 6, 10);
    }
}
