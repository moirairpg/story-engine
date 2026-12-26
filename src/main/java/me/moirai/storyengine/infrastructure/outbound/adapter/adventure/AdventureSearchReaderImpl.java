package me.moirai.storyengine.infrastructure.outbound.adapter.adventure;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import es.thalesalv.commons.core.util.Functions;
import me.moirai.storyengine.common.dbutil.Filter;
import me.moirai.storyengine.common.dbutil.Filters;
import me.moirai.storyengine.common.dbutil.PaginatedQuery;
import me.moirai.storyengine.common.dto.PaginatedResult;
import me.moirai.storyengine.common.enums.SearchView;
import me.moirai.storyengine.core.port.inbound.adventure.AdventureSortField;
import me.moirai.storyengine.core.port.inbound.adventure.SearchAdventures;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureSearchReader;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureSearchRow;

@Repository
public class AdventureSearchReaderImpl implements AdventureSearchReader {

    //@formatter:off
    private static final String SELECT_SQL = """
            SELECT  a.public_id,
                    a.name,
                    a.description,
                    w.name          AS world_name,
                    a.narrator_name AS narrator_name,
                    a.visibility,
                    a.creation_date,
                    a.image_key,
                    a.ui_image_position_x,
                    a.ui_image_position_y,
                    ap_me.permission AS user_permission
               FROM adventure a
               LEFT JOIN world   w ON a.world_id   = w.public_id
               LEFT JOIN adventure_permissions ap_me ON ap_me.adventure_id = a.id AND ap_me.user_id = :requesterId
            """;
    //@formatter:on

    private final JdbcClient jdbcClient;

    public AdventureSearchReaderImpl(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public PaginatedResult<AdventureSearchRow> search(SearchAdventures query) {

        var pq = PaginatedQuery.builder()
                .select(SELECT_SQL)
                .filter(Optional.of(resolveView(query.view(), query.requesterId())))
                .filter(Filters.containsIgnoreCase("a.name", "name", query.name()))
                .filter(Filters.containsIgnoreCase("w.name", "worldName", query.worldName()))
                .filter(Filters.equals("a.ai_model", "model", query.model()))
                .filter(Filters.equals("a.moderation", "moderation", query.moderation()))
                .sortBy(resolveSortingField(query.sortingField()), query.direction())
                .page(query.page(), query.size())
                .build();

        var params = pq.parameters();
        params.put("requesterId", query.requesterId());

        var countParams = pq.countParameters();
        countParams.put("requesterId", query.requesterId());

        var data = jdbcClient.sql(pq.sql())
                .params(params)
                .query(toAdventureSearchRow())
                .list();

        var totalItems = jdbcClient.sql(pq.countSql())
                .params(countParams)
                .query(Long.class)
                .single();

        return PaginatedResult.of(data, totalItems, pq.page(), pq.size());
    }

    private Filter resolveView(SearchView view, Long requesterId) {
        return switch (view) {
            case MY_STUFF -> new Filter(
                    "EXISTS (SELECT 1 FROM adventure_permissions ap WHERE ap.adventure_id = a.id AND ap.user_id = :requesterId)",
                    "requesterId", requesterId);
            case SHARED_WITH_ME -> new Filter(
                    "NOT EXISTS (SELECT 1 FROM adventure_permissions ap WHERE ap.adventure_id = a.id AND ap.user_id = :requesterId AND ap.permission = 'OWNER') AND EXISTS (SELECT 1 FROM adventure_permissions ap WHERE ap.adventure_id = a.id AND ap.user_id = :requesterId)",
                    "requesterId", requesterId);
            case EXPLORE -> new Filter(
                    "a.visibility = 'PUBLIC' OR EXISTS (SELECT 1 FROM adventure_permissions ap WHERE ap.adventure_id = a.id AND ap.user_id = :requesterId)",
                    "requesterId", requesterId);
        };
    }

    private String resolveSortingField(AdventureSortField field) {
        return switch (field) {
            case NAME -> "a.name";
            case MODEL -> "a.ai_model";
            case MODERATION -> "a.moderation";
            case LAST_UPDATE_DATE -> "a.last_update_date";
            case CREATION_DATE -> "a.creation_date";
            case null, default -> "a.creation_date";
        };
    }

    private RowMapper<AdventureSearchRow> toAdventureSearchRow() {
        return (rs, _) -> new AdventureSearchRow(
                UUID.fromString(rs.getString("public_id")),
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("world_name"),
                rs.getString("narrator_name"),
                rs.getString("visibility"),
                rs.getTimestamp("creation_date").toInstant(),
                rs.getString("image_key"),
                rs.getString("user_permission"),
                Functions.mapOrNull(rs.getBigDecimal("ui_image_position_x"), BigDecimal::doubleValue),
                Functions.mapOrNull(rs.getBigDecimal("ui_image_position_y"), BigDecimal::doubleValue));
    }
}
