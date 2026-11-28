package br.uff.tutoria.gateway.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Esta mesma configuração existe no Worker. Quem subir primeiro cria
// as filas e exchanges no RabbitMQ (declarar de novo não dá erro).
@Configuration
public class RabbitConfig {

    public static final String PERGUNTAS_EXCHANGE = "perguntas.exchange";
    public static final String PERGUNTAS_QUEUE = "perguntas.queue";
    public static final String PERGUNTAS_ROUTING_KEY = "perguntas";

    public static final String RESPOSTAS_EXCHANGE = "respostas.exchange";
    public static final String RESPOSTAS_QUEUE = "respostas.queue";
    // A resposta é publicada com a routing key do usuário: respostas.<idUsuario> (ex: respostas.1)
    public static final String RESPOSTAS_ROUTING_KEY = "respostas.";
    // respostas.queue recebe as respostas de todos os usuários (* = uma palavra qualquer)
    public static final String RESPOSTAS_BINDING_KEY = "respostas.*";

    // Filas duráveis: sobrevivem a um restart do RabbitMQ
    @Bean
    public Queue perguntasQueue() {
        return QueueBuilder.durable(PERGUNTAS_QUEUE).build();
    }

    @Bean
    public DirectExchange perguntasExchange() {
        return new DirectExchange(PERGUNTAS_EXCHANGE, true, false);
    }

    @Bean
    public Binding perguntasBinding() {
        return BindingBuilder.bind(perguntasQueue()).to(perguntasExchange()).with(PERGUNTAS_ROUTING_KEY);
    }

    @Bean
    public Queue respostasQueue() {
        return QueueBuilder.durable(RESPOSTAS_QUEUE).build();
    }

    // Topic exchange: roteia pela routing key do usuário (respostas.<idUsuario>)
    @Bean
    public TopicExchange respostasExchange() {
        return new TopicExchange(RESPOSTAS_EXCHANGE, true, false);
    }

    @Bean
    public Binding respostasBinding() {
        return BindingBuilder.bind(respostasQueue()).to(respostasExchange()).with(RESPOSTAS_BINDING_KEY);
    }

    // Serializa/desserializa as mensagens como JSON (Jackson).
    // O Spring Boot usa este bean no RabbitTemplate e nos @RabbitListener.
    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
