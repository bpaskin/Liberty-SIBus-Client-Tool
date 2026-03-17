package com.ibm.sibus.client;

import com.ibm.sibus.client.connection.SSLConnectionManager;
import com.ibm.sibus.client.model.MessagingEngineInfo;
import com.ibm.sibus.client.model.QueueInfo;
import com.ibm.sibus.client.model.TopicSpaceInfo;
import com.ibm.sibus.client.service.LibertyRestClient;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.SimpleFormatter;

/**
 * Main application to retrieve and display SIBus information from Liberty server
 */
public class SIBusClientApp {
    private static final Logger logger = Logger.getLogger(SIBusClientApp.class.getName());
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        // Setup logging
        setupLogging();
        
        logger.info("Starting SIBus Client Application");
        
        try {
            // Load configuration
            Properties config = loadConfiguration();
            
            // Print header
            printHeader();
            
            // Initialize SSL connection manager
            SSLConnectionManager sslManager = createSSLManager(config);
            
            // Validate SSL configuration
            if (!sslManager.validateConfiguration()) {
                logger.severe("SSL configuration validation failed!");
                System.err.println("\n❌ SSL configuration is invalid. Please check the truststore settings.");
                System.exit(1);
            }
            
            // Initialize SSL context
            sslManager.initialize();
            
            System.out.println(sslManager.getTruststoreInfo());
            
            // Create Liberty REST client
            LibertyRestClient client = createRestClient(config, sslManager);
            
            // Test connection
            System.out.println("\n" + "=".repeat(80));
            System.out.println("Testing Connection to Liberty Server");
            System.out.println("=".repeat(80));
            
            if (!client.testConnection()) {
                System.err.println("\n❌ Failed to connect to Liberty server!");
                System.err.println("Please check:");
                System.err.println("  1. Liberty server is running");
                System.err.println("  2. Server URL is correct: " + config.getProperty("liberty.server.protocol") + 
                                 "://" + config.getProperty("liberty.server.host") + ":" + 
                                 config.getProperty("liberty.server.port"));
                System.err.println("  3. Username and password are correct");
                System.err.println("  4. SSL certificates are properly configured");
                System.exit(1);
            }
            
            System.out.println("✅ Connection successful!\n");
            
            // Retrieve and display SIBus data
            retrieveAndDisplayData(client);
            
            // Print footer
            printFooter();
            
            logger.info("SIBus Client Application completed successfully");
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Application failed with error", e);
            System.err.println("\n❌ Application Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Setup logging configuration
     */
    private static void setupLogging() {
        try {
            // Create logs directory if it doesn't exist
            java.io.File logsDir = new java.io.File("logs");
            if (!logsDir.exists()) {
                logsDir.mkdirs();
            }
            
            // Configure root logger
            Logger rootLogger = Logger.getLogger("");
            rootLogger.setLevel(Level.INFO);
            
            // Remove default handlers
            for (java.util.logging.Handler handler : rootLogger.getHandlers()) {
                rootLogger.removeHandler(handler);
            }
            
            // Add console handler
            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);
            consoleHandler.setFormatter(new SimpleFormatter());
            rootLogger.addHandler(consoleHandler);
            
            // Add file handler
            FileHandler fileHandler = new FileHandler("logs/sibus-client.log", true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new SimpleFormatter());
            rootLogger.addHandler(fileHandler);
            
        } catch (IOException e) {
            System.err.println("Failed to setup logging: " + e.getMessage());
        }
    }

    /**
     * Load application configuration
     */
    private static Properties loadConfiguration() throws IOException {
        Properties config = new Properties();
        
        try (InputStream input = SIBusClientApp.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            
            if (input == null) {
                throw new IOException("Unable to find application.properties");
            }
            
            config.load(input);
            logger.info("Configuration loaded successfully");
            
        }
        
        return config;
    }

    /**
     * Create SSL connection manager
     */
    private static SSLConnectionManager createSSLManager(Properties config) {
        String truststorePath = config.getProperty("ssl.truststore.path");
        String truststorePassword = config.getProperty("ssl.truststore.password");
        String truststoreType = config.getProperty("ssl.truststore.type", "PKCS12");
        boolean disableHostnameVerification = Boolean.parseBoolean(
            config.getProperty("ssl.disable.hostname.verification", "false")
        );
        
        return new SSLConnectionManager(
            truststorePath,
            truststorePassword,
            truststoreType,
            disableHostnameVerification
        );
    }

    /**
     * Create Liberty REST client
     */
    private static LibertyRestClient createRestClient(Properties config, SSLConnectionManager sslManager) {
        String host = config.getProperty("liberty.server.host");
        int port = Integer.parseInt(config.getProperty("liberty.server.port"));
        String protocol = config.getProperty("liberty.server.protocol");
        String username = config.getProperty("liberty.server.username");
        String password = config.getProperty("liberty.server.password");
        int connectTimeout = Integer.parseInt(config.getProperty("connection.timeout", "30000"));
        int readTimeout = Integer.parseInt(config.getProperty("socket.timeout", "30000"));
        
        return new LibertyRestClient(host, port, protocol, username, password, sslManager, 
                                    connectTimeout, readTimeout);
    }

    /**
     * Retrieve and display all SIBus data
     */
    private static void retrieveAndDisplayData(LibertyRestClient client) throws Exception {
        // Get messaging engines
        System.out.println("\n" + "=".repeat(80));
        System.out.println("MESSAGING ENGINES");
        System.out.println("=".repeat(80));
        
        List<MessagingEngineInfo> engines = client.getMessagingEngines();
        
        if (engines.isEmpty()) {
            System.out.println("No messaging engines found.");
        } else {
            for (MessagingEngineInfo engine : engines) {
                System.out.println(engine.toDisplayString());
            }
        }
        
        // Get queues
        System.out.println("\n" + "=".repeat(80));
        System.out.println("QUEUES");
        System.out.println("=".repeat(80));
        
        List<QueueInfo> queues = client.getQueues();
        
        if (queues.isEmpty()) {
            System.out.println("No queues found.");
        } else {
            for (int i = 0; i < queues.size(); i++) {
                QueueInfo queue = queues.get(i);
                System.out.println("\n[" + (i + 1) + "] " + queue.toDisplayString());
            }
        }
        
        // Get topic spaces
        System.out.println("\n" + "=".repeat(80));
        System.out.println("TOPIC SPACES");
        System.out.println("=".repeat(80));
        
        List<TopicSpaceInfo> topicSpaces = client.getTopicSpaces();
        
        if (topicSpaces.isEmpty()) {
            System.out.println("No topic spaces found.");
        } else {
            for (int i = 0; i < topicSpaces.size(); i++) {
                TopicSpaceInfo topicSpace = topicSpaces.get(i);
                System.out.println("\n[" + (i + 1) + "] " + topicSpace.toDisplayString());
            }
        }
        
        // Print summary
        System.out.println("\n" + "=".repeat(80));
        System.out.println("SUMMARY");
        System.out.println("=".repeat(80));
        System.out.println("Total Messaging Engines: " + engines.size());
        System.out.println("Total Queues: " + queues.size());
        System.out.println("Total Topic Spaces: " + topicSpaces.size());
        
        long totalQueueDepth = queues.stream().mapToLong(QueueInfo::getDepth).sum();
        System.out.println("Total Messages in Queues: " + totalQueueDepth);
    }

    /**
     * Print application header
     */
    private static void printHeader() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("  _____ _____ ____                  ____ _ _            _   ");
        System.out.println(" / ____|_   _|  _ \\                / ___| (_) ___ _ __ | |_ ");
        System.out.println("| (___   | | | |_) |_   _ ___     | |   | | |/ _ \\ '_ \\| __|");
        System.out.println(" \\___ \\  | | |  _ <| | | / __|    | |___| | |  __/ | | | |_ ");
        System.out.println(" ____) |_| |_| |_) | |_| \\__ \\     \\____|_|_|\\___|_| |_|\\__|");
        System.out.println("|_____/|_____|____/ \\__,_|___/                              ");
        System.out.println("=".repeat(80));
        System.out.println("Liberty Service Integration Bus (SIBus) Client");
        System.out.println("Version: 1.0.0");
        System.out.println("Timestamp: " + LocalDateTime.now().format(DATE_FORMATTER));
        System.out.println("=".repeat(80));
    }

    /**
     * Print application footer
     */
    private static void printFooter() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("Data retrieval completed at: " + LocalDateTime.now().format(DATE_FORMATTER));
        System.out.println("=".repeat(80));
    }
}

// Made with Bob
