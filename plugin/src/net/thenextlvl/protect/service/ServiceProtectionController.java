package net.thenextlvl.protect.service;

import net.thenextlvl.protect.ProtectPlugin;
import net.thenextlvl.protect.area.CraftAreaProvider;
import net.thenextlvl.protect.area.GlobalArea;
import net.thenextlvl.service.protection.Area;
import net.thenextlvl.service.protection.ProtectionController;
import net.thenextlvl.service.protection.feature.Areas;
import net.thenextlvl.service.protection.feature.Movement;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@NullMarked
final class ServiceProtectionController implements ProtectionController, Areas, Movement {
    private final ProtectPlugin plugin;

    ServiceProtectionController(final ProtectPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public Plugin getPlugin() {
        return plugin;
    }

    @Override
    public String getName() {
        return "Protect";
    }

    @Override
    public <T> Optional<T> unwrap(final Class<T> type) {
        return Stream.of(service(), plugin.areaProvider(), plugin.areaService(), plugin.flagRegistry())
                .filter(type::isInstance).map(type::cast).findFirst();
    }

    @Override
    public boolean canPlace(final @Nullable Entity entity, final Location location) {
        return service().canPlace(entity, location);
    }

    @Override
    public boolean canDestroy(final @Nullable Entity entity, final Location location) {
        return service().canDestroy(entity, location);
    }

    @Override
    public boolean canEdit(final @Nullable Entity entity, final Location location) {
        return service().canEdit(entity, location);
    }

    @Override
    public boolean canInteract(final @Nullable Entity entity, final Location location) {
        return service().canInteract(entity, location);
    }

    @Override
    public boolean canInteract(final @Nullable Entity entity, final Entity interacted) {
        return service().canInteract(entity, interacted);
    }

    @Override
    public boolean canInteractPhysical(final @Nullable Entity entity, final Location location) {
        return location.getBlock().getType() == Material.FARMLAND
                ? canTrample(entity, location)
                : service().canInteractPhysical(entity, location);
    }

    @Override
    public boolean canTrample(final @Nullable Entity entity, final Location location) {
        return service().canTrample(entity, location);
    }

    @Override
    public boolean canShear(final @Nullable Entity entity, final Entity sheared) {
        return service().canShear(entity, sheared);
    }

    @Override
    public boolean canAttack(final Entity attacker, final Entity victim) {
        return service().canAttack(attacker, victim);
    }

    @Override
    public boolean canKnockback(final Entity source, final Entity target) {
        return service().canKnockback(source, target);
    }

    /**
     * {@inheritDoc}
     * <p>
     * All areas at the location have to allow it. The global area only counts for entities that are not in its world
     * yet.
     */
    @Override
    public boolean canEnter(final @Nullable Entity entity, final Location location) {
        final var inWorld = entity != null && entity.getWorld().equals(location.getWorld());
        return plugin.areaProvider().getAreas(location)
                .filter(area -> !inWorld || !(area instanceof GlobalArea))
                .allMatch(area -> service().canEnter(entity, area));
    }

    /**
     * {@inheritDoc}
     * <p>
     * All areas at the location have to allow it. The global area does not count, because it is only left by changing
     * the world.
     */
    @Override
    public boolean canLeave(final @Nullable Entity entity, final Location location) {
        return plugin.areaProvider().getAreas(location)
                .filter(area -> !(area instanceof GlobalArea))
                .allMatch(area -> service().canLeave(entity, area));
    }

    @Override
    public List<Area> getAreas(final Location location) {
        return plugin.areaProvider().getAreas(location)
                .filter(area -> !(area instanceof GlobalArea))
                .sorted(CraftAreaProvider.PRIORITY.reversed())
                .<Area>map(ServiceArea::new).toList();
    }

    private ProtectionService service() {
        return plugin.protectionService();
    }
}
