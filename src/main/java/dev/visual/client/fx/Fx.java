package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashSet;
import java.util.Set;

/** Cap nhat logic hieu ung moi tick. Toan bo la hinh anh o phia client. */
public final class Fx {
    public static long ticks;

    private static final Set<Integer> DEAD = new HashSet<>();
    private static boolean prevGround = true;

    private Fx() {}

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null || mc.isPaused()) return;
        ticks++;
        ClientPlayerEntity p = mc.player;
        FxRender.update();
        Effects3D.update();

        if (ModuleManager.DEATH.enabled) deaths(mc);
        if (p.isSpectator()) return;

        if (ModuleManager.TRAIL.enabled) Trail.update(p);
        else Trail.clear();
        if (ModuleManager.STEP.enabled) StepGlow.update(p);
        if (ModuleManager.FLIES.enabled) Orbs.update(p);
        if (ModuleManager.PET.enabled) Pets.update(p);
        else Pets.reset();
        if (ModuleManager.AURA.enabled) HandGlow.sparks(mc, p);

        boolean ground = p.isOnGround();
        if (ModuleManager.JUMP.enabled) {
            if (prevGround && !ground && p.getVelocity().y > 0.2) {
                Effects3D.jumpCircle(p.getX(), p.getY() + 0.02, p.getZ());
            } else if (!prevGround && ground && ModuleManager.JUMP.bool("On Landing")) {
                Effects3D.jumpCircle(p.getX(), p.getY() + 0.02, p.getZ());
            }
        }
        prevGround = ground;
    }

    private static void deaths(MinecraftClient mc) {
        Module m = ModuleManager.DEATH;
        double range = Math.min(m.num("Range"), dev.visual.client.Perf.range());
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le)) continue;
            if (le.deathTime <= 0 || !DEAD.add(le.getId())) continue;
            if (m.bool("Players Only") && !(e instanceof PlayerEntity)) continue;
            if (e.squaredDistanceTo(mc.player) > range * range) continue;
            Effects3D.death(le, (int) m.num("Effect"));
        }
        if (DEAD.size() > 256) DEAD.clear();
    }

    /** Goi tu su kien tan cong (chi hinh anh). */
    public static void hit(Entity target) {
        Module m = ModuleManager.HIT;
        if (m == null || !m.enabled) return;
        Effects3D.hit(target);
    }
}
