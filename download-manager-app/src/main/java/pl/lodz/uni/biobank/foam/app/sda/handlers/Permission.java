package pl.lodz.uni.biobank.foam.app.sda.handlers;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import org.springframework.context.ApplicationEventPublisher;
import pl.lodz.uni.biobank.foam.app.sda.api.PermissionMessage;

public class Permission implements MessageHandler {
    private MessageHandler nextHandler;
    private final ApplicationEventPublisher eventPublisher;

    public Permission(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void setNext(MessageHandler handler) {
        this.nextHandler = handler;
    }

    @Override
    public void handle(CegaMessageType type, String message) {
        if (CegaMessageType.PERMISSION.equals(type)) {
            JsonMapper mapper = JsonMapper.builder()
                    .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                    .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build();
            PermissionMessage permissionMessage = mapper.readValue(message, PermissionMessage.class);

            eventPublisher.publishEvent(permissionMessage.user());
            eventPublisher.publishEvent(permissionMessage);


        } else {
            this.nextHandler.handle(type, message);
        }
    }
}
