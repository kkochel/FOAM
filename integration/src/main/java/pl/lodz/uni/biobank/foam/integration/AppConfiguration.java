package pl.lodz.uni.biobank.foam.integration;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfiguration {

    @Bean
    public JacksonJsonMessageConverter producerJacksonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
