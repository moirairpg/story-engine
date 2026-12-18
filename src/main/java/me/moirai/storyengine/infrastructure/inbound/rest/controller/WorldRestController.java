package me.moirai.storyengine.infrastructure.inbound.rest.controller;

import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import me.moirai.storyengine.common.cqs.command.CommandRunner;
import me.moirai.storyengine.common.cqs.query.QueryRunner;
import me.moirai.storyengine.common.dto.PaginatedResult;
import me.moirai.storyengine.common.enums.SearchView;
import me.moirai.storyengine.common.enums.SortDirection;
import me.moirai.storyengine.common.web.SecurityContextAware;
import me.moirai.storyengine.common.dto.PermissionDto;
import me.moirai.storyengine.core.port.inbound.ImageResult;
import me.moirai.storyengine.core.port.inbound.world.CreateWorld;
import me.moirai.storyengine.core.port.inbound.world.DeleteWorld;
import me.moirai.storyengine.core.port.inbound.AssetMember;
import me.moirai.storyengine.core.port.inbound.AssetMemberInput;
import me.moirai.storyengine.core.port.inbound.UpdateAssetPermissionsResult;
import me.moirai.storyengine.core.port.inbound.world.GetWorldById;
import me.moirai.storyengine.core.port.inbound.world.GetWorldMembers;
import me.moirai.storyengine.core.port.inbound.world.UpdateWorldPermissions;
import me.moirai.storyengine.infrastructure.inbound.rest.request.UpdateAssetPermissionsRequest;
import me.moirai.storyengine.core.port.inbound.world.RemoveWorldImage;
import me.moirai.storyengine.core.port.inbound.world.SearchWorlds;
import me.moirai.storyengine.core.port.inbound.world.UpdateWorld;
import me.moirai.storyengine.core.port.inbound.world.UploadWorldImage;
import me.moirai.storyengine.core.port.inbound.world.WorldDetails;
import me.moirai.storyengine.core.port.inbound.world.WorldSortField;
import me.moirai.storyengine.core.port.inbound.world.WorldSummary;
import me.moirai.storyengine.infrastructure.inbound.rest.request.CreateWorldRequest;
import me.moirai.storyengine.infrastructure.inbound.rest.request.UpdateWorldRequest;
import me.moirai.storyengine.infrastructure.inbound.rest.request.UploadImageRequest;

@RestController
@RequestMapping("/worlds")
@Tag(name = "Worlds", description = "Endpoints for managing MoirAI Worlds")
public class WorldRestController extends SecurityContextAware {

    private final QueryRunner queryRunner;
    private final CommandRunner commandRunner;

    public WorldRestController(
            QueryRunner queryRunner,
            CommandRunner commandRunner) {

        this.queryRunner = queryRunner;
        this.commandRunner = commandRunner;
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PaginatedResult<WorldSummary> search(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "view", required = true) SearchView view,
            @RequestParam(name = "sorting_field", required = false) WorldSortField sortingField,
            @RequestParam(name = "direction", required = false) SortDirection direction,
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "size", required = false) Integer size) {

        return queryRunner.run(new SearchWorlds(
                name,
                view,
                sortingField,
                direction,
                page,
                size,
                getAuthenticatedUser().id()));
    }

    @GetMapping("/{worldId}")
    @ResponseStatus(code = HttpStatus.OK)
    public WorldDetails getWorldById(@PathVariable(required = true) UUID worldId) {

        var query = new GetWorldById(worldId, authenticatedUserId());
        return queryRunner.run(query);
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public WorldDetails createWorld(@Valid @RequestBody CreateWorldRequest request) {

        var permissions = emptyIfNull(request.permissions()).stream()
                .map(p -> new PermissionDto(p.userId(), p.level()))
                .collect(Collectors.toSet());

        var command = new CreateWorld(
                request.name(),
                request.description(),
                request.adventureStart(),
                request.narratorName(),
                request.narratorPersonality(),
                request.visibility(),
                request.uiImagePositionX(),
                request.uiImagePositionY(),
                emptyIfNull(request.lorebook()).stream()
                        .map(entry -> new CreateWorld.LorebookEntry(
                                entry.name(),
                                entry.description()))
                        .toList(),
                permissions);

        return commandRunner.run(command);
    }

    @PutMapping("/{worldId}")
    @ResponseStatus(code = HttpStatus.OK)
    public WorldDetails updateWorld(@PathVariable(required = true) UUID worldId,
            @Valid @RequestBody UpdateWorldRequest request) {

        var lorebookEntriesToAdd = emptyIfNull(request.lorebookEntriesToAdd()).stream()
                .map(e -> new UpdateWorld.LorebookEntryToAdd(e.name(), e.description()))
                .toList();

        var lorebookEntriesToUpdate = emptyIfNull(request.lorebookEntriesToUpdate()).stream()
                .map(e -> new UpdateWorld.LorebookEntryToUpdate(e.id(), e.name(), e.description()))
                .toList();

        var command = new UpdateWorld(
                worldId,
                request.name(),
                request.description(),
                request.adventureStart(),
                request.narratorName(),
                request.narratorPersonality(),
                request.uiImagePositionX(),
                request.uiImagePositionY(),
                lorebookEntriesToAdd,
                lorebookEntriesToUpdate,
                emptyIfNull(request.lorebookEntriesToDelete()).stream().toList(),
                authenticatedUserId());

        return commandRunner.run(command);
    }

    @DeleteMapping("/{worldId}")
    @ResponseStatus(code = HttpStatus.OK)
    public void deleteWorld(@PathVariable(required = true) UUID worldId) {

        var command = new DeleteWorld(worldId);
        commandRunner.run(command);
    }

    @GetMapping("/{worldId}/permissions")
    @ResponseStatus(code = HttpStatus.OK)
    public List<AssetMember> getWorldMembers(@PathVariable(required = true) UUID worldId) {

        return queryRunner.run(new GetWorldMembers(worldId));
    }

    @PutMapping("/{worldId}/permissions")
    @ResponseStatus(code = HttpStatus.OK)
    public UpdateAssetPermissionsResult updateWorldPermissions(
            @PathVariable(required = true) UUID worldId,
            @Valid @RequestBody UpdateAssetPermissionsRequest request) {

        var members = request.members().stream()
                .map(member -> new AssetMemberInput(member.username(), member.level()))
                .toList();

        return commandRunner.run(new UpdateWorldPermissions(worldId, request.visibility(), members));
    }

    @PutMapping(value = "/{worldId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public ImageResult uploadWorldImage(
            @PathVariable UUID worldId,
            @Valid @ModelAttribute UploadImageRequest request) throws IOException {

        var command = new UploadWorldImage(
                worldId,
                request.file().getBytes(),
                request.file().getContentType(),
                extractExtension(request.file().getOriginalFilename()));

        return commandRunner.run(command);
    }

    @DeleteMapping("/{worldId}/image")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeWorldImage(@PathVariable UUID worldId) {
        commandRunner.run(new RemoveWorldImage(worldId));
    }

    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "png";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}
