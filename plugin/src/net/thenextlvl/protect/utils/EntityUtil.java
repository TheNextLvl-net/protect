package net.thenextlvl.protect.utils;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class EntityUtil {
    private EntityUtil() {
    }

    /**
     * Returns who is responsible for an attack, which is the shooter for projectiles.
     * <p>
     * Projectiles that hit their own shooter are responsible themselves, so that they do not count as an attack between
     * players.
     */
    public static Entity getAttacker(final Entity attacker, final Entity victim) {
        return attacker instanceof final Projectile projectile
                && projectile.getShooter() instanceof final Entity shooter
                && !shooter.equals(victim) ? shooter : attacker;
    }
}
