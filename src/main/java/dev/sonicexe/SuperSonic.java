package dev.sonicexe;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Супер-Соник: золотая аура, свечение, таймер и полёт (дважды нажми пробел), пока действует форма. */
public final class SuperSonic {
    private SuperSonic() {}

    private static final Map<UUID, Integer> END = new HashMap<>();     // игрок -> возраст, когда форма закончится

    public static void init() { ServerTickEvents.END_SERVER_TICK.register(SuperSonic::tick); }

    public static boolean active(PlayerEntity p) { return END.containsKey(p.getUuid()); }

    public static void start(ServerPlayerEntity p, int ticks) {
        END.put(p.getUuid(), p.age + ticks);
        p.getAbilities().allowFlying = true;
        p.getAbilities().setFlySpeed(0.11f);
        p.sendAbilitiesUpdate();
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, ticks, 0, false, false));
        p.sendMessage(Text.literal("\u00a7e\u00a7lСУПЕР-СОНИК! \u00a7fДважды нажми пробел, чтобы лететь."), false);
    }

    private static void stop(ServerPlayerEntity p) {
        if (!p.isCreative() && !p.isSpectator() && !TailsFlight.isFlying(p)) { p.getAbilities().allowFlying = false; p.getAbilities().flying = false; }
        if (!TailsFlight.isFlying(p)) p.getAbilities().setFlySpeed(0.05f);
        p.sendAbilitiesUpdate();
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 100, 0, false, false));
        p.sendMessage(Text.literal("\u00a77Сила изумрудов угасла."), true);
    }

    private static void tick(MinecraftServer server) {
        if (END.isEmpty()) return;
        Iterator<Map.Entry<UUID, Integer>> it = END.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> en = it.next();
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(en.getKey());
            if (p == null || !p.isAlive()) { it.remove(); continue; }
            int left = en.getValue() - p.age;
            if (left <= 0) { it.remove(); stop(p); continue; }
            if (p.age % 2 == 0 && p.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1.0, p.getZ(), 3, 0.45, 0.8, 0.45, 0.0);
                sw.spawnParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 0.2, p.getZ(), 1, 0.3, 0.05, 0.3, 0.01);
            }
            if (p.age % 4 == 0) p.sendMessage(Text.literal("\u00a7e\u00a7l\u2726 СУПЕР-СОНИК \u00a7f" + String.format("%.1f", left / 20f) + " с"), true);
        }
    }
}
