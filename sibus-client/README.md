# SIBus Client - Liberty Service Integration Bus Data Retrieval Tool

A standalone Java application that connects to IBM WebSphere Liberty server over SSL and retrieves/displays Service Integration Bus (SIBus) information including messaging engines, queues, and topic spaces.

## 📋 Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [Configuration](#configuration)
- [Building the Application](#building-the-application)
- [Running the Application](#running-the-application)
- [Output Example](#output-example)
- [Troubleshooting](#troubleshooting)

## ✨ Features

- ✅ Secure SSL/TLS connection to Liberty server
- ✅ REST API integration with Liberty Admin Center
- ✅ Retrieves messaging engine information
- ✅ Lists all configured queues with details
- ✅ Displays topic spaces and subscriptions
- ✅ Pretty-printed console output
- ✅ Comprehensive logging
- ✅ Configurable via properties file

## 🔧 Prerequisites

- **Java Development Kit (JDK)**: Version 11 or higher
- **Apache Maven**: Version 3.6 or higher
- **Liberty Server**: Running with SIBus configured (see `liberty-sibus-server` project)
- **SSL Certificate**: Truststore with Liberty server certificate

## 📁 Project Structure

```
sibus-client/
├── pom.xml                                    # Maven build configuration
├── README.md                                  # This file
├── src/
│   └── main/
│       ├── java/
│       │   └── com/ibm/sibus/client/
│       │       ├── SIBusClientApp.java       # Main application
│       │       ├── connection/
│       │       │   └── SSLConnectionManager.java
│       │       ├── model/
│       │       │   ├── MessagingEngineInfo.java
│       │       │   ├── QueueInfo.java
│       │       │   └── TopicSpaceInfo.java
│       │       └── service/
│       │           └── LibertyRestClient.java
│       └── resources/
│           ├── application.properties         # Configuration
│           ├── logback.xml                    # Logging configuration
│           └── trust.p12                      # SSL truststore (to be added)
└── logs/                                      # Application logs (generated)
```

## 🚀 Setup Instructions

### Step 1: Copy SSL Certificate

Copy the truststore from the Liberty server to the client:

```bash
# From the liberty-sibus-server project
cp liberty-sibus-server/wlp/usr/servers/sibusServer/resources/security/trust.p12 \
   sibus-client/src/main/resources/
```

### Step 2: Configure Application

Edit `src/main/resources/application.properties`:

```properties
# Liberty Server Connection
liberty.server.host=localhost
liberty.server.port=9443
liberty.server.protocol=https

# Authentication
liberty.server.username=admin
liberty.server.password=Liberty123

# SSL Configuration
ssl.truststore.path=src/main/resources/trust.p12
ssl.truststore.password=Liberty123
ssl.truststore.type=PKCS12

# For self-signed certificates (development only)
ssl.disable.hostname.verification=true
```

### Step 3: Verify Liberty Server is Running

Ensure the Liberty server is started:

```bash
cd liberty-sibus-server
$WLP_HOME/bin/server start sibusServer
```

## 🔨 Building the Application

### Using Maven

```bash
cd sibus-client
mvn clean package
```

This creates two JAR files in the `target/` directory:
- `sibus-client-1.0.0.jar` - Regular JAR
- `sibus-client.jar` - Executable JAR with all dependencies (shaded)

## ▶️ Running the Application

### Option 1: Using Maven

```bash
mvn exec:java -Dexec.mainClass="com.ibm.sibus.client.SIBusClientApp"
```

### Option 2: Using the Executable JAR

```bash
java -jar target/sibus-client.jar
```

### Option 3: Using Java with Classpath

```bash
java -cp target/sibus-client-1.0.0-jar-with-dependencies.jar \
     com.ibm.sibus.client.SIBusClientApp
```

## 📊 Output Example

```
================================================================================
  _____ _____ ____                  ____ _ _            _   
 / ____|_   _|  _ \                / ___| (_) ___ _ __ | |_ 
| (___   | | | |_) |_   _ ___     | |   | | |/ _ \ '_ \| __|
 \___ \  | | |  _ <| | | / __|    | |___| | |  __/ | | | |_ 
 ____) |_| |_| |_) | |_| \__ \     \____|_|_|\___|_| |_|\__|
|_____/|_____|____/ \__,_|___/                              
================================================================================
Liberty Service Integration Bus (SIBus) Client
Version: 1.0.0
Timestamp: 2026-03-17 09:00:00
================================================================================

Truststore Information:
  Path: src/main/resources/trust.p12
  Type: PKCS12
  Entries: 1
  Hostname Verification: false

================================================================================
Testing Connection to Liberty Server
================================================================================
✅ Connection successful!

================================================================================
MESSAGING ENGINES
================================================================================
============================================================
Messaging Engine: defaultME
============================================================
  ID: defaultME
  State: STARTED
  Bus Name: defaultBus
  Data Store Type: file
  Total Messages: 0
  Queues: 2
  Topic Spaces: 1

================================================================================
QUEUES
================================================================================

[1] Queue: SAMPLE.QUEUE
  ID: SAMPLE.QUEUE
  Depth: 0 / 50000
  Consumers: 0
  Producers: 0
  State: ACTIVE
  Strict Order: true
  Delivery Mode: Persistent

[2] Queue: MONITOR.QUEUE
  ID: MONITOR.QUEUE
  Depth: 0 / 10000
  Consumers: 0
  Producers: 0
  State: ACTIVE
  Strict Order: false
  Delivery Mode: Persistent

================================================================================
TOPIC SPACES
================================================================================

[1] Topic Space: SAMPLE.TOPIC.SPACE
  ID: SAMPLE.TOPIC.SPACE
  Subscriptions: 0
  Messages Published: 0
  Messages Consumed: 0
  State: ACTIVE

================================================================================
SUMMARY
================================================================================
Total Messaging Engines: 1
Total Queues: 2
Total Topic Spaces: 1
Total Messages in Queues: 0

================================================================================
Data retrieval completed at: 2026-03-17 09:00:05
================================================================================
```

## 🔍 Troubleshooting

### Issue: SSL Certificate Error

**Error:**
```
javax.net.ssl.SSLHandshakeException: PKIX path building failed
```

**Solution:**
1. Ensure the truststore file exists in `src/main/resources/trust.p12`
2. Verify the truststore password is correct
3. Check that the Liberty server certificate is imported into the truststore

### Issue: Connection Refused

**Error:**
```
Connection refused: connect
```

**Solution:**
1. Verify Liberty server is running: `$WLP_HOME/bin/server status sibusServer`
2. Check the server host and port in `application.properties`
3. Ensure firewall allows connections to port 9443

### Issue: Authentication Failed

**Error:**
```
HTTP request failed with status: 401
```

**Solution:**
1. Verify username and password in `application.properties`
2. Check Liberty server's `server.xml` for correct admin credentials
3. Ensure the user has administrator role

### Issue: Package Declaration Errors in IDE

**Error:**
```
The declared package does not match the expected package
```

**Solution:**
This is a VS Code Java extension issue. The code will compile and run correctly with Maven. To fix in IDE:
1. Close and reopen the project
2. Run `mvn clean compile` to ensure proper structure
3. Or ignore - it's a cosmetic IDE issue that doesn't affect functionality

### Enable Debug Logging

Edit `src/main/resources/logback.xml`:

```xml
<logger name="com.ibm.sibus.client" level="DEBUG" />
<logger name="org.apache.http" level="DEBUG" />
```

Check logs in `logs/sibus-client.log`

## 📝 Configuration Reference

### application.properties

| Property | Description | Default |
|----------|-------------|---------|
| `liberty.server.host` | Liberty server hostname | localhost |
| `liberty.server.port` | HTTPS port | 9443 |
| `liberty.server.protocol` | Protocol (http/https) | https |
| `liberty.server.username` | Admin username | admin |
| `liberty.server.password` | Admin password | Liberty123 |
| `ssl.truststore.path` | Path to truststore | src/main/resources/trust.p12 |
| `ssl.truststore.password` | Truststore password | Liberty123 |
| `ssl.truststore.type` | Truststore type | PKCS12 |
| `ssl.disable.hostname.verification` | Disable hostname check | true |

## 🔒 Security Notes

### Development vs Production

This configuration is for **development**. For production:

1. **Use proper SSL certificates** from a trusted CA
2. **Enable hostname verification** (`ssl.disable.hostname.verification=false`)
3. **Secure credentials** - don't store passwords in plain text
4. **Use environment variables** for sensitive data:

```bash
export LIBERTY_USERNAME=admin
export LIBERTY_PASSWORD=securePassword
```

Then modify the code to read from environment variables.

## 📚 Dependencies

- **Apache HttpClient 4.5.14** - HTTP client with SSL support
- **Gson 2.10.1** - JSON parsing
- **SLF4J 2.0.9** - Logging facade
- **Logback 1.4.11** - Logging implementation

## 🤝 Integration with Liberty Server

This client is designed to work with the `liberty-sibus-server` project. Ensure:

1. Liberty server has `restConnector-2.0` feature enabled
2. SSL is properly configured on the server
3. Admin user credentials match between server and client
4. Server's REST API is accessible at `/ibm/api`

## 📄 License

This application is provided as-is for educational and development purposes.

---

**Version**: 1.0.0  
**Last Updated**: 2026-03-17  
**Author**: IBM SIBus Team