package com.infoworks.lab.controllers.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.infoworks.objects.Message;
import com.infoworks.tasks.PaymentCancelTask;
import com.infoworks.tasks.models.OptStatus;
import com.infoworks.tasks.models.ShipmentResponse;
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
public class DeliveryController {

    private static Logger LOG = LoggerFactory.getLogger(DeliveryController.class.getSimpleName());
    private TaskQueue queue;
    private TaskQueue paymentQueue;
    private ObjectMapper mapper;

    public DeliveryController(@Qualifier("DeliveryServiceQuery") TaskQueue queue
            , @Qualifier("PaymentServiceQuery") TaskQueue paymentQueue
            , ObjectMapper mapper) {
        this.queue = queue;
        this.queue.onTaskComplete(onTaskCompletion);
        this.paymentQueue = paymentQueue;
        this.mapper = mapper;
    }

    private BiConsumer<Message, TaskStack.State> onTaskCompletion = (message, state) -> {
        //Shipping-Flow:
        if (message instanceof ShipmentResponse) {
            ShipmentResponse response = (ShipmentResponse) message;
            if (response.getOptStatus() == OptStatus.CREATE) {
                LOG.info("\uD83D\uDE0E " + "[order-id: " + response.getOrderID() + "] "
                        + "==>|| Shipping Complete For OrderID:" + response.getOrderID() + " (" + response.getMessage() + ") ||<==");
            } else if(response.getOptStatus() == OptStatus.CANCEL) {
                //paymentService.add(new PaymentCancelTask(response.getOrderID(), response.getPaymentID(), response.getMessage()));
                paymentQueue.add(new PaymentCancelTask(response.getOrderID(), response.getPaymentID(), response.getMessage()));
            } else {
                //TODO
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
