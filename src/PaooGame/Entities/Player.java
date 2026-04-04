package PaooGame.Entities;

import PaooGame.Game;
import PaooGame.Graphics.Animation;
import PaooGame.Graphics.Assets;

import java.awt.*;

public class Player extends Creature {

    private int walkSpeed = 2;        // Viteze de mers
    private int runSpeed = 20;         // și alergat
    private final int REACH_LR = 25;  // Sabia ajunge mai departe în lateral
    private final int REACH_UD = 15;  // Sabia ajunge mai puțin în sus/jos
    private final int SWING_SIZE = 25; // Lățimea arcului sabiei

    private long lastAttackTimer = 0;
    private final long attackCooldown = 500;

    private long lastHurtTimer = 0;
    private final long invincibilityCooldown = 1000; // 1 secundă invincibilitate după ce ia damage

    private boolean hasDealtDamage = false; // Flag pentru a preveni multi-hit
    public boolean hasKey = false;


    public Player(Game game, float x, float y) {

        super(game, x, y, 64, 64, 10, 2);

        this.boundsX = 20;
        this.boundsY = 20;
        this.boundsWidth = 20;
        this.boundsHeight = 26;
        this.speed = walkSpeed;

        initAnimations();
        currentKey = "IDLE_DOWN"; // Cheia de start
    }

    private void initAnimations() {
        // Ordinea din Assets este: 0=DOWN, 1=LEFT, 2=RIGHT, 3=UP
        String[] dirs = {"DOWN", "LEFT", "RIGHT", "UP"};

        for (int i = 0; i < 4; i++) {
            animations.put("WALK_" + dirs[i], new Animation(100, Assets.playerWalk[i]));
            animations.put("RUN_" + dirs[i], new Animation(70, Assets.playerRun[i]));
            animations.put("IDLE_" + dirs[i], new Animation(200, Assets.playerIdle[i]));

            animations.put("IDLE_ATTACK_" + dirs[i], new Animation(80, Assets.playerAttack[i]));
            animations.put("WALK_ATTACK_" + dirs[i], new Animation(80, Assets.playerWalkAndAttack[i]));
            animations.put("RUN_ATTACK_" + dirs[i], new Animation(80, Assets.playerRunAndAttack[i]));

            animations.put("HURT_" + dirs[i], new Animation(100, Assets.playerHurt[i]));
            animations.put("DIE_" + dirs[i], new Animation(100, Assets.playerDie[i]));
        }
    }

    public void Update() {

        if (isDead) {
            currentKey = "DIE_" + lastDirection;
            if (!animations.get(currentKey).IsFinished()) {
                animations.get(currentKey).Update();
            }
            return;
        }

        checkEnemyContact(); // Verificăm dacă ar călca pe vreun inamic

        boolean moved = handleMovement();
        String baseState = game.GetKeyManager().run ? "RUN" : "WALK";

        if (!moved) {
            baseState = "IDLE";
        }

        handleAttacking(baseState);
        updateAnimationState(baseState);

        animations.get(currentKey).Update();
    }

    private void checkEnemyContact() {
        // Dacă jucătorul este în perioada de invulnerabilitate, ignorăm coliziunea
        if (System.currentTimeMillis() - lastHurtTimer < invincibilityCooldown) {
            return;
        }

        Rectangle playerHitbox = getCollisionBounds(0, 0);

        for (Enemy e : game.getEntityManager().getEnemies()) {
            if (!e.isDead() && playerHitbox.intersects(e.getCollisionBounds(0, 0))) {
                TakeDamage(1); // Jucătorul ia 1 damage
                lastHurtTimer = System.currentTimeMillis(); // Resetăm timer-ul
                break; // Ieșim din loop pentru a lua damage doar de la un singur orc pe frame
            }
        }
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
        }
        if (game.GetKeyManager().down) {
            nextY += speed;
            lastDirection = "DOWN";
        }
        if (game.GetKeyManager().left) {
            nextX -= speed;
            lastDirection = "LEFT";
        }
        if (game.GetKeyManager().right) {
            nextX += speed;
            lastDirection = "RIGHT";
        }

        if (canMove(nextX, y)) x = nextX;
        if (canMove(x, nextY)) y = nextY;

        return (x != oldX || y != oldY);
    }

    private void handleAttacking(String baseState) {
        if (game.GetKeyManager().attack && !isAttacking && !isHurt) {
            if (System.currentTimeMillis() - lastAttackTimer >= attackCooldown) {
                isAttacking = true;
                hasDealtDamage = false;
                lastAttackTimer = System.currentTimeMillis();
                animations.get(baseState + "_ATTACK_" + lastDirection).Reset();
            }
        }

        if (isAttacking) {
            checkAttacks();
        }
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
        switch (lastDirection) {
            case "UP":
                attackRect.setBounds(body.x + body.width / 2 - SWING_SIZE / 2, body.y - REACH_UD + overlap, SWING_SIZE, REACH_UD);
                break;
            case "DOWN":
                attackRect.setBounds(body.x + body.width / 2 - SWING_SIZE / 2, body.y + body.height - overlap, SWING_SIZE, REACH_UD);
                break;
            case "LEFT":
                attackRect.setBounds(body.x - REACH_LR + overlap, body.y + body.height / 2 - SWING_SIZE / 2, REACH_LR, SWING_SIZE);
                break;
            case "RIGHT":
                attackRect.setBounds(body.x + body.width - overlap, body.y + body.height / 2 - SWING_SIZE / 2, REACH_LR, SWING_SIZE);
                break;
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

    private void updateAnimationState(String baseState) {
        if (isHurt) {
            currentKey = "HURT_" + lastDirection;
            if (animations.get(currentKey).IsFinished()) isHurt = false;
        } else if (isAttacking) {
            currentKey = baseState + "_ATTACK_" + lastDirection;
            if (animations.get(currentKey).IsFinished()) isAttacking = false;
        } else {
            currentKey = baseState + "_" + lastDirection;
        }
    }

    public void setDrunkness() {
        runSpeed = -runSpeed;
        walkSpeed = -walkSpeed;
    }

    public void drawHUD(Graphics g) {
        int hudX = 20, hudY = 20, hudWidth = 150, hudHeight = 20;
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
}
