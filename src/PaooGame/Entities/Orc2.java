package PaooGame.Entities;

import PaooGame.Game;
import PaooGame.Graphics.Animation;
import PaooGame.Graphics.Assets;

import java.awt.*;
import java.util.Random;

public class Orc2 extends Orc{

    public Orc2(Game game, float x, float y) {
        // Constructor: game, x, y, width, height, health (8 pt Orc2)
        super(game, x, y, 6, 2);

        this.boundsX = 16; this.boundsY = 10;
        this.boundsWidth = 32; this.boundsHeight = 32;
        this.patrolSpeed = 0.8f; this.chaseSpeed = 1.5f;

        currentKey = "IDLE_DOWN";

        loadAnimations(
                Assets.orc2Walk, Assets.orc2Run, Assets.orc2Idle,
                Assets.orc2Attack, Assets.orc2WalkAndAttack,
                Assets.orc2RunAndAttack, Assets.orc2Hurt, Assets.orc2Die
        );
    }
}
