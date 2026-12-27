package net.thenextlvl.protect.service;

import net.thenextlvl.service.protection.Area;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@NullMarked
record ServiceArea(net.thenextlvl.protect.area.Area area) implements Area {
    @Override
    public String getId() {
        return area.getName();
    }

    @Override
    public Set<UUID> getOwners() {
        return area.getOwner().map(Set::of).orElseGet(Set::of);
    }

    @Override
    public Set<UUID> getMembers() {
        final var owners = getOwners();
        return area.getMembers().stream()
                .filter(Predicate.not(owners::contains))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public <T> Optional<T> unwrap(final Class<T> type) {
        return type.isInstance(area) ? Optional.of(type.cast(area)) : Optional.empty();
    }
}
