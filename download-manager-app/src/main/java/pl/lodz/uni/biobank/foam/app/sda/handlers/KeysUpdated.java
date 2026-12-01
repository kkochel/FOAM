package pl.lodz.uni.biobank.foam.app.sda.handlers;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import org.springframework.context.ApplicationEventPublisher;
import pl.lodz.uni.biobank.foam.app.sda.api.KeysUpdatedMessage;

public class KeysUpdated implements MessageHandler {
    private final ApplicationEventPublisher eventPublisher;
    private MessageHandler nextHandler;

    public KeysUpdated(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void setNext(MessageHandler handler) {
        this.nextHandler = handler;
    }

    @Override
    public void handle(CegaMessageType type, String message) {
        if (CegaMessageType.KEYS_UPDATED.equals(type)) {
            JsonMapper mapper = JsonMapper.builder()
                    .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                    .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .build();
            KeysUpdatedMessage kum = mapper.readValue(message, KeysUpdatedMessage.class);

            eventPublisher.publishEvent(kum);
        } else {
            this.nextHandler.handle(type, message);
        }
    }
}
