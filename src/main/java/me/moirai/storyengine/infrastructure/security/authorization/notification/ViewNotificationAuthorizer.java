package me.moirai.storyengine.infrastructure.security.authorization.notification;

import static me.moirai.storyengine.common.enums.NotificationType.BROADCAST;
import static me.moirai.storyengine.common.enums.Role.ADMIN;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.inbound.notification.NotificationBasicData;
import me.moirai.storyengine.core.port.outbound.notification.NotificationBasicDataReader;

@Component
public class ViewNotificationAuthorizer implements MoiraiOperationAuthorizer {

    private final NotificationBasicDataReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public ViewNotificationAuthorizer(
            NotificationBasicDataReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.VIEW_NOTIFICATION;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var notificationId = context.getFieldAsUuid("notificationId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        return reader.getByPublicId(notificationId)
                .map(basicData -> canView(basicData, principal))
                .orElse(false);
    }

    private boolean canView(NotificationBasicData basicData, MoiraiPrincipal principal) {

        if (principal.role() == ADMIN) {
            return true;
        }

        if (!basicData.targetUsernames().isEmpty()) {
            return basicData.targetUsernames().contains(principal.username());
        }

        return basicData.type() == BROADCAST;
    }
}
