# Liberty SIBus Server with SSL Configuration

This project provides a complete Liberty server configuration for Service Integration Bus (SIBus) with SSL/TLS security enabled. It's designed to work with a Java Swing client application for monitoring and managing SIBus resources.

## 📋 Table of Contents

- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Installation](#installation)
- [SSL Certificate Generation](#ssl-certificate-generation)
- [Server Configuration](#server-configuration)
- [Starting the Server](#starting-the-server)
- [Accessing the Server](#accessing-the-server)
- [SIBus Resources](#sibus-resources)
- [Troubleshooting](#troubleshooting)
- [Security Notes](#security-notes)

## 🔧 Prerequisites

- **Java Development Kit (JDK)**: Version 8 or higher
- **IBM WebSphere Liberty**: Version 23.0.0.3 or higher
- **Operating System**: Windows, macOS, or Linux

### Required Liberty Features

The following features are configured in `server.xml`:
- `wasJmsServer-1.0` - Service Integration Bus server
- `ssl-1.0` - SSL/TLS support
- `transportSecurity-1.0` - Transport security
- `restConnector-2.0` - REST API for management
- `appSecurity-3.0` - Application security
- `monitor-1.0` - Server monitoring
- `mpMetrics-5.0` - MicroProfile Metrics

## 📁 Project Structure

```
liberty-sibus-server/
├── wlp/
│   └── usr/
│       └── servers/
│           └── sibusServer/
│               ├── server.xml                    # Main server configuration
│               ├── bootstrap.properties          # Bootstrap properties
│               └── resources/
│                   └── security/
│                       ├── key.p12              # Server keystore (generated)
│                       ├── trust.p12            # Server truststore (generated)
│                       └── liberty-server.cer   # Server certificate (generated)
├── scripts/
│   ├── generate-ssl-certificates.sh             # SSL generation script (Unix/Mac)
│   └── generate-ssl-certificates.bat            # SSL generation script (Windows)
└── README.md                                     # This file
```

## 🚀 Installation

### Step 1: Install Liberty

1. Download IBM WebSphere Liberty from [IBM's website](https://www.ibm.com/cloud/websphere-liberty) or use the Open Liberty distribution
2. Extract Liberty to your preferred location (e.g., `/opt/ibm/wlp` or `C:\IBM\wlp`)
3. Set the `WLP_HOME` environment variable:

**Unix/Mac:**
```bash
export WLP_HOME=/path/to/wlp
export PATH=$WLP_HOME/bin:$PATH
```

**Windows:**
```cmd
set WLP_HOME=C:\path\to\wlp
set PATH=%WLP_HOME%\bin;%PATH%
```

### Step 2: Copy Server Configuration

Copy the `sibusServer` directory to your Liberty installation:

```bash
cp -r wlp/usr/servers/sibusServer $WLP_HOME/usr/servers/
```

Or on Windows:
```cmd
xcopy /E /I wlp\usr\servers\sibusServer %WLP_HOME%\usr\servers\sibusServer
```

## 🔐 SSL Certificate Generation

Before starting the server, you must generate SSL certificates.

### Unix/Mac/Linux

```bash
cd scripts
./generate-ssl-certificates.sh
```

### Windows

```cmd
cd scripts
generate-ssl-certificates.bat
```

### What Gets Generated

The script creates:
- **key.p12**: Server keystore containing the private key and certificate
- **trust.p12**: Truststore containing trusted certificates
- **liberty-server.cer**: Exported server certificate (for client import)

**Default Password**: `Liberty123`

⚠️ **Important**: These are self-signed certificates for development. For production, use certificates from a trusted Certificate Authority (CA).

## ⚙️ Server Configuration

### Key Configuration Files

#### server.xml

Main server configuration including:
- HTTP/HTTPS endpoints (ports 9080/9443)
- SSL configuration with TLS 1.2
- SIBus messaging engine with queues and topics
- JMS connection factories and destinations
- REST connector for remote management
- Security configuration

#### bootstrap.properties

Bootstrap properties including:
- Default ports
- SSL keystore/truststore locations
- Admin credentials
- Performance tuning parameters

### Default Credentials

- **Username**: `admin`
- **Password**: `Liberty123` (XOR encoded in config)

### SIBus Resources

The server is pre-configured with:

**Queues:**
- `SAMPLE.QUEUE` - Sample queue with 50,000 max depth
- `MONITOR.QUEUE` - Monitoring queue with 10,000 max depth

**Topic Spaces:**
- `SAMPLE.TOPIC.SPACE` - Sample topic space

**JNDI Names:**
- `jms/SIBusConnectionFactory` - JMS connection factory
- `jms/SampleQueue` - Sample queue
- `jms/MonitorQueue` - Monitor queue
- `jms/SampleTopic` - Sample topic

## 🎯 Starting the Server

### Using Liberty Commands

**Start the server:**
```bash
$WLP_HOME/bin/server start sibusServer
```

**Stop the server:**
```bash
$WLP_HOME/bin/server stop sibusServer
```

**Check server status:**
```bash
$WLP_HOME/bin/server status sibusServer
```

**View server logs:**
```bash
tail -f $WLP_HOME/usr/servers/sibusServer/logs/messages.log
```

### Verify Server Started

Check the console output or `messages.log` for:
```
[AUDIT   ] CWWKF0011I: The sibusServer server is ready to run a smarter planet.
```

## 🌐 Accessing the Server

### HTTP Endpoints

- **HTTP**: http://localhost:9080
- **HTTPS**: https://localhost:9443

### REST API

Access the Liberty Admin Center REST API:
```
https://localhost:9443/ibm/api/
```

**Authentication**: Use admin/Liberty123

### Example REST API Calls

**Get server info:**
```bash
curl -k -u admin:Liberty123 https://localhost:9443/ibm/api/config
```

**Get messaging engine status:**
```bash
curl -k -u admin:Liberty123 https://localhost:9443/ibm/api/messaging/engines
```

### JMX Connection

For Java Swing client or JConsole:
```
service:jmx:rest://localhost:9443/IBMJMXConnectorREST
```

## 📊 SIBus Resources

### Accessing Queues via JMS

Example Java code to connect:

```java
import javax.jms.*;
import javax.naming.*;
import java.util.Properties;

Properties props = new Properties();
props.put(Context.INITIAL_CONTEXT_FACTORY, 
    "com.ibm.websphere.naming.WsnInitialContextFactory");
props.put(Context.PROVIDER_URL, "iiop://localhost:2809");

Context ctx = new InitialContext(props);
ConnectionFactory cf = (ConnectionFactory) ctx.lookup("jms/SIBusConnectionFactory");
Queue queue = (Queue) ctx.lookup("jms/SampleQueue");

Connection conn = cf.createConnection("admin", "Liberty123");
Session session = conn.createSession(false, Session.AUTO_ACKNOWLEDGE);
MessageProducer producer = session.createProducer(queue);

TextMessage message = session.createTextMessage("Hello SIBus!");
producer.send(message);

conn.close();
```

## 🔍 Troubleshooting

### Common Issues

#### 1. Server Won't Start

**Check logs:**
```bash
cat $WLP_HOME/usr/servers/sibusServer/logs/messages.log
```

**Common causes:**
- Port already in use (9080, 9443)
- Missing SSL certificates
- Incorrect file permissions

#### 2. SSL Certificate Errors

**Regenerate certificates:**
```bash
cd scripts
./generate-ssl-certificates.sh
```

**Verify certificates:**
```bash
keytool -list -v -keystore ../wlp/usr/servers/sibusServer/resources/security/key.p12 \
    -storepass Liberty123
```

#### 3. Cannot Connect to REST API

**Check if HTTPS is enabled:**
```bash
netstat -an | grep 9443
```

**Test with curl:**
```bash
curl -k -u admin:Liberty123 https://localhost:9443/ibm/api/config
```

#### 4. SIBus Messaging Engine Not Starting

**Check for:**
- Sufficient disk space for message store
- Correct permissions on server directories
- No conflicting messaging engines

**Enable detailed trace:**
Add to `bootstrap.properties`:
```properties
com.ibm.ws.logging.trace.specification=*=info:com.ibm.ws.sib.*=all
```

### Viewing Logs

**Messages log:**
```bash
tail -f $WLP_HOME/usr/servers/sibusServer/logs/messages.log
```

**Trace log:**
```bash
tail -f $WLP_HOME/usr/servers/sibusServer/logs/trace.log
```

**FFDC (First Failure Data Capture):**
```bash
ls -la $WLP_HOME/usr/servers/sibusServer/logs/ffdc/
```

## 🔒 Security Notes

### Development vs Production

This configuration is designed for **development and testing**. For production:

1. **Replace self-signed certificates** with CA-signed certificates
2. **Change default passwords** in `bootstrap.properties` and `server.xml`
3. **Use password encryption** instead of XOR encoding
4. **Enable client authentication** for SSL
5. **Restrict CORS** origins in `server.xml`
6. **Review and harden** security settings

### Password Encoding

Current passwords use XOR encoding (weak). For production, use:

```bash
$WLP_HOME/bin/securityUtility encode --encoding=aes yourPassword
```

Then update `server.xml` with the AES-encoded password.

### SSL Best Practices

1. Use TLS 1.2 or higher (configured)
2. Disable weak cipher suites
3. Regularly rotate certificates
4. Use strong passwords (16+ characters)
5. Enable certificate revocation checking

## 📚 Additional Resources

- [Liberty Documentation](https://www.ibm.com/docs/en/was-liberty)
- [Service Integration Bus](https://www.ibm.com/docs/en/was-liberty/base?topic=liberty-service-integration-bus)
- [Liberty SSL Configuration](https://www.ibm.com/docs/en/was-liberty/base?topic=liberty-ssl-repertoire)
- [JMS in Liberty](https://www.ibm.com/docs/en/was-liberty/base?topic=liberty-java-message-service)

## 📝 Next Steps

After setting up the Liberty server:

1. ✅ Generate SSL certificates
2. ✅ Start the Liberty server
3. ✅ Verify server is running
4. ✅ Test REST API access
5. 🔄 Develop Java Swing client application
6. 🔄 Configure client SSL truststore
7. 🔄 Implement SIBus monitoring features

## 📄 License

This configuration is provided as-is for educational and development purposes.

## 🤝 Support

For issues or questions:
- Check the troubleshooting section
- Review Liberty logs
- Consult IBM Liberty documentation

---

**Version**: 1.0.0  
**Last Updated**: 2026-03-16