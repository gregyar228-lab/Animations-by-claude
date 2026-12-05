package com.animmod.client;

import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** The list of animations. The order is the id (and the order in the menu). */
public class Emotes {
    public record Emote(String id, Consumer<EmoteCtx> apply) {
    }

    public static final List<Emote> ALL = new ArrayList<>();

    public static Emote get(int id) {
        return id >= 0 && id < ALL.size() ? ALL.get(id) : null;
    }

    private static void add(String id, Consumer<EmoteCtx> apply) {
        ALL.add(new Emote(id, apply));
    }

    private static float sm(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    static {
        add("wave", c -> {
            float t = c.t;
            c.armR(0.0F, 0.0F, 2.75F + Mth.sin(t * 0.7F) * 0.35F);
            c.armL(0.0F, 0.0F, -0.12F);
            c.headRot(c.head.xRot, c.head.yRot, Mth.sin(t * 0.1F) * 0.08F);
        });
        add("clap", c -> {
            float t = c.t;
            float a = 0.45F + 0.35F * Mth.sin(t * 1.1F);
            c.armR(-1.35F, -a, 0.0F);
            c.armL(-1.35F, a, 0.0F);
            c.dy = Math.abs(Mth.sin(t * 0.55F)) * 0.03F;
        });
        add("dance", c -> {
            float t = c.t;
            float s = Mth.sin(t * 0.3F);
            c.dy = Math.abs(s) * 0.08F;
            c.roll = s * 8.0F;
            c.yaw = Mth.sin(t * 0.15F) * 25.0F;
            c.armR(0.0F, 0.0F, 1.2F + 0.9F * s);
            c.armL(0.0F, 0.0F, -(1.2F - 0.9F * s));
            c.legR(s * 0.5F, 0.0F, 0.15F);
            c.legL(-s * 0.5F, 0.0F, -0.15F);
        });
        add("disco", c -> {
            float t = c.t;
            boolean right = Mth.sin(t * 0.1F) > 0.0F;
            float pump = Mth.sin(t * 0.6F) * 0.15F;
            if (right) {
                c.armR(-0.2F, 0.0F, 2.35F + pump);
                c.armL(0.0F, 0.0F, -0.35F);
            } else {
                c.armL(-0.2F, 0.0F, -2.35F - pump);
                c.armR(0.0F, 0.0F, 0.35F);
            }
            c.legR(0.0F, 0.0F, 0.25F);
            c.legL(0.0F, 0.0F, -0.25F);
            c.roll = Mth.sin(t * 0.3F) * 6.0F;
            c.dy = -0.04F + Math.abs(Mth.sin(t * 0.3F)) * 0.05F;
        });
        add("spin", c -> {
            c.yaw = c.t * 20.0F;
            c.armR(0.0F, 0.0F, 1.5F);
            c.armL(0.0F, 0.0F, -1.5F);
            c.legR(0.0F, 0.0F, 0.05F);
            c.legL(0.0F, 0.0F, -0.05F);
        });
        add("flip", c -> {
            float ph = (c.t % 50.0F) / 50.0F;
            float u = Mth.clamp((ph - 0.15F) / 0.6F, 0.0F, 1.0F);
            float air = Mth.sin(u * (float) Math.PI);
            c.legLevel = 0.0F;
            c.lean = sm(u) * 360.0F;
            c.dy = air * 0.9F - (ph < 0.15F ? Mth.sin(ph / 0.15F * (float) Math.PI) * 0.15F : 0.0F);
            c.armR(-2.6F * air, 0.0F, 0.1F);
            c.armL(-2.6F * air, 0.0F, -0.1F);
            c.legR(-1.1F * air, 0.0F, 0.0F);
            c.legL(-1.1F * air, 0.0F, 0.0F);
        });
        add("jump", c -> {
            float t = c.t;
            float h = Math.abs(Mth.sin(t * 0.35F));
            c.dy = h * 0.55F;
            c.armR(0.0F, 0.0F, 2.6F + 0.2F * Mth.sin(t * 0.7F));
            c.armL(0.0F, 0.0F, -2.6F - 0.2F * Mth.sin(t * 0.7F));
            c.legR(-0.35F * h, 0.0F, 0.1F);
            c.legL(0.25F * h, 0.0F, -0.1F);
        });
        add("cheer", c -> {
            float t = c.t;
            float z = 2.5F + 0.3F * Mth.sin(t * 0.6F);
            c.armR(0.0F, 0.0F, z);
            c.armL(0.0F, 0.0F, -z);
            c.dy = Math.abs(Mth.sin(t * 0.3F)) * 0.15F;
            c.headRot(-0.3F, 0.0F, 0.0F);
        });
        add("shrug", c -> {
            float k = Mth.clamp(Mth.sin(c.t * 0.15F) * 1.4F, 0.0F, 1.0F);
            c.armR(-0.3F * k, 0.0F, 0.5F + 0.5F * k);
            c.armL(-0.3F * k, 0.0F, -0.5F - 0.5F * k);
            c.headRot(c.head.xRot, c.head.yRot, 0.15F * k);
        });
        add("facepalm", c -> {
            float t = c.t;
            c.armR(-2.35F, -0.6F, 0.0F);
            c.armL(0.0F, 0.0F, -0.1F);
            c.headRot(0.4F, Mth.sin(t * 0.3F) * 0.05F, 0.0F);
            c.lean = 8.0F;
            c.legLevel = 1.0F;
        });
        add("think", c -> {
            float t = c.t;
            c.armR(-1.7F, -0.9F, 0.0F);
            c.armL(-0.9F, 0.8F, 0.0F);
            c.headRot(0.1F, Mth.sin(t * 0.05F) * 0.25F, 0.08F);
        });
        add("point", c -> {
            c.armR(-1.55F + 0.05F * Mth.sin(c.t * 0.4F), -0.1F, 0.0F);
            c.armL(0.0F, 0.0F, -0.1F);
        });
        add("run", c -> {
            float t = c.t;
            float s = Mth.sin(t * 0.7F);
            c.lean = 12.0F;
            c.dy = Math.abs(s) * 0.06F;
            c.legR(s * 1.0F, 0.0F, 0.0F);
            c.legL(-s * 1.0F, 0.0F, 0.0F);
            c.armR(-s * 1.0F, 0.0F, 0.05F);
            c.armL(s * 1.0F, 0.0F, -0.05F);
        });
        add("headbang", c -> {
            float t = c.t;
            float s = Mth.sin(t * 0.8F);
            c.headRot(0.6F * s + 0.2F, 0.0F, 0.0F);
            c.lean = 8.0F + 8.0F * s;
            c.armR(-0.6F + 0.6F * s, -0.4F, 0.0F);
            c.armL(-0.6F - 0.6F * s, 0.4F, 0.0F);
            c.legR(0.0F, 0.0F, 0.25F);
            c.legL(0.0F, 0.0F, -0.25F);
            c.dy = -0.05F;
        });
        add("guitar", c -> {
            float t = c.t;
            c.lean = -8.0F;
            c.armL(-1.2F, 0.35F, 0.0F);
            c.armR(-0.9F + 0.35F * Mth.sin(t * 1.2F), -0.9F, 0.0F);
            c.legR(0.0F, 0.0F, 0.3F);
            c.legL(0.0F, 0.0F, -0.3F);
            c.headRot(0.2F + 0.1F * Mth.sin(t * 0.4F), 0.0F, 0.0F);
            c.dy = -0.05F;
        });
        add("zombie", c -> {
            float t = c.t;
            c.armR(-1.57F, 0.1F * Mth.sin(t * 0.2F), 0.0F);
            c.armL(-1.57F, 0.1F * Mth.sin(t * 0.2F + 1.0F), 0.0F);
            c.legR(Mth.sin(t * 0.25F) * 0.35F, 0.0F, 0.0F);
            c.legL(-Mth.sin(t * 0.25F) * 0.35F, 0.0F, 0.0F);
            c.headRot(0.35F, 0.0F, 0.0F);
            c.roll = Mth.sin(t * 0.12F) * 4.0F;
            c.lean = 6.0F;
        });
        add("robot", c -> {
            int step = ((int) (c.t / 12.0F)) % 4;
            switch (step) {
                case 0 -> {
                    c.armR(0.0F, 0.0F, 1.57F);
                    c.armL(0.0F, 0.0F, -1.57F);
                }
                case 1 -> {
                    c.armR(-1.57F, 0.0F, 0.0F);
                    c.armL(-1.57F, 0.0F, 0.0F);
                }
                case 2 -> {
                    c.armR(0.0F, 0.0F, 2.9F);
                    c.armL(0.0F, 0.0F, -0.1F);
                }
                default -> {
                    c.armR(-1.57F, -0.8F, 0.0F);
                    c.armL(0.0F, 0.0F, -1.57F);
                }
            }
            c.headRot(0.0F, step % 2 == 0 ? 0.5F : -0.5F, 0.0F);
            c.yaw = step % 2 == 0 ? 15.0F : -15.0F;
        });
        add("swim", c -> {
            float t = c.t;
            c.lean = 80.0F;
            c.legLevel = 0.0F;
            c.headLevel = 0.9F;
            c.roll = Mth.sin(t * 0.15F) * 8.0F;
            c.armR(t * 0.3F, 0.0F, 0.1F);
            c.armL(t * 0.3F + (float) Math.PI, 0.0F, -0.1F);
            c.legR(Mth.sin(t * 0.9F) * 0.4F, 0.0F, 0.0F);
            c.legL(-Mth.sin(t * 0.9F) * 0.4F, 0.0F, 0.0F);
        });
        add("pushups", c -> {
            float t = c.t;
            c.lean = 60.0F + 6.0F * Mth.sin(t * 0.2F);
            c.legLevel = 0.0F;
            c.armsLevel = true;
            c.headLevel = 0.7F;
            c.dy = -0.36F - 0.05F * Mth.sin(t * 0.2F);
            c.armR(0.0F, 0.0F, 0.15F);
            c.armL(0.0F, 0.0F, -0.15F);
        });
        add("superman", c -> {
            float t = c.t;
            c.lean = 88.0F;
            c.legLevel = 0.0F;
            c.headLevel = 0.9F;
            c.dy = 0.35F + 0.08F * Mth.sin(t * 0.1F);
            c.roll = Mth.sin(t * 0.08F) * 5.0F;
            c.armR(-3.0F, 0.0F, 0.1F);
            c.armL(-3.0F, 0.0F, -0.1F);
        });
        add("stretch", c -> {
            float t = c.t;
            c.lean = -(10.0F + 6.0F * Mth.sin(t * 0.1F));
            c.armR(0.0F, 0.0F, 2.9F);
            c.armL(0.0F, 0.0F, -2.9F);
            c.headRot(-0.3F, 0.0F, 0.0F);
            c.legR(0.0F, 0.0F, 0.12F);
            c.legL(0.0F, 0.0F, -0.12F);
        });
        add("dab", c -> {
            float k = 0.85F + 0.15F * Mth.sin(c.t * 0.3F);
            c.armL(-1.7F, 1.1F, 0.0F);
            c.armR(-0.5F, 0.0F, 2.45F * k);
            c.headRot(0.5F, 0.5F, 0.0F);
            c.legR(0.0F, 0.0F, 0.12F);
            c.legL(0.0F, 0.0F, -0.12F);
        });
        add("squats", c -> {
            float u = (1.0F - Mth.cos(c.t * 0.18F)) * 0.5F;
            float a = 1.1F * u;
            c.dy = -0.75F * (1.0F - Mth.cos(a));
            c.legR(-a, 0.0F, 0.12F * u);
            c.legL(-a, 0.0F, -0.12F * u);
            c.armR(-1.4F * u, 0.0F, 0.05F);
            c.armL(-1.4F * u, 0.0F, -0.05F);
        });
        add("sit", c -> {
            float t = c.t;
            c.dy = -0.75F * (1.0F - Mth.cos(1.5F)) + Mth.sin(t * 0.07F) * 0.005F;
            c.legR(-1.5F, 0.1F, 0.05F);
            c.legL(-1.5F, -0.1F, -0.05F);
            c.armR(-0.35F, 0.0F, 0.1F);
            c.armL(-0.35F, 0.0F, -0.1F);
        });
        add("lie", c -> {
            float t = c.t;
            c.lean = -90.0F;
            c.legLevel = 0.0F;
            c.dy = -0.625F + Mth.sin(t * 0.07F) * 0.006F;
            c.armR(0.0F, 0.0F, 0.2F);
            c.armL(0.0F, 0.0F, -0.2F);
            c.legR(0.0F, 0.0F, 0.06F);
            c.legL(0.0F, 0.0F, -0.06F);
        });
        add("bow", c -> {
            float ph = c.t % 70.0F;
            float k = ph < 12.0F ? sm(ph / 12.0F) : ph < 45.0F ? 1.0F : ph < 60.0F ? 1.0F - sm((ph - 45.0F) / 15.0F) : 0.0F;
            c.lean = 50.0F * k;
            c.armR(-0.5F * k, -0.4F * k, 0.0F);
            c.armL(-0.5F * k, 0.4F * k, 0.0F);
        });
        add("meditate", c -> {
            float t = c.t;
            c.dy = -0.55F + 0.1F * Mth.sin(t * 0.06F);
            c.legR(-1.45F, 0.55F, 0.45F);
            c.legL(-1.45F, -0.55F, -0.45F);
            c.armR(-0.6F, -0.1F, 0.5F);
            c.armL(-0.6F, 0.1F, -0.5F);
            c.headRot(0.1F, Mth.sin(t * 0.04F) * 0.1F, 0.0F);
        });
    }
}
