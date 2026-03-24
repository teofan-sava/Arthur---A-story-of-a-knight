package PaooGame.Entities;

import PaooGame.Game;
import PaooGame.Graphics.Animation;
import PaooGame.Graphics.Assets;

import java.awt.*;
import java.util.Random;

public class Orc1 extends Orc {

    public Orc1(Game game, float x, float y) {
        // Constructor: game, x, y, width, height, health (10 pt Orc1)
        super(game, x, y, 10, 1);

        this.boundsX = 16;
        this.boundsY = 10;
        this.boundsWidth = 32;  // Lățimea corpului real
        this.boundsHeight = 32; // Înălțimea corpului real

        this.patrolSpeed = 0.5f;
        this.chaseSpeed = 1.0f;

        this.random = new Random();
        initAnimations();
        currentKey = "IDLE_DOWN";
    }

    private void initAnimations() {

        // WALK
        animations.put("WALK_DOWN",  new Animation(100, Assets.orc1Walk[0]));
        animations.put("WALK_UP",    new Animation(100, Assets.orc1Walk[1]));
        animations.put("WALK_LEFT",  new Animation(100, Assets.orc1Walk[2]));
        animations.put("WALK_RIGHT", new Animation(100, Assets.orc1Walk[3]));

        //RUN
        animations.put("RUN_DOWN",  new Animation(120, Assets.orc1Run[0]));
        animations.put("RUN_UP",    new Animation(120, Assets.orc1Run[1]));
        animations.put("RUN_LEFT",  new Animation(120, Assets.orc1Run[2]));
        animations.put("RUN_RIGHT", new Animation(120, Assets.orc1Run[3]));

        // IDLE
        animations.put("IDLE_DOWN",  new Animation(200, Assets.orc1Idle[0]));
        animations.put("IDLE_UP",    new Animation(200, Assets.orc1Idle[1]));
        animations.put("IDLE_LEFT",  new Animation(200, Assets.orc1Idle[2]));
        animations.put("IDLE_RIGHT", new Animation(200, Assets.orc1Idle[3]));

        // ATACK (Idle, Walk, Run)
        animations.put("IDLE_ATTACK_DOWN", new Animation(80, Assets.orc1Attack[0]));
        animations.put("IDLE_ATTACK_UP", new Animation(80, Assets.orc1Attack[1]));
        animations.put("IDLE_ATTACK_LEFT", new Animation(80, Assets.orc1Attack[2]));
        animations.put("IDLE_ATTACK_RIGHT", new Animation(80, Assets.orc1Attack[3]));

        animations.put("WALK_ATTACK_DOWN", new Animation(80, Assets.orc1WalkAndAttack[0]));
        animations.put("WALK_ATTACK_UP", new Animation(80, Assets.orc1WalkAndAttack[1]));
        animations.put("WALK_ATTACK_LEFT", new Animation(80, Assets.orc1WalkAndAttack[2]));
        animations.put("WALK_ATTACK_RIGHT", new Animation(80, Assets.orc1WalkAndAttack[3]));

        animations.put("RUN_ATTACK_DOWN", new Animation(80, Assets.orc1RunAndAttack[0]));
        animations.put("RUN_ATTACK_UP", new Animation(80, Assets.orc1RunAndAttack[1]));
        animations.put("RUN_ATTACK_LEFT", new Animation(80, Assets.orc1RunAndAttack[2]));
        animations.put("RUN_ATTACK_RIGHT", new Animation(80, Assets.orc1RunAndAttack[3]));

        // HURT
        animations.put("HURT_DOWN", new Animation(120, Assets.orc1Hurt[0]));
        animations.put("HURT_UP", new Animation(120, Assets.orc1Hurt[1]));
        animations.put("HURT_LEFT", new Animation(120, Assets.orc1Hurt[2]));
        animations.put("HURT_RIGHT", new Animation(120, Assets.orc1Hurt[3]));

        // DIE
        animations.put("DIE_DOWN", new Animation(100, Assets.orc1Die[0]));
        animations.put("DIE_UP", new Animation(100, Assets.orc1Die[1]));
        animations.put("DIE_LEFT", new Animation(100, Assets.orc1Die[2]));
        animations.put("DIE_RIGHT", new Animation(100, Assets.orc1Die[3]));
    }

    @Override
    public void Draw(Graphics g) {
        super.Draw(g);
        //g.setColor(Color.BLUE);
        // Desenează chenarul albastru al hitbox-ului de damage
        //g.drawRect((int)(x + boundsX), (int)(y + boundsY), boundsWidth, boundsHeight);
    }
}
