#!/bin/bash

# Script to generate SSL certificates for Liberty SIBus Server
# This creates both server keystore and truststore for SSL communication

set -e

# Configuration
SECURITY_DIR="../wlp/usr/servers/sibusServer/resources/security"
KEYSTORE_FILE="key.p12"
TRUSTSTORE_FILE="trust.p12"
CERT_FILE="liberty-server.cer"
PASSWORD="passw0rd"
VALIDITY_DAYS=3650
KEY_ALIAS="liberty-server"
DNAME="CN=localhost, OU=Liberty SIBus, O=IBM, L=Rome, ST=RM, C=IT"

echo "=========================================="
echo "Liberty SIBus SSL Certificate Generator"
echo "=========================================="
echo ""

# Create security directory if it doesn't exist
mkdir -p "$SECURITY_DIR"

# Check if keytool is available
if ! command -v keytool &> /dev/null; then
    echo "ERROR: keytool command not found. Please ensure Java JDK is installed and in PATH."
    exit 1
fi

echo "Step 1: Generating server keystore..."
# Generate server keystore with private key and self-signed certificate
keytool -genkeypair \
    -alias "$KEY_ALIAS" \
    -keyalg RSA \
    -keysize 2048 \
    -sigalg SHA256withRSA \
    -validity $VALIDITY_DAYS \
    -storetype PKCS12 \
    -keystore "$SECURITY_DIR/$KEYSTORE_FILE" \
    -storepass "$PASSWORD" \
    -keypass "$PASSWORD" \
    -dname "$DNAME" \
    -ext "SAN=dns:localhost,ip:127.0.0.1"

echo "✓ Server keystore created: $SECURITY_DIR/$KEYSTORE_FILE"
echo ""

echo "Step 2: Exporting server certificate..."
# Export the certificate from keystore
keytool -exportcert \
    -alias "$KEY_ALIAS" \
    -keystore "$SECURITY_DIR/$KEYSTORE_FILE" \
    -storepass "$PASSWORD" \
    -file "$SECURITY_DIR/$CERT_FILE" \
    -rfc

echo "✓ Server certificate exported: $SECURITY_DIR/$CERT_FILE"
echo ""

echo "Step 3: Creating truststore and importing certificate..."
# Create truststore and import the server certificate
keytool -importcert \
    -alias "$KEY_ALIAS" \
    -file "$SECURITY_DIR/$CERT_FILE" \
    -keystore "$SECURITY_DIR/$TRUSTSTORE_FILE" \
    -storepass "$PASSWORD" \
    -storetype PKCS12 \
    -noprompt

echo "✓ Truststore created: $SECURITY_DIR/$TRUSTSTORE_FILE"
echo ""

echo "Step 4: Verifying keystore contents..."
echo "--- Keystore Contents ---"
keytool -list -v -keystore "$SECURITY_DIR/$KEYSTORE_FILE" -storepass "$PASSWORD" | grep -A 5 "Alias name:"
echo ""

echo "Step 5: Verifying truststore contents..."
echo "--- Truststore Contents ---"
keytool -list -v -keystore "$SECURITY_DIR/$TRUSTSTORE_FILE" -storepass "$PASSWORD" | grep -A 5 "Alias name:"
echo ""

echo "=========================================="
echo "SSL Certificate Generation Complete!"
echo "=========================================="
echo ""
echo "Generated files:"
echo "  - Keystore:    $SECURITY_DIR/$KEYSTORE_FILE"
echo "  - Truststore:  $SECURITY_DIR/$TRUSTSTORE_FILE"
echo "  - Certificate: $SECURITY_DIR/$CERT_FILE"
echo ""
echo "Password: $PASSWORD"
echo "Alias: $KEY_ALIAS"
echo "Validity: $VALIDITY_DAYS days"
echo ""
echo "IMPORTANT: For production use, replace these self-signed certificates"
echo "with certificates from a trusted Certificate Authority (CA)."
echo ""
echo "To use with Java Swing client, copy the certificate file to the client"
echo "and import it into the client's truststore."
echo ""

# Made with Bob
