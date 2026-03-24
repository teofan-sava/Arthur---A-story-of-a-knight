package PaooGame.Entities;

import PaooGame.Game;
import PaooGame.Graphics.Animation;
import java.awt.*;
import java.util.Random;

public class Orc extends Enemy{
    protected Random random;
    protected int dirX = 0, dirY = 0;

    protected boolean hasDealtDamage = false;
    protected long attackCooldown = 1500;
    protected long lastAttackTimer = 0;

    protected float patrolSpeed;      // Viteza de patrulare (mers)
    protected float chaseSpeed;       // Viteza de urmărire (alergat)

    public Orc(Game game, float x, float y, int health, int damage) {
        super(game, x, y, 64, 64, health, damage);
        this.random = new Random();

        this.patrolSpeed = 0.6f;
        this.chaseSpeed = 1.0f;
    }

    @Override
    public void Update() {
        // Verificări prioritare (Moarte/Rănire)
        if (isDead) { handleDeath(); return; }
        if (isHurt) handleHurt();

        // Calcul distanță către țintă
        Player target = game.getEntityManager().getPlayer();
        float distance = getDistanceTo(target);

        // Decizia AI (Stări)
        decideBehavior(target, distance);

        // Execuție Mișcare
        if (!isAttacking) {
            applyMovement();
        }

        // Actualizare Vizuală
        updateAnimationKey(distance);
        if (animations.containsKey(currentKey)) {
            animations.get(currentKey).Update();
        }
    }

    private void handleDeath() {
        currentKey = "DIE_" + lastDirection;
        if (!animations.get(currentKey).IsFinished()) {
            animations.get(currentKey).Update();
        }
    }

    private void handleHurt() {
        currentKey = "HURT_" + lastDirection;
        if (animations.get(currentKey).IsFinished()) {
            isHurt = false;
        }
        animations.get(currentKey).Update();
    }

    private void decideBehavior(Player p, float distance) {
        float stoppingDistance = 35.0f;

        if (distance <= stoppingDistance) {
            executeAttack(p);
        } else if (distance < 150) {
            executeChase(p, distance);
        } else {
            executePatrol();
        }
    }

    private void executeAttack(Player p) {
        dirX = 0; dirY = 0;

        if (!isAttacking && System.currentTimeMillis() - lastAttackTimer > attackCooldown) {
            isAttacking = true;
            hasDealtDamage = false;
            lastAttackTimer = System.currentTimeMillis();
            animations.get("IDLE_ATTACK_" + lastDirection).Reset();
        }
    }

    private void executeChase(Player p, float distance) {
        isAttacking = false;
        this.speed = chaseSpeed;

        // Delay pentru primul atac (0.5s)
        if (distance > 50) {
            lastAttackTimer = System.currentTimeMillis() - (attackCooldown - 500);
        }

        float diffX = p.getX() - x;
        float diffY = p.getY() - y;
        followPlayer(diffX, diffY);
    }

    private void executePatrol() {
        isAttacking = false;
        this.speed = patrolSpeed;
        lastAttackTimer = System.currentTimeMillis();

        if (System.currentTimeMillis() - lastAIUpdate > aiInterval) {
            chooseNewDirection();
            lastAIUpdate = System.currentTimeMillis();
        }
    }

    private void applyMovement() {
        if (canMoveWithoutStacking()) {
            move();
        } else {
            dirX = 0; dirY = 0;
        }
    }

    private void updateAnimationKey(float distance) {
        if (isAttacking) {
            String attackType = (speed > 0) ? "WALK_ATTACK_" : "IDLE_ATTACK_";
            currentKey = attackType + lastDirection;
            checkAttacks(game.getEntityManager().getPlayer());

            if (animations.get(currentKey).IsFinished()) {
                isAttacking = false;
            }
        }
        else {
            // RUN dacă distanța e mică, WALK în rest
            String moveType = (distance < 150) ? "RUN_" : "WALK_";
            currentKey = (dirX != 0 || dirY != 0) ? moveType + lastDirection : "IDLE_" + lastDirection;
        }
    }

    private void checkAttacks(Player p) {
        if (hasDealtDamage) return;

        Animation anim = animations.get(currentKey);
        int frame = anim.getCurrentFrameIndex();

        // Orcii lovesc la cadrul 4 (mijlocul animației de atac)
        if (frame == 4) {
            Rectangle body = getCollisionBounds(0, 0);
            int range = 25;

            // Calculăm unde lovește orcul
            switch (lastDirection) {
                case "UP"       : attackRect.setBounds(body.x, body.y - range, body.width, range); break;
                case "DOWN"     : attackRect.setBounds(body.x, body.y + body.height, body.width, range); break;
                case "LEFT"     : attackRect.setBounds(body.x - range, body.y, range, body.height); break;
                case "RIGHT"    : attackRect.setBounds(body.x + body.width, body.y, range, body.height); break;
            }

            if (attackRect.intersects(p.getCollisionBounds(0, 0))) {
                p.TakeDamage(this.attackDamage); // Jucătorul ia damage!
                hasDealtDamage = true;
            }
        }
    }

    private void followPlayer(float diffX, float diffY) {

        dirX = (diffX > 0) ? 1 : -1;
        dirY = (diffY > 0) ? 1 : -1;

        if (Math.abs(diffX) > Math.abs(diffY)) {
            lastDirection = (dirX > 0) ? "RIGHT" : "LEFT";
            dirY = 0;
        }
        else {
            lastDirection = (dirY > 0) ? "DOWN" : "UP";
            dirX = 0;
        }
    }

    // Metodă pentru a preveni "clumping" (stivuirea orcilor)
    private boolean canMoveWithoutStacking() {

        if (dirX == 0 && dirY == 0) {
            return true;
        }

        Rectangle nextBounds = getCollisionBounds(dirX * speed, dirY * speed);

        for (Enemy e : game.getEntityManager().getEnemies()) {
            if (e == this || e.isDead()) {
                continue;
            }

            if (nextBounds.intersects(e.getCollisionBounds(0, 0))) {
                return false;
            }
        }
        return true;
    }

    private void chooseNewDirection() {

        int chance = random.nextInt(5);
        dirX = 0; dirY = 0;

        switch (chance) {
            case 0: dirY = -1; lastDirection = "UP"; break;
            case 1: dirY = 1;  lastDirection = "DOWN"; break;
            case 2: dirX = -1; lastDirection = "LEFT"; break;
            case 3: dirX = 1;  lastDirection = "RIGHT"; break;
        }
    }

    private float getDistanceTo(Entity target) {
        float diffX = target.getX() - x;
        float diffY = target.getY() - y;
        return (float) Math.sqrt(diffX * diffX + diffY * diffY);
    }

    private void move() {
        if (dirX != 0 && canMove(x + dirX * speed, y)) {
            x += dirX * speed;
        }

        if (dirY != 0 && canMove(x, y + dirY * speed)) {
            y += dirY * speed;
        }
    }
}
