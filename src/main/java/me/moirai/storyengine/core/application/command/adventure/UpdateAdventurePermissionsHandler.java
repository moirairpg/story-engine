package me.moirai.storyengine.core.application.command.adventure;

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
import me.moirai.storyengine.core.port.inbound.adventure.UpdateAdventurePermissions;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureRepository;
import me.moirai.storyengine.core.port.outbound.userdetails.UserRepository;

@CommandHandler
@Authorize(operation = AuthorizationOperation.MANAGE_ADVENTURE_PERMISSIONS, fields = "#request.adventureId")
public class UpdateAdventurePermissionsHandler
        extends AbstractCommandHandler<UpdateAdventurePermissions, UpdateAssetPermissionsResult> {

    private static final String ADVENTURE_NOT_FOUND = "Adventure to be shared was not found";

    private final AdventureRepository repository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UpdateAdventurePermissionsHandler(
            AdventureRepository repository,
            UserRepository userRepository,
            ApplicationEventPublisher eventPublisher) {

        this.repository = repository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public UpdateAssetPermissionsResult execute(UpdateAdventurePermissions command) {

        var adventure = repository.findByPublicId(command.adventureId())
                .orElseThrow(() -> new NotFoundException(ADVENTURE_NOT_FOUND));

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

            if (!user.isActive() && !adventure.canRead(user.getId())) {
                deactivated.add(user.getUsername());
                continue;
            }

            newPermissions.add(new Permission(user.getId(), member.level()));
        }

        adventure.updateVisibility(command.visibility());
        adventure.updatePermissions(newPermissions);

        var savedAdventure = repository.save(adventure);

        adventure.drainEvents().forEach(eventPublisher::publishEvent);

        var savedPermissions = savedAdventure.getPermissions();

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
