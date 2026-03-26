package PaooGame.Entities;

import PaooGame.Game;
import PaooGame.Graphics.Animation;
import PaooGame.Graphics.Assets;
import PaooGame.Tiles.Tile;
import java.awt.*;

public class Player extends Creature {

    private final int walkSpeed = 3;        // Viteze de mers
    private final int runSpeed = 6;         // și alergat

    private long lastAttackTimer, attackCooldown = 500; // 500 ms între lovituri
    private long attackTimer = attackCooldown;

    private final int REACH_LR = 25;  // Sabia ajunge mai departe în lateral
    private final int REACH_UD = 15;  // Sabia ajunge mai puțin în sus/jos
    private final int SWING_SIZE = 25; // Lățimea arcului sabiei

    private boolean hasDealtDamage = false; // Flag pentru a preveni multi-hit

    public Player(Game game, float x, float y) {

        // Apelăm constructorul clasei părinte (Creature)
        super(game, x, y, 64, 64, 10, 2);

        this.boundsX = 16;
        this.boundsY = 8;
        this.boundsWidth = 32;
        this.boundsHeight = 48;

        this.speed = walkSpeed;
        initAnimations();
        currentKey = "IDLE_DOWN"; // Cheia de start
    }

    private void initAnimations() {
        // WALK
        animations.put("WALK_DOWN", new Animation(100, Assets.playerWalk[0]));
        animations.put("WALK_LEFT", new Animation(100, Assets.playerWalk[1]));
        animations.put("WALK_RIGHT", new Animation(100, Assets.playerWalk[2]));
        animations.put("WALK_UP", new Animation(100, Assets.playerWalk[3]));

        // RUN
        animations.put("RUN_DOWN", new Animation(70, Assets.playerRun[0]));
        animations.put("RUN_LEFT", new Animation(70, Assets.playerRun[1]));
        animations.put("RUN_RIGHT", new Animation(70, Assets.playerRun[2]));
        animations.put("RUN_UP", new Animation(70, Assets.playerRun[3]));

        // IDLE
        animations.put("IDLE_DOWN", new Animation(200, Assets.playerIdle[0]));
        animations.put("IDLE_LEFT", new Animation(200, Assets.playerIdle[1]));
        animations.put("IDLE_RIGHT", new Animation(200, Assets.playerIdle[2]));
        animations.put("IDLE_UP", new Animation(200, Assets.playerIdle[3]));

        // ATACK (Idle, Walk, Run)
        animations.put("IDLE_ATTACK_DOWN", new Animation(80, Assets.playerAttack[0]));
        animations.put("IDLE_ATTACK_LEFT", new Animation(80, Assets.playerAttack[1]));
        animations.put("IDLE_ATTACK_RIGHT", new Animation(80, Assets.playerAttack[2]));
        animations.put("IDLE_ATTACK_UP", new Animation(80, Assets.playerAttack[3]));

        animations.put("WALK_ATTACK_DOWN", new Animation(80, Assets.playerWalkAndAttack[0]));
        animations.put("WALK_ATTACK_LEFT", new Animation(80, Assets.playerWalkAndAttack[1]));
        animations.put("WALK_ATTACK_RIGHT", new Animation(80, Assets.playerWalkAndAttack[2]));
        animations.put("WALK_ATTACK_UP", new Animation(80, Assets.playerWalkAndAttack[3]));

        animations.put("RUN_ATTACK_DOWN", new Animation(80, Assets.playerRunAndAttack[0]));
        animations.put("RUN_ATTACK_LEFT", new Animation(80, Assets.playerRunAndAttack[1]));
        animations.put("RUN_ATTACK_RIGHT", new Animation(80, Assets.playerRunAndAttack[2]));
        animations.put("RUN_ATTACK_UP", new Animation(80, Assets.playerRunAndAttack[3]));

        // HURT
        animations.put("HURT_DOWN", new Animation(100, Assets.playerHurt[0]));
        animations.put("HURT_LEFT", new Animation(100, Assets.playerHurt[1]));
        animations.put("HURT_RIGHT", new Animation(100, Assets.playerHurt[2]));
        animations.put("HURT_UP", new Animation(100, Assets.playerHurt[3]));

        // DIE
        animations.put("DIE_DOWN", new Animation(100, Assets.playerDie[0]));
        animations.put("DIE_LEFT", new Animation(100, Assets.playerDie[1]));
        animations.put("DIE_RIGHT", new Animation(100, Assets.playerDie[2]));
        animations.put("DIE_UP", new Animation(100, Assets.playerDie[3]));
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void Update() {

        if (isDead) {
            currentKey = "DIE_" + lastDirection;
            if (!animations.get(currentKey).IsFinished()) {
                animations.get(currentKey).Update();
            }
            return; // Oprim orice altă logică (nu se mai poate mișca/ataca)
        }

        // Calculăm starea de bază (Mers sau Fugă)
        boolean moved = handleMovement(); // Modifică x, y și returnează dacă s-a mișcat
        String baseState = game.GetKeyManager().run ? "RUN" : "WALK";
        if (!moved) {
            baseState = "IDLE";
        }

        // Verificăm dacă se apasă atac (SPACE)
        if (game.GetKeyManager().attack && !isAttacking && !isHurt) {
            if (System.currentTimeMillis() - lastAttackTimer >= attackCooldown) {
                isAttacking = true;
                hasDealtDamage = false;
                lastAttackTimer = System.currentTimeMillis(); // Resetăm timpul aici
                animations.get(baseState + "_ATTACK_" + lastDirection).Reset();
            }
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

        if (isAttacking) {
            checkAttacks();
        }

        // Update la animația aleasă
        animations.get(currentKey).Update();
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

    private void checkAttacks() {

        // Dacă am lovit deja în acest swing, nu mai verificăm restul cadrelor
        if (hasDealtDamage) return;

        Animation anim = animations.get(currentKey);
        if (anim == null) return;

        int totalFrames = anim.getFrameCount();
        int frame = anim.getCurrentFrameIndex();

        boolean isImpactFrame = (totalFrames == 8) ? (frame >= 3 && frame <= 5) : (frame >= 2 && frame <= 4);
        if (!isImpactFrame) return;

        // Calculăm Hitbox-ul de Atac
        Rectangle body = getCollisionBounds(0, 0);
        int overlap = 15;

        // Aplicăm razele asimetrice (LR vs UD) calculate anterior
        if (lastDirection.equals("UP")) {
            attackRect.setBounds(body.x + body.width / 2 - SWING_SIZE / 2, body.y - REACH_UD + overlap, SWING_SIZE, REACH_UD);
        }
        else if (lastDirection.equals("DOWN")) {
            attackRect.setBounds(body.x + body.width / 2 - SWING_SIZE / 2, body.y + body.height - overlap, SWING_SIZE, REACH_UD);
        }
        else if (lastDirection.equals("LEFT")) {
            attackRect.setBounds(body.x - REACH_LR + overlap, body.y + body.height / 2 - SWING_SIZE / 2, REACH_LR, SWING_SIZE);
        }
        else if (lastDirection.equals("RIGHT")) {
            attackRect.setBounds(body.x + body.width - overlap, body.y + body.height / 2 - SWING_SIZE / 2, REACH_LR, SWING_SIZE);
        }

        // Verificăm coliziunea cu inamicii
        for (Enemy e : game.getEntityManager().getEnemies()) {
            if (attackRect.intersects(e.getCollisionBounds(0, 0))) {
                e.TakeDamage(this.attackDamage);
                hasDealtDamage = true; // „Încuiem” atacul până la următoarea apăsare de SPACE
                break; // Oprim bucla dacă vrem să lovim un singur inamic per swing
            }
        }
    }

    public void drawHUD(Graphics g) {
        int hudX = 20; // Poziție fixă pe ecran
        int hudY = 20;
        int hudWidth = 150;
        int hudHeight = 20;

        float healthRatio = (float) health / maxHealth;

        // Fundal roșu-închis
        g.setColor(new Color(100, 0, 0));
        g.fillRect(hudX, hudY, hudWidth, hudHeight);

        // Viața (verde)
        g.setColor(new Color(0, 100, 0));
        g.fillRect(hudX, hudY, (int) (hudWidth * healthRatio), hudHeight);

        // Contur alb și text
        g.setColor(Color.WHITE);
        g.drawRect(hudX, hudY, hudWidth, hudHeight);
        g.drawString("LIFE: " + health + " / " + maxHealth, hudX + 5, hudY + 15);
    }

    public void Draw(Graphics g) {

        super.Draw(g); // Apelăm desenarea de bază din Creature

       // drawHUD(g);    // Desenează bara fixă

        //g.setColor(Color.RED);
        //g.drawRect((int)x + (int)((64.0f - 6)/2), (int)y + 40, 6, 10);
    }
}
