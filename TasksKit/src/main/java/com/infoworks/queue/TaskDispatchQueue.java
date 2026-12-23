package com.infoworks.queue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infoworks.objects.Message;
import com.infoworks.tasks.Task;
import com.infoworks.tasks.queue.TaskQueue;
import com.infoworks.utils.jmsq.AbstractJmsQueue;
import com.infoworks.utils.jmsq.JmsMessage;
import org.springframework.kafka.core.KafkaTemplate;

public class TaskDispatchQueue extends AbstractJmsQueue {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String exeQueue;
    private final String abortQueue;
    private ObjectMapper objectMapper;

    public TaskDispatchQueue(KafkaTemplate<String, String> kafkaTemplate, String exeQueue, String abortQueue) {
        this.kafkaTemplate = kafkaTemplate;
        this.exeQueue = exeQueue;
        this.abortQueue = abortQueue;
    }

    public TaskDispatchQueue(KafkaTemplate<String, String> kafkaTemplate, String exeQueue, String abortQueue
            , ObjectMapper objectMapper) {
        this(kafkaTemplate, exeQueue, abortQueue);
        this.objectMapper = objectMapper;
    }

    @Override
    public TaskQueue add(Task task) {
        //Defined:JmsMessage Protocol
        JmsMessage jmsMessage = convert(task);
        kafkaTemplate.send(exeQueue, jmsMessage.toString());
        return this;
    }

    @Override
    public void abort(Task task, Message error) {
        //Defined:JmsMessage Protocol
        JmsMessage jmsMessage = convert(task, error);
        kafkaTemplate.send(abortQueue, jmsMessage.toString());
    }

    @Override
    public TaskQueue cancel(Task task) {
        //TODO:
        return this;
    }

    @Override
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    @Override
    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

}
