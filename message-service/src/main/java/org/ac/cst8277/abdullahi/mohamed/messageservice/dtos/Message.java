package org.ac.cst8277.abdullahi.mohamed.messageservice.dtos;

public class Message {

    private String id;
    private String producerId;
    private String content;
    private long createdAt;

    public Message() {
    }

    public Message(String id, String producerId, String content, long createdAt) {
        this.id = id;
        this.producerId = producerId;
        this.content = content;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProducerId() {
        return producerId;
    }

    public void setProducerId(String producerId) {
        this.producerId = producerId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
