package me.moirai.storyengine.core.application.command.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;

import me.moirai.storyengine.common.annotation.Authorize;
import me.moirai.storyengine.common.annotation.CommandHandler;
import me.moirai.storyengine.common.cqs.command.AbstractCommandHandler;
import me.moirai.storyengine.common.domain.Permission;
import me.moirai.storyengine.common.exception.NotFoundException;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.core.domain.userdetails.User;
import me.moirai.storyengine.core.port.inbound.AssetMember;
import me.moirai.storyengine.core.port.inbound.AssetMemberInput;
import me.moirai.storyengine.core.port.inbound.UpdateAssetPermissionsResult;
import me.moirai.storyengine.core.port.inbound.world.UpdateWorldPermissions;
import me.moirai.storyengine.core.port.outbound.userdetails.UserRepository;
import me.moirai.storyengine.core.port.outbound.world.WorldRepository;

@CommandHandler
@Authorize(operation = AuthorizationOperation.MANAGE_WORLD_PERMISSIONS, fields = "#request.worldId")
public class UpdateWorldPermissionsHandler
        extends AbstractCommandHandler<UpdateWorldPermissions, UpdateAssetPermissionsResult> {

    private static final String WORLD_NOT_FOUND = "World to be shared was not found";

    private final WorldRepository repository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UpdateWorldPermissionsHandler(
            WorldRepository repository,
            UserRepository userRepository,
            ApplicationEventPublisher eventPublisher) {

        this.repository = repository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public UpdateAssetPermissionsResult execute(UpdateWorldPermissions command) {

        var world = repository.findByPublicId(command.worldId())
                .orElseThrow(() -> new NotFoundException(WORLD_NOT_FOUND));

        var usernames = command.members().stream()
                .map(AssetMemberInput::username)
                .toList();

        var usersByUsername = userRepository.findAllByUsernameIn(usernames).stream()
                .collect(Collectors.toMap(user -> user.getUsername().toLowerCase(Locale.ROOT), Function.identity()));

        var newPermissions = new HashSet<Permission>();
        var notFound = new ArrayList<String>();
        var deactivated = new ArrayList<String>();

        for (var member : command.members()) {

            var user = usersByUsername.get(member.username().toLowerCase(Locale.ROOT));

            if (user == null) {
                notFound.add(member.username());
                continue;
            }

            if (!user.isActive() && !world.canRead(user.getId())) {
                deactivated.add(user.getUsername());
                continue;
            }

            newPermissions.add(new Permission(user.getId(), member.level()));
        }

        world.updateVisibility(command.visibility());
        world.updatePermissions(newPermissions);

        var savedWorld = repository.save(world);

        world.drainEvents().forEach(eventPublisher::publishEvent);

        var savedPermissions = savedWorld.getPermissions();

        var userIds = savedPermissions.stream()
                .map(Permission::userId)
                .toList();

        var usersById = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        var members = savedPermissions.stream()
                .map(permission -> {
                    var user = usersById.get(permission.userId());

                    return new AssetMember(
                            user.getPublicId(),
                            user.getUsername(),
                            user.getDisplayName(),
                            permission.level(),
                            user.isActive());
                })
                .toList();

        return new UpdateAssetPermissionsResult(members, notFound, deactivated);
    }
}
