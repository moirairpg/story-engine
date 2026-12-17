--liquibase formatted sql
--changeset moirai:local_users runOnChange:true
--preconditions onFail:HALT, onError:HALT

MERGE INTO moirai_user AS existing
USING (VALUES
      ('0b7c1c52-6a0e-4c0b-9a53-1f3f5a1d0001', 'alice', 'Alice Archer', 'PLAYER', 'Never misses a shot, or a chance to mention it.'),
      ('0b7c1c52-6a0e-4c0b-9a53-1f3f5a1d0002', 'bob', 'Bob Baker', 'PLAYER', 'Here for the side quests and the tavern food.'),
      ('0b7c1c52-6a0e-4c0b-9a53-1f3f5a1d0003', 'carol', 'Carol Carter', 'ADMIN', 'Keeps the realm in order.')
) AS local_user (discord_id, username, display_name, role, bio)
   ON existing.discord_id = local_user.discord_id
   OR LOWER(existing.username) = local_user.username
 WHEN MATCHED THEN
      UPDATE SET discord_id = local_user.discord_id,
                 role = local_user.role,
                 is_active = TRUE,
                 last_update_date = now(),
                 version = existing.version + 1
 WHEN NOT MATCHED THEN
      INSERT (public_id, discord_id, username, display_name, role, bio, creation_date, last_update_date)
      VALUES (uuidv7(), local_user.discord_id, local_user.username, local_user.display_name, local_user.role, local_user.bio, now(), now());

--rollback not required
