package me.moirai.storyengine.core.port.inbound;

import java.util.List;

import me.moirai.storyengine.common.util.Functions;

public record UpdateAssetPermissionsResult(
        List<AssetMember> members,
        List<String> notFound,
        List<String> deactivated) {

    public UpdateAssetPermissionsResult {
        members = Functions.mapOrDefault(members, List.of(), List::copyOf);
        notFound = Functions.mapOrDefault(notFound, List.of(), List::copyOf);
        deactivated = Functions.mapOrDefault(deactivated, List.of(), List::copyOf);
    }
}
