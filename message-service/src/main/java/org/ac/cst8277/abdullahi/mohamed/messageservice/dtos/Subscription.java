package org.ac.cst8277.abdullahi.mohamed.messageservice.dtos;

public class Subscription {

    private String subscriberId;
    private String producerId;

    public Subscription() {
    }

    public Subscription(String subscriberId, String producerId) {
        this.subscriberId = subscriberId;
        this.producerId = producerId;
    }

    public String getSubscriberId() {
        return subscriberId;
    }

    public void setSubscriberId(String subscriberId) {
        this.subscriberId = subscriberId;
    }

    public String getProducerId() {
        return producerId;
    }

    public void setProducerId(String producerId) {
        this.producerId = producerId;
    }
}
