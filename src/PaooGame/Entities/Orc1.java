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

        this.boundsX = 16; this.boundsY = 10;
        this.boundsWidth = 32; this.boundsHeight = 32;
        this.patrolSpeed = 0.5f; this.chaseSpeed = 1.0f;

        currentKey = "IDLE_DOWN";

        loadAnimations(
                Assets.orc1Walk, Assets.orc1Run, Assets.orc1Idle,
                Assets.orc1Attack, Assets.orc1WalkAndAttack,
                Assets.orc1RunAndAttack, Assets.orc1Hurt, Assets.orc1Die
        );
    }
}
