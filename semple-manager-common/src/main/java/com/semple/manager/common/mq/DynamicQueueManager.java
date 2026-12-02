package com.semple.manager.common.mq;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class DynamicQueueManager {


    @Autowired
    private  RabbitAdmin rabbitAdmin;


    @Autowired
    private  ConnectionFactory connectionFactory;


    // 存储动态创建的监听容器
    public static final Map<String, SimpleMessageListenerContainer> containers = new ConcurrentHashMap<>();

    /**
     * 动态创建队列并绑定到交换机
     * @param queueName 队列名称
     * @param exchangeName 交换机名称
     * @param routingKey 路由键
     */
    public void createQueue(String queueName, String exchangeName, String routingKey) {
        // 声明队列（持久化）
        Queue queue = new Queue(queueName, true, false, false);
        rabbitAdmin.declareQueue(queue);
        // 声明直连交换机（如果不存在则创建）
        DirectExchange exchange = new DirectExchange(exchangeName, true, false);
        rabbitAdmin.declareExchange(exchange);

        // 绑定队列到交换机
        Binding binding = BindingBuilder.bind(queue)
                .to(exchange)
                .with(routingKey);
        rabbitAdmin.declareBinding(binding);
    }


    /**
     * 为队列动态创建监听器
     * @param queueName 队列名称
     */
    public void createListener(String queueName) {
        // 创建消息监听容器
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
        container.addQueueNames(queueName);

        // 设置消息处理器
        container.setMessageListener(message -> {
            String msg = new String(message.getBody());
            System.out.println("[动态监听器] 收到消息: " + msg + " | 队列: " + queueName);
            // 这里添加业务处理逻辑
        });

        // 启动监听
        container.start();

        // 保存容器引用（用于后续管理）
        containers.put(queueName, container);
    }
}
