package com.ibm.sibus.client.connection;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLSession;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Manages SSL connections to Liberty server using standard Java libraries
 */
public class SSLConnectionManager {
    private static final Logger logger = Logger.getLogger(SSLConnectionManager.class.getName());

    private final String truststorePath;
    private final String truststorePassword;
    private final String truststoreType;
    private final boolean disableHostnameVerification;
    private SSLContext sslContext;

    public SSLConnectionManager(String truststorePath, String truststorePassword, 
                                String truststoreType, boolean disableHostnameVerification) {
        this.truststorePath = truststorePath;
        this.truststorePassword = truststorePassword;
        this.truststoreType = truststoreType;
        this.disableHostnameVerification = disableHostnameVerification;
    }

    /**
     * Initialize SSL context
     */
    public void initialize() throws Exception {
        logger.info("Initializing SSL context");
        this.sslContext = createSSLContext();
        
        // Set default SSL socket factory
        HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
        
        // Set hostname verifier if needed
        if (disableHostnameVerification) {
            logger.warning("Hostname verification is DISABLED - use only for development!");
            HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {
                @Override
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            });
        }
        
        logger.info("SSL context initialized successfully");
    }

    /**
     * Create SSL context with truststore
     */
    private SSLContext createSSLContext() throws Exception {
        logger.info("Loading truststore from: " + truststorePath);
        
        File truststoreFile = new File(truststorePath);
        if (!truststoreFile.exists()) {
            throw new IOException("Truststore file not found: " + truststorePath);
        }

        KeyStore trustStore = KeyStore.getInstance(truststoreType);
        try (FileInputStream fis = new FileInputStream(truststoreFile)) {
            trustStore.load(fis, truststorePassword.toCharArray());
        }

        logger.info("Truststore loaded successfully with " + trustStore.size() + " entries");

        // Initialize trust manager factory
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);

        // Create SSL context
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), null);
        
        logger.info("SSL context created successfully");
        
        return sslContext;
    }

    /**
     * Get the SSL context
     */
    public SSLContext getSSLContext() {
        return sslContext;
    }

    /**
     * Validate SSL configuration
     */
    public boolean validateConfiguration() {
        File truststoreFile = new File(truststorePath);
        if (!truststoreFile.exists()) {
            logger.severe("Truststore file does not exist: " + truststorePath);
            return false;
        }

        if (!truststoreFile.canRead()) {
            logger.severe("Cannot read truststore file: " + truststorePath);
            return false;
        }

        try {
            KeyStore trustStore = KeyStore.getInstance(truststoreType);
            try (FileInputStream fis = new FileInputStream(truststoreFile)) {
                trustStore.load(fis, truststorePassword.toCharArray());
            }
            logger.info("SSL configuration validated successfully");
            return true;
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to validate SSL configuration", e);
            return false;
        }
    }

    /**
     * Get truststore information
     */
    public String getTruststoreInfo() {
        try {
            File truststoreFile = new File(truststorePath);
            KeyStore trustStore = KeyStore.getInstance(truststoreType);
            try (FileInputStream fis = new FileInputStream(truststoreFile)) {
                trustStore.load(fis, truststorePassword.toCharArray());
            }
            
            StringBuilder info = new StringBuilder();
            info.append("Truststore Information:\n");
            info.append("  Path: ").append(truststorePath).append("\n");
            info.append("  Type: ").append(truststoreType).append("\n");
            info.append("  Entries: ").append(trustStore.size()).append("\n");
            info.append("  Hostname Verification: ").append(!disableHostnameVerification).append("\n");
            
            return info.toString();
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to get truststore info", e);
            return "Failed to retrieve truststore information: " + e.getMessage();
        }
    }
}

// Made with Bob
