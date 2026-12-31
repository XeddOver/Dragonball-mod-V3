package dev.ultimateblock.dbz.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ultimateblock.dbz.Combat;
import dev.ultimateblock.dbz.DbzMod;
import dev.ultimateblock.dbz.Forms;
import dev.ultimateblock.dbz.Look;
import dev.ultimateblock.dbz.Tech;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Geometría luminosa propia: aura, pelo dorado, rayos, esfera y haz. */
public final class Effects {
    private Effects() {}

    public static void render(RenderLevelStageEvent.AfterTranslucentBlocks event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer out = buffers.getBuffer(RenderType.lightning());
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = pose.last().pose();

        VertexConsumer solid = buffers.getBuffer(RenderType.debugQuads());
        for (Player p : mc.level.players()) {
            boolean own = p == mc.player && mc.options.getCameraType().isFirstPerson();
            Look look = p.getData(DbzMod.LOOK);
            if (p.isInvisible() || own || look.hair() == 0) continue;
            Combat c = p.getData(DbzMod.COMBAT);
            String race = p.getData(DbzMod.PLAYER_DATA).raza();
            int color = c.form() > 0 && race.equals("saiyan") ? Forms.color(race, c.form()) : Look.COLORS[look.hairColor()];
            hair(solid, m, p.getPosition(partial).add(0, p.getBbHeight() + 0.02, 0), p.getViewYRot(partial), look.hair(), color);
        }
        buffers.endBatch(RenderType.debugQuads());
        out = buffers.getBuffer(RenderType.lightning());

        for (Player p : mc.level.players()) {
            Combat c = p.getData(DbzMod.COMBAT);
            if (p.isInvisible() || (!c.charging() && !c.flying() && c.form() == 0 && c.kame() == 0
                    && c.beam() == 0 && c.burst() == 0)) continue;
            Vec3 feet = p.getPosition(partial);
            float t = p.tickCount + partial;
            boolean own = p == mc.player && mc.options.getCameraType().isFirstPerson();
            Tech tech = Tech.ALL[Math.floorMod(c.tech(), Tech.ALL.length)];
            String race = p.getData(DbzMod.PLAYER_DATA).raza();
            int color = c.form() > 0 ? Forms.color(race, c.form()) : Look.AURAS[p.getData(DbzMod.LOOK).aura()];

            if ((c.form() > 0 || c.charging() || c.flying()) && !own) {
                aura(out, m, feet, t, color, c.charging() ? 1.4f : 1f + c.form() * 0.1f);
            }
            if (c.form() >= 2) bolts(out, m, feet, p.tickCount);
            if (c.burst() > 0) burst(out, m, feet, 30 - c.burst() + partial, color);
            Vec3 view = p.getViewVector(partial);
            Vec3 hands = p.getEyePosition(partial).add(view.scale(0.9)).add(0, -0.4, 0);
            if (c.kame() > 0) {
                double r = 0.05 + Math.min(c.kame(), 40) * 0.006 * tech.radius() + Math.sin(t * 1.7) * 0.015;
                sphere(out, m, hands, r, 0xFFFFFF, 230);
                sphere(out, m, hands, r * 2, tech.color(), 90);
            }
            if (c.beam() > 0) {
                Vec3 end = mc.level.clip(new ClipContext(hands, hands.add(view.scale(tech.range())),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
                double fade = Math.min(1, c.beam() / 6.0) * tech.radius();
                double wobble = 1 + Math.sin(t * 2.5) * 0.12;
                cone(out, m, hands, end, 0.14 * fade * wobble, 0.14 * fade * wobble, 0xFFFFFF, 220);
                cone(out, m, hands, end, 0.28 * fade * wobble, 0.34 * fade * wobble, tech.color(), 120);
                cone(out, m, hands, end, 0.45 * fade, 0.6 * fade, tech.color(), 50);
                sphere(out, m, end, 0.9 * fade * wobble, tech.color(), 140);
            }
        }
        pose.popPose();
        buffers.endBatch(RenderType.lightning());
    }

    /** Explosión de transformación: columna de luz, anillos expansivos y chispas ascendentes. */
    private static void burst(VertexConsumer out, Matrix4f m, Vec3 feet, float age, int color) {
        float k = Math.min(1f, age / 30f);
        int alpha = (int) (200 * (1 - k));
        cone(out, m, feet, feet.add(0, 14, 0), 1.3 * (1 - k) + 0.2, 0.2, color, alpha);
        for (int ring = 0; ring < 3; ring++) {
            double r = Math.max(0, k * 6 - ring);
            cone(out, m, feet.add(0, 0.05 + ring * 0.5, 0), feet.add(0, 0.3 + ring * 0.5, 0), r, r + 0.15, color, alpha);
        }
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            Vec3 at = feet.add(Math.cos(a) * (0.5 + k * 2), k * 3 + (i % 3) * 0.4, Math.sin(a) * (0.5 + k * 2));
            cone(out, m, at, at.add(0, 0.5, 0), 0.08, 0, 0xFFFFFF, alpha);
        }
    }

    private static void aura(VertexConsumer out, Matrix4f m, Vec3 feet, float t, int color, float size) {
        for (int i = 0; i < 18; i++) {
            double a = i * Math.PI * 2 / 18 + t * 0.03;
            double phase = (t * 0.07 + i * 0.37) % 1.0;
            Vec3 base = feet.add(Math.cos(a) * 0.65, phase * 0.9, Math.sin(a) * 0.65);
            Vec3 tip = feet.add(Math.cos(a) * 0.25, 1.2 + phase * 1.6 * size, Math.sin(a) * 0.25);
            cone(out, m, base, tip, 0.17 * size * (1 - phase * 0.6), 0, color, (int) (110 * (1 - phase)) + 20);
        }
    }

    private static void hair(VertexConsumer out, Matrix4f m, Vec3 head, float yaw, int style, int color) {
        double y = Math.toRadians(yaw);
        Vec3 forward = new Vec3(-Math.sin(y), 0, Math.cos(y));
        Vec3 side = new Vec3(forward.z, 0, -forward.x);
        for (int i = -3; i <= 3; i++) {
            for (int row = 0; row < 3; row++) {
                if (style == 3 && Math.abs(i) > 0) continue;
                Vec3 base = head.add(side.scale(i * 0.075)).add(forward.scale(0.14 - row * 0.14));
                Vec3 tip = style == 2
                        ? base.add(forward.scale(-0.2 - row * 0.1)).add(side.scale(i * 0.02)).add(0, row == 0 ? 0.1 : -0.6, 0)
                        : base.add(side.scale(i * 0.07)).add(forward.scale(-0.05 - row * 0.1))
                                .add(0, (style == 3 ? 0.4 : 0.42) - Math.abs(i) * 0.06, 0);
                int shade = (i + row) % 2 == 0 ? color : (color >> 1 & 0x7F7F7F) + (color >> 2 & 0x3F3F3F);
                cone(out, m, base, tip, 0.075, 0, shade, 255);
            }
        }
    }

    private static void bolts(VertexConsumer out, Matrix4f m, Vec3 feet, int tick) {
        java.util.Random random = new java.util.Random(tick / 3 * 31L);
        for (int bolt = 0; bolt < 3; bolt++) {
            double a = random.nextDouble() * Math.PI * 2;
            Vec3 point = feet.add(Math.cos(a) * 0.55, random.nextDouble() * 1.4, Math.sin(a) * 0.55);
            for (int s = 0; s < 4; s++) {
                Vec3 next = point.add((random.nextDouble() - 0.5) * 0.4, 0.15, (random.nextDouble() - 0.5) * 0.4);
                cone(out, m, point, next, 0.012, 0.012, 0xC0E8FF, 220);
                point = next;
            }
        }
    }

    private static void sphere(VertexConsumer out, Matrix4f m, Vec3 c, double r, int color, int alpha) {
        int rings = 8;
        for (int i = 0; i < rings; i++) {
            double a = -Math.PI / 2 + Math.PI * i / rings, b = -Math.PI / 2 + Math.PI * (i + 1) / rings;
            cone(out, m, c.add(0, Math.sin(a) * r, 0), c.add(0, Math.sin(b) * r, 0),
                    Math.cos(a) * r, Math.cos(b) * r, color, alpha);
        }
    }

    /** Tronco de cono entre dos puntos, visible por ambas caras. */
    private static void cone(VertexConsumer out, Matrix4f m, Vec3 from, Vec3 to,
                             double r1, double r2, int color, int alpha) {
        Vec3 dir = to.subtract(from).normalize();
        Vec3 u = dir.cross(Math.abs(dir.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 v = dir.cross(u);
        int sides = 10;
        for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2 * i / sides, b = Math.PI * 2 * (i + 1) / sides;
            Vec3 da = u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
            Vec3 db = u.scale(Math.cos(b)).add(v.scale(Math.sin(b)));
            Vec3[] q = {from.add(da.scale(r1)), from.add(db.scale(r1)), to.add(db.scale(r2)), to.add(da.scale(r2))};
            for (int k = 0; k < 4; k++) vertex(out, m, q[k], color, alpha);
            for (int k = 3; k >= 0; k--) vertex(out, m, q[k], color, alpha);
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f m, Vec3 p, int color, int alpha) {
        out.addVertex(m, (float) p.x, (float) p.y, (float) p.z)
                .setColor(color >> 16 & 255, color >> 8 & 255, color & 255, alpha);
    }
}
