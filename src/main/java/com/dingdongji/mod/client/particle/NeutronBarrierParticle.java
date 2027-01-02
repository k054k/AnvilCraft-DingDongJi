package com.dingdongji.mod.client.particle;

import com.dingdongji.mod.init.ModParticles;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class NeutronBarrierParticle extends SingleQuadParticle {
   /** radians per tick for the orbit spin on absorb (non-repel) particles. */
   private static final float ORBIT_SPEED = 0.6F;
   private static final Quaternionf FLAT_TOP = new Quaternionf().rotationX((float) (-Math.PI / 2.0));
   private static final Quaternionf FLAT_BOTTOM = new Quaternionf().rotationX((float) (Math.PI / 2.0));

   private final boolean isRepel;
   private final float maxSize;
   private final double startY;

   private float quadSizeO;
   private float alphaO;
   private float spinAngle;
   private float spinAngleO;

   protected NeutronBarrierParticle(ClientLevel level, double x, double y, double z, boolean isRepel, boolean isBig, TextureAtlasSprite sprite) {
      super(level, x, y, z, sprite);
      this.isRepel = isRepel;
      this.gravity = 0.0F;
      this.friction = 1.0F;
      this.lifetime = 24;
      this.quadSize = 0.0F;
      this.quadSizeO = 0.0F;
      if (isRepel) {
         this.maxSize = isBig ? 2.4F : 2.0F;
      } else {
         this.maxSize = 1.2F;
      }

      this.alpha = 0.0F;
      this.alphaO = 0.0F;
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.spinAngle = 0.0F;
      this.spinAngleO = 0.0F;
      this.startY = y;
   }

   @Override
   public void tick() {
      this.quadSizeO = this.quadSize;
      this.alphaO = this.alpha;
      this.spinAngleO = this.spinAngle;
      super.tick();

      float t = (float)this.age / (float)this.lifetime;
      float eased = t * t * (3.0F - 2.0F * t);

      this.quadSize = this.maxSize * eased;
      this.alpha = 1.0F - eased;
      this.spinAngle += ORBIT_SPEED;

      if (this.isRepel) {
         this.setPos(this.x, this.startY - 1.2 * (double)t, this.z);
      }
   }

   @Override
   public float getQuadSize(float partialTick) {
      return Mth.lerp(partialTick, this.quadSizeO, this.quadSize);
   }

   @Override
   public int getLightCoords(float partialTick) {
      return 0xF000F0;
   }

   @Override
   public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
      Vec3 camPos = camera.position();
      float cx = (float)(Mth.lerp((double)partialTick, this.xo, this.x) - camPos.x());
      float cy = (float)(Mth.lerp((double)partialTick, this.yo, this.y) - camPos.y());
      float cz = (float)(Mth.lerp((double)partialTick, this.zo, this.z) - camPos.z());
      float size = this.getQuadSize(partialTick);
      float a = Mth.lerp(partialTick, this.alphaO, this.alpha);
      int color = ARGB.colorFromFloat(a, this.rCol, this.gCol, this.bCol);
      int light = this.getLightCoords(partialTick);

      if (!this.isRepel) {
         float rotAngle = -Mth.lerp(partialTick, this.spinAngleO, this.spinAngle);
         Quaternionf rotation = new Quaternionf(camera.rotation()).rotateZ(rotAngle);
         state.add(
            this.getLayer(), cx, cy, cz,
            rotation.x, rotation.y, rotation.z, rotation.w,
            size, this.getU0(), this.getU1(), this.getV0(), this.getV1(),
            color, light
         );
      } else {
         // 水平面正反双面发射，确保俯视与仰视均可见
         state.add(
            this.getLayer(), cx, cy, cz,
            FLAT_TOP.x, FLAT_TOP.y, FLAT_TOP.z, FLAT_TOP.w,
            size, this.getU0(), this.getU1(), this.getV0(), this.getV1(),
            color, light
         );
         state.add(
            this.getLayer(), cx, cy, cz,
            FLAT_BOTTOM.x, FLAT_BOTTOM.y, FLAT_BOTTOM.z, FLAT_BOTTOM.w,
            size, this.getU0(), this.getU1(), this.getV0(), this.getV1(),
            color, light
         );
      }
   }

   @Override
   protected Layer getLayer() {
      return Layer.TRANSLUCENT;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(
         SimpleParticleType type,
         ClientLevel level,
         double x,
         double y,
         double z,
         double xd,
         double yd,
         double zd,
         RandomSource random
      ) {
         boolean isBig = type == ModParticles.NEUTRON_BARRIER_REPEL_BIG.get();
         boolean isRepel = type == ModParticles.NEUTRON_BARRIER_REPEL.get() || isBig;
         return new NeutronBarrierParticle(level, x, y, z, isRepel, isBig, this.sprites.get(random));
      }
   }
}
