package com.infoworks.lab.controllers.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infoworks.objects.Message;
import com.infoworks.tasks.OrderCancelTask;
import com.infoworks.tasks.ShipmentTask;
import com.infoworks.tasks.Task;
import com.infoworks.tasks.models.OptStatus;
import com.infoworks.tasks.models.PaymentResponse;
import com.infoworks.tasks.queue.TaskQueue;
import com.infoworks.tasks.stack.TaskStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.BiConsumer;

@RestController
@RequestMapping("/v1")
public class PaymentController {

    private static Logger LOG = LoggerFactory.getLogger(PaymentController.class.getSimpleName());
    private TaskQueue queue;
    private TaskQueue deliveryQueue;
    private TaskQueue orderQueue;
    private ObjectMapper mapper;

    public PaymentController(@Qualifier("PaymentServiceQuery") TaskQueue queue
            , @Qualifier("DeliveryServiceQuery") TaskQueue deliveryQueue
            , @Qualifier("OrderServiceQuery") TaskQueue orderQueue
            , ObjectMapper mapper) {
        this.queue = queue;
        this.queue.onTaskComplete(onTaskCompletion);
        this.deliveryQueue = deliveryQueue;
        this.orderQueue = orderQueue;
        this.mapper = mapper;
    }

    private BiConsumer<Message, TaskStack.State> onTaskCompletion = (message, state) -> {
        //Payment-Flow:
        if (message instanceof PaymentResponse) {
            PaymentResponse response = (PaymentResponse) message;
            if (response.getOptStatus() == OptStatus.CREATE) {
                //shippingService.add(new ShipmentTask(response.getOrderID(), response.getPaymentID(), response.getMessage()));
                Task shippingTask = new ShipmentTask(response.getOrderID(), response.getPaymentID(), response.getMessage());
                deliveryQueue.add(shippingTask);
            } else if (response.getOptStatus() == OptStatus.CANCEL) {
                //orderService.add(new OrderCancelTask(response.getOrderID(), response.getMessage()));
                Task orderCancelTask = new OrderCancelTask(response.getOrderID(), response.getMessage());
                orderQueue.add(orderCancelTask);
            } else {
                //TODO:
            }
        } else {
            //TODO: When Failed
        }
    };

    @GetMapping("/print/{message}")
    public ResponseEntity<String> print(@PathVariable("message") final String message){
        return new ResponseEntity(message, HttpStatus.OK);
    }

}
