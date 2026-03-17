package com.ibm.sibus.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Model class representing SIBus Messaging Engine information
 */
public class MessagingEngineInfo {
    private String id;
    private String name;
    private String state;
    private String busName;
    private String dataStoreType;
    private long totalMessages;
    private List<QueueInfo> queues;
    private List<TopicSpaceInfo> topicSpaces;

    public MessagingEngineInfo() {
        this.queues = new ArrayList<>();
        this.topicSpaces = new ArrayList<>();
    }

    public MessagingEngineInfo(String id, String name) {
        this();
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

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getBusName() {
        return busName;
    }

    public void setBusName(String busName) {
        this.busName = busName;
    }

    public String getDataStoreType() {
        return dataStoreType;
    }

    public void setDataStoreType(String dataStoreType) {
        this.dataStoreType = dataStoreType;
    }

    public long getTotalMessages() {
        return totalMessages;
    }

    public void setTotalMessages(long totalMessages) {
        this.totalMessages = totalMessages;
    }

    public List<QueueInfo> getQueues() {
        return queues;
    }

    public void setQueues(List<QueueInfo> queues) {
        this.queues = queues;
    }

    public void addQueue(QueueInfo queue) {
        this.queues.add(queue);
    }

    public List<TopicSpaceInfo> getTopicSpaces() {
        return topicSpaces;
    }

    public void setTopicSpaces(List<TopicSpaceInfo> topicSpaces) {
        this.topicSpaces = topicSpaces;
    }

    public void addTopicSpace(TopicSpaceInfo topicSpace) {
        this.topicSpaces.add(topicSpace);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MessagingEngineInfo that = (MessagingEngineInfo) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "MessagingEngineInfo{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", state='" + state + '\'' +
                ", busName='" + busName + '\'' +
                ", dataStoreType='" + dataStoreType + '\'' +
                ", totalMessages=" + totalMessages +
                ", queues=" + queues.size() +
                ", topicSpaces=" + topicSpaces.size() +
                '}';
    }

    /**
     * Format messaging engine information for display
     */
    public String toDisplayString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(60)).append("\n");
        sb.append("Messaging Engine: ").append(name).append("\n");
        sb.append("=".repeat(60)).append("\n");
        sb.append("  ID: ").append(id).append("\n");
        sb.append("  State: ").append(state).append("\n");
        sb.append("  Bus Name: ").append(busName).append("\n");
        sb.append("  Data Store Type: ").append(dataStoreType).append("\n");
        sb.append("  Total Messages: ").append(totalMessages).append("\n");
        sb.append("  Queues: ").append(queues.size()).append("\n");
        sb.append("  Topic Spaces: ").append(topicSpaces.size()).append("\n");
        return sb.toString();
    }
}

// Made with Bob
