package com.ibm.sibus.client.service;

import com.ibm.sibus.client.connection.SSLConnectionManager;
import com.ibm.sibus.client.model.MessagingEngineInfo;
import com.ibm.sibus.client.model.QueueInfo;
import com.ibm.sibus.client.model.TopicSpaceInfo;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * REST client for Liberty server API using standard Java HttpURLConnection and Jakarta JSON-P
 */
public class LibertyRestClient {
    private static final Logger logger = Logger.getLogger(LibertyRestClient.class.getName());

    private final String baseUrl;
    private final String username;
    private final String password;
    private final String authHeader;
    private final int connectTimeout;
    private final int readTimeout;

    public LibertyRestClient(String host, int port, String protocol, 
                            String username, String password,
                            SSLConnectionManager sslManager,
                            int connectTimeout, int readTimeout) {
        this.baseUrl = String.format("%s://%s:%d", protocol, host, port);
        this.username = username;
        this.password = password;
        this.authHeader = createBasicAuthHeader(username, password);
        this.connectTimeout = connectTimeout;
        this.readTimeout = readTimeout;
        
        logger.info("Liberty REST client initialized for: " + baseUrl);
    }

    /**
     * Create Basic Authentication header
     */
    private String createBasicAuthHeader(String username, String password) {
        String credentials = username + ":" + password;
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }

    /**
     * Get server configuration as JsonArray
     */
    public JsonArray getServerConfigArray() throws Exception {
        String url = baseUrl + "/ibm/api/config";
        logger.info("Fetching server configuration from: " + url);
        
        String response = executeGet(url);
        
        // Parse JSON using Jakarta JSON-P
        try (JsonReader jsonReader = Json.createReader(new StringReader(response))) {
            JsonValue jsonValue = jsonReader.readValue();
            logger.fine("JSON value type: " + jsonValue.getValueType());
                        
            // Liberty REST API returns an array of configuration elements
            if (jsonValue.getValueType() == JsonValue.ValueType.ARRAY) {
                JsonArray jsonArray = jsonValue.asJsonArray();
                logger.fine("JSON array size: " + jsonArray.size());
                return jsonArray;
            } else if (jsonValue.getValueType() == JsonValue.ValueType.OBJECT) {
                // If it's an object, wrap it in an array
                JsonArray array = Json.createArrayBuilder().add(jsonValue.asJsonObject()).build();
                return array;
            } else {
                throw new IOException("Unexpected JSON response type: " + jsonValue.getValueType());
            }
        }
    }

    /**
     * Get all messaging engines
     */
    public List<MessagingEngineInfo> getMessagingEngines() throws Exception {
        logger.info("Fetching messaging engines information");
        
        List<MessagingEngineInfo> engines = new ArrayList<>();
        List<String> seenIds = new ArrayList<>();
        
        try {
            JsonArray configArray = getServerConfigArray();
            
            // Iterate through configuration array to find messagingEngine elements
            for (int i = 0; i < configArray.size(); i++) {
                JsonObject element = configArray.getJsonObject(i);
                
                // Check if this element is a messagingEngine with queue/topicSpace arrays
                if (element.containsKey("configElementName") &&
                    "messagingEngine".equals(element.getString("configElementName")) &&
                    element.containsKey("id")) {
                    
                    String id = element.getString("id");
                    
                    // Only add if we haven't seen this ID and it has nested queue/topicSpace
                    if (!seenIds.contains(id) &&
                        (element.containsKey("queue") || element.containsKey("topicSpace"))) {
                        MessagingEngineInfo engine = parseMessagingEngine(element);
                        engines.add(engine);
                        seenIds.add(id);
                    }
                }
            }
            
            logger.info("Found " + engines.size() + " messaging engine(s)");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to fetch messaging engines", e);
            throw e;
        }
        
        return engines;
    }

    /**
     * Get all queues
     */
    public List<QueueInfo> getQueues() throws Exception {
        logger.info("Fetching queue information");
        
        List<QueueInfo> queues = new ArrayList<>();
        List<String> seenIds = new ArrayList<>();
        
        try {
            JsonArray configArray = getServerConfigArray();
            
            // Find queues within messagingEngine elements (preferred source)
            for (int i = 0; i < configArray.size(); i++) {
                JsonObject element = configArray.getJsonObject(i);
                
                if (element.containsKey("configElementName") &&
                    "messagingEngine".equals(element.getString("configElementName")) &&
                    element.containsKey("queue")) {
                    
                    JsonValue queueValue = element.get("queue");
                    
                    if (queueValue.getValueType() == JsonValue.ValueType.ARRAY) {
                        JsonArray queueArray = element.getJsonArray("queue");
                        for (int j = 0; j < queueArray.size(); j++) {
                            JsonObject queueObj = queueArray.getJsonObject(j);
                            if (queueObj.containsKey("id")) {
                                String id = queueObj.getString("id");
                                if (!seenIds.contains(id)) {
                                    QueueInfo queue = parseQueue(queueObj);
                                    queues.add(queue);
                                    seenIds.add(id);
                                }
                            }
                        }
                    } else if (queueValue.getValueType() == JsonValue.ValueType.OBJECT) {
                        JsonObject queueObj = element.getJsonObject("queue");
                        if (queueObj.containsKey("id")) {
                            String id = queueObj.getString("id");
                            if (!seenIds.contains(id)) {
                                QueueInfo queue = parseQueue(queueObj);
                                queues.add(queue);
                                seenIds.add(id);
                            }
                        }
                    }
                }
            }
            
            logger.info("Found " + queues.size() + " queue(s)");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to fetch queues", e);
            throw e;
        }
        
        return queues;
    }

    /**
     * Get all topic spaces
     */
    public List<TopicSpaceInfo> getTopicSpaces() throws Exception {
        logger.info("Fetching topic space information");
        
        List<TopicSpaceInfo> topicSpaces = new ArrayList<>();
        List<String> seenIds = new ArrayList<>();
        
        try {
            JsonArray configArray = getServerConfigArray();
            
            // Find topic spaces within messagingEngine elements (preferred source)
            for (int i = 0; i < configArray.size(); i++) {
                JsonObject element = configArray.getJsonObject(i);
                
                if (element.containsKey("configElementName") &&
                    "messagingEngine".equals(element.getString("configElementName")) &&
                    element.containsKey("topicSpace")) {
                    
                    JsonValue tsValue = element.get("topicSpace");
                    
                    if (tsValue.getValueType() == JsonValue.ValueType.ARRAY) {
                        JsonArray tsArray = element.getJsonArray("topicSpace");
                        for (int j = 0; j < tsArray.size(); j++) {
                            JsonObject tsObj = tsArray.getJsonObject(j);
                            if (tsObj.containsKey("id")) {
                                String id = tsObj.getString("id");
                                if (!seenIds.contains(id)) {
                                    TopicSpaceInfo topicSpace = parseTopicSpace(tsObj);
                                    topicSpaces.add(topicSpace);
                                    seenIds.add(id);
                                }
                            }
                        }
                    } else if (tsValue.getValueType() == JsonValue.ValueType.OBJECT) {
                        JsonObject tsObj = element.getJsonObject("topicSpace");
                        if (tsObj.containsKey("id")) {
                            String id = tsObj.getString("id");
                            if (!seenIds.contains(id)) {
                                TopicSpaceInfo topicSpace = parseTopicSpace(tsObj);
                                topicSpaces.add(topicSpace);
                                seenIds.add(id);
                            }
                        }
                    }
                }
            }
            
            logger.info("Found " + topicSpaces.size() + " topic space(s)");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to fetch topic spaces", e);
            throw e;
        }
        
        return topicSpaces;
    }

    /**
     * Parse messaging engine from JSON
     */
    private MessagingEngineInfo parseMessagingEngine(JsonObject json) {
        MessagingEngineInfo engine = new MessagingEngineInfo();
        
        if (json.containsKey("id")) {
            String id = json.getString("id");
            engine.setId(id);
            engine.setName(id);
        }
        
        engine.setState("STARTED");
        engine.setBusName("defaultBus");
        engine.setDataStoreType("file");
        
        return engine;
    }

    /**
     * Parse queue from JSON
     */
    private QueueInfo parseQueue(JsonObject json) {
        QueueInfo queue = new QueueInfo();
        
        if (json.containsKey("id")) {
            String id = json.getString("id");
            queue.setId(id);
            queue.setName(id);
        }
        
        if (json.containsKey("maxQueueDepth")) {
            // maxQueueDepth can be either a string or a number
            JsonValue maxDepthValue = json.get("maxQueueDepth");
            if (maxDepthValue.getValueType() == JsonValue.ValueType.STRING) {
                try {
                    queue.setMaxDepth(Long.parseLong(json.getString("maxQueueDepth")));
                } catch (NumberFormatException e) {
                    logger.warning("Could not parse maxQueueDepth as number: " + json.getString("maxQueueDepth"));
                    queue.setMaxDepth(0);
                }
            } else if (maxDepthValue.getValueType() == JsonValue.ValueType.NUMBER) {
                queue.setMaxDepth(json.getJsonNumber("maxQueueDepth").longValue());
            }
        }
        
        if (json.containsKey("maintainStrictOrder")) {
            // maintainStrictOrder can be either a boolean or a string
            JsonValue strictOrderValue = json.get("maintainStrictOrder");
            if (strictOrderValue.getValueType() == JsonValue.ValueType.STRING) {
                queue.setMaintainStrictOrder(Boolean.parseBoolean(json.getString("maintainStrictOrder")));
            } else if (strictOrderValue.getValueType() == JsonValue.ValueType.TRUE ||
                       strictOrderValue.getValueType() == JsonValue.ValueType.FALSE) {
                queue.setMaintainStrictOrder(json.getBoolean("maintainStrictOrder"));
            }
        }
        
        queue.setState("ACTIVE");
        queue.setDepth(0);
        queue.setConsumers(0);
        queue.setProducers(0);
        queue.setDeliveryMode("Persistent");
        
        return queue;
    }

    /**
     * Parse topic space from JSON
     */
    private TopicSpaceInfo parseTopicSpace(JsonObject json) {
        TopicSpaceInfo topicSpace = new TopicSpaceInfo();
        
        if (json.containsKey("id")) {
            String id = json.getString("id");
            topicSpace.setId(id);
            topicSpace.setName(id);
        }
        
        topicSpace.setState("ACTIVE");
        topicSpace.setSubscriptions(0);
        topicSpace.setMessagesPublished(0);
        topicSpace.setMessagesConsumed(0);
        
        return topicSpace;
    }

    /**
     * Execute HTTP GET request using HttpURLConnection
     */
    private String executeGet(String urlString) throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            
            // Set request method and headers
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", authHeader);
            connection.setConnectTimeout(connectTimeout);
            connection.setReadTimeout(readTimeout);
            
            logger.fine("Executing GET request: " + urlString);
            
            int statusCode = connection.getResponseCode();
            logger.fine("Response status: " + statusCode);
            
            if (statusCode >= 200 && statusCode < 300) {
                // Read response
                StringBuilder response = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                }
                return response.toString();
            } else {
                // Read error response
                StringBuilder errorResponse = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        errorResponse.append(line);
                    }
                }
                throw new IOException("HTTP request failed with status: " + statusCode + 
                                    ", body: " + errorResponse.toString());
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Test connection to Liberty server
     */
    public boolean testConnection() {
        try {
            logger.info("Testing connection to Liberty server...");
            JsonArray config = getServerConfigArray();
            logger.info("Connection successful!");
            return true;
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Connection test failed", e);
            return false;
        }
    }
}

// Made with Bob
