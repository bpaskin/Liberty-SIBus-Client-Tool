package com.ibm.sibus.client.model;

import java.util.Objects;

/**
 * Model class representing SIBus Queue information
 */
public class QueueInfo {
    private String id;
    private String name;
    private long depth;
    private long maxDepth;
    private int consumers;
    private int producers;
    private String state;
    private boolean maintainStrictOrder;
    private String deliveryMode;

    public QueueInfo() {
    }

    public QueueInfo(String id, String name) {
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

    public long getDepth() {
        return depth;
    }

    public void setDepth(long depth) {
        this.depth = depth;
    }

    public long getMaxDepth() {
        return maxDepth;
    }

    public void setMaxDepth(long maxDepth) {
        this.maxDepth = maxDepth;
    }

    public int getConsumers() {
        return consumers;
    }

    public void setConsumers(int consumers) {
        this.consumers = consumers;
    }

    public int getProducers() {
        return producers;
    }

    public void setProducers(int producers) {
        this.producers = producers;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public boolean isMaintainStrictOrder() {
        return maintainStrictOrder;
    }

    public void setMaintainStrictOrder(boolean maintainStrictOrder) {
        this.maintainStrictOrder = maintainStrictOrder;
    }

    public String getDeliveryMode() {
        return deliveryMode;
    }

    public void setDeliveryMode(String deliveryMode) {
        this.deliveryMode = deliveryMode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QueueInfo queueInfo = (QueueInfo) o;
        return Objects.equals(id, queueInfo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "QueueInfo{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", depth=" + depth +
                ", maxDepth=" + maxDepth +
                ", consumers=" + consumers +
                ", producers=" + producers +
                ", state='" + state + '\'' +
                ", maintainStrictOrder=" + maintainStrictOrder +
                ", deliveryMode='" + deliveryMode + '\'' +
                '}';
    }

    /**
     * Format queue information for display
     */
    public String toDisplayString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Queue: ").append(name).append("\n");
        sb.append("  ID: ").append(id).append("\n");
        sb.append("  Depth: ").append(depth).append(" / ").append(maxDepth).append("\n");
        sb.append("  Consumers: ").append(consumers).append("\n");
        sb.append("  Producers: ").append(producers).append("\n");
        sb.append("  State: ").append(state).append("\n");
        sb.append("  Strict Order: ").append(maintainStrictOrder).append("\n");
        sb.append("  Delivery Mode: ").append(deliveryMode).append("\n");
        return sb.toString();
    }
}

// Made with Bob
