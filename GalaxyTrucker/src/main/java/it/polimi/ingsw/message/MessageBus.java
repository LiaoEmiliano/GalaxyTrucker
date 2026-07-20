package it.polimi.ingsw.message;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class MessageBus implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final BlockingQueue<Message> messages;

    public MessageBus() {
        this.messages = new LinkedBlockingQueue<>();
    }

    public void addMessage(final Message message) {
        messages.add(message);
    }

    public Message getMessage() {
        try {
            return messages.take();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
