package me.moirai.storyengine.common.domain;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import es.thalesalv.commons.core.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import me.moirai.storyengine.common.enums.PermissionLevel;
import me.moirai.storyengine.common.enums.Visibility;

@MappedSuperclass
public abstract class ShareableAsset extends Asset {

    private static final String OWNER_CANNOT_BE_OVERWRITTEN = "Owner permission cannot be overwritten";

    protected abstract List<Permission> permissions();

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility")
    private Visibility visibility;

    protected ShareableAsset(Visibility visibility) {
        super();
        this.visibility = visibility;
    }

    protected ShareableAsset() {
        super();
    }

    public boolean isOwner(Long userId) {
        return permissions().stream()
                .anyMatch(p -> p.userId().equals(userId) && p.level() == PermissionLevel.OWNER);
    }

    public void grant(Permission permission) {
        if (permissions().stream()
                .anyMatch(p -> p.userId().equals(permission.userId()) && p.level() == PermissionLevel.OWNER)) {
            throw new BusinessException(OWNER_CANNOT_BE_OVERWRITTEN);
        }

        permissions().removeIf(p -> p.userId().equals(permission.userId()));
        permissions().add(permission);
    }

    public void revoke(Long userId) {
        if (permissions().stream().anyMatch(p -> p.userId().equals(userId) && p.level() == PermissionLevel.OWNER)) {
            throw new BusinessException("Owner permission cannot be revoked");
        }

        permissions().removeIf(p -> p.userId().equals(userId));
    }

    public void updatePermissions(Set<Permission> newPermissions) {
        var owner = permissions().stream()
                .filter(p -> p.level() == PermissionLevel.OWNER)
                .findFirst()
                .orElseThrow();

        if (newPermissions.stream().anyMatch(p -> p.userId().equals(owner.userId()))) {
            throw new BusinessException(OWNER_CANNOT_BE_OVERWRITTEN);
        }

        permissions().clear();
        permissions().add(owner);

        collapseToWeakestLevel(newPermissions).stream()
                .filter(p -> p.level() != PermissionLevel.OWNER)
                .forEach(permissions()::add);
    }

    protected static Set<Permission> collapseToWeakestLevel(Set<Permission> permissions) {
        return Set.copyOf(permissions.stream()
                .collect(Collectors.toMap(
                        Permission::userId,
                        Function.identity(),
                        (first, second) -> new Permission(first.userId(), first.level().weakest(second.level()))))
                .values());
    }

    public boolean canWrite(Long userId) {
        return permissions().stream()
                .anyMatch(p -> p.userId().equals(userId)
                        && (p.level() == PermissionLevel.WRITE || p.level() == PermissionLevel.OWNER));
    }

    public boolean canRead(Long userId) {
        return permissions().stream()
                .anyMatch(p -> p.userId().equals(userId)
                        && (p.level() == PermissionLevel.READ || p.level() == PermissionLevel.WRITE
                                || p.level() == PermissionLevel.OWNER));
    }

    public List<Permission> getPermissions() {
        return Collections.unmodifiableList(permissions());
    }

    public boolean isPublic() {
        return visibility.equals(Visibility.PUBLIC);
    }

    public void updateVisibility(Visibility visibility) {
        this.visibility = Optional.ofNullable(visibility)
                .orElse(Visibility.PRIVATE);
    }

    public Visibility getVisibility() {
        return visibility;
    }
}
