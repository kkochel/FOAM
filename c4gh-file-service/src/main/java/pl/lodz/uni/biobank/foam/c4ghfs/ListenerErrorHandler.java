package pl.lodz.uni.biobank.foam.c4ghfs;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.listener.api.RabbitListenerErrorHandler;
import org.springframework.amqp.listener.ListenerExecutionFailedException;

import java.nio.charset.StandardCharsets;


public class ListenerErrorHandler implements RabbitListenerErrorHandler {

    @Override
    public Object handleError(Message amqpMessage, Channel channel, org.springframework.messaging.Message<?> message, ListenerExecutionFailedException exception) {
        throw new AmqpRejectAndDontRequeueException("Error Handler converted exception to fatal" + new String(amqpMessage.getBody(), StandardCharsets.UTF_8), exception);
    }
}
