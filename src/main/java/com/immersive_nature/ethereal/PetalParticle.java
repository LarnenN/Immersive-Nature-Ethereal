package com.immersive_nature.ethereal;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;

/** A petal: sinks slowly, turns a little on its way and lies still on the ground. */
public class PetalParticle extends TextureSheetParticle {

    private static final double SINK = 0.003, FASTEST = 0.14;
    private final float turn;

    public PetalParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, 0, -3, 0);
        setSize(1, 1);
        pickSprite(sprites);
        quadSize *= 0.4f + 0.6f * random.nextFloat();
        lifetime = (int) (16 / (0.2 + 0.8 * random.nextDouble()));
        turn = (random.nextFloat() - 0.5f) * 0.1f * Mth.TWO_PI;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        oRoll = roll;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        if (onGround) oRoll = roll = 0;
        else roll += turn;
        move(xd, yd, zd);
        yd = Math.max(yd - SINK, -FASTEST);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
