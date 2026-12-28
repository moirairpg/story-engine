package me.moirai.storyengine.core.application.query.adventure;

import java.util.List;

import es.thalesalv.commons.authorization.annotation.Authorize;
import es.thalesalv.commons.cqs.annotation.QueryHandler;
import es.thalesalv.commons.cqs.query.AbstractQueryHandler;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.core.port.inbound.AssetMember;
import me.moirai.storyengine.core.port.inbound.adventure.GetAdventureMembers;
import me.moirai.storyengine.core.port.outbound.adventure.AdventurePermissionReader;

@QueryHandler
@Authorize(operation = AuthorizationOperation.MANAGE_ADVENTURE_PERMISSIONS, fields = "#request.adventureId")
public class GetAdventureMembersHandler extends AbstractQueryHandler<GetAdventureMembers, List<AssetMember>> {

    private final AdventurePermissionReader reader;

    public GetAdventureMembersHandler(AdventurePermissionReader reader) {
        this.reader = reader;
    }

    @Override
    public List<AssetMember> execute(GetAdventureMembers query) {

        return reader.getAllByAdventurePublicId(query.adventureId());
    }
}
