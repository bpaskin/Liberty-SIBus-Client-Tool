package com.ibm.sibus.client.model;

import java.util.Objects;

/**
 * Model class representing SIBus Topic Space information
 */
public class TopicSpaceInfo {
    private String id;
    private String name;
    private int subscriptions;
    private long messagesPublished;
    private long messagesConsumed;
    private String state;

    public TopicSpaceInfo() {
    }

    public TopicSpaceInfo(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(int subscriptions) {
        this.subscriptions = subscriptions;
    }

    public long getMessagesPublished() {
        return messagesPublished;
    }

    public void setMessagesPublished(long messagesPublished) {
        this.messagesPublished = messagesPublished;
    }

    public long getMessagesConsumed() {
        return messagesConsumed;
    }

    public void setMessagesConsumed(long messagesConsumed) {
        this.messagesConsumed = messagesConsumed;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TopicSpaceInfo that = (TopicSpaceInfo) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TopicSpaceInfo{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", subscriptions=" + subscriptions +
                ", messagesPublished=" + messagesPublished +
                ", messagesConsumed=" + messagesConsumed +
                ", state='" + state + '\'' +
                '}';
    }

    /**
     * Format topic space information for display
     */
    public String toDisplayString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Topic Space: ").append(name).append("\n");
        sb.append("  ID: ").append(id).append("\n");
        sb.append("  Subscriptions: ").append(subscriptions).append("\n");
        sb.append("  Messages Published: ").append(messagesPublished).append("\n");
        sb.append("  Messages Consumed: ").append(messagesConsumed).append("\n");
        sb.append("  State: ").append(state).append("\n");
        return sb.toString();
    }
}

// Made with Bob
