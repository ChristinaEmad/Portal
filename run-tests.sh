#!/bin/bash

# Test Execution Script with Language Support
# Usage: ./run-tests.sh [environment] [suite] [language]
# Examples:
#   ./run-tests.sh dev api EN
#   ./run-tests.sh prod mobile AR
#   ./run-tests.sh staging web EN

set -e

# Default values
ENV=${1:-prod}
SUITE=${2:-api}
LANGUAGE=${3:-EN}

# Validate language parameter
if [[ "$LANGUAGE" != "EN" && "$LANGUAGE" != "AR" ]]; then
    echo "❌ Invalid language: $LANGUAGE"
    echo "Valid options: EN (English), AR (Arabic)"
    exit 1
fi

echo "🚀 Starting Test Execution"
echo "Environment: $ENV"
echo "Suite: $SUITE"
echo "Language: $LANGUAGE"
echo "=================================="

# Create target directories
mkdir -p target/screenshots target/surefire-reports

# API Tests
if [[ "$SUITE" == "api" || "$SUITE" == "all" ]]; then
    echo "🔧 Running API Tests in $LANGUAGE language..."
    mvn clean test -DsuiteXmlFile=apiTest.xml -Denv=${ENV} -Dtest.language=${LANGUAGE}
fi

# Mobile Tests
if [[ "$SUITE" == "mobile" || "$SUITE" == "all" ]]; then
    echo "📱 Running Mobile Tests in $LANGUAGE language..."
    mvn clean test -DsuiteXmlFile=mobileTest.xml -Denv=${ENV} -Dtest.language=${LANGUAGE}
fi

# Web Tests
if [[ "$SUITE" == "web" || "$SUITE" == "all" ]]; then
    echo "🌐 Running Web Tests in $LANGUAGE language..."
    mvn clean test -DsuiteXmlFile=webTest.xml -Denv=${ENV} -Dtest.language=${LANGUAGE}
fi

# Contract Tests
if [[ "$SUITE" == "contract" || "$SUITE" == "all" ]]; then
    echo "📄 Running Contract Tests in $LANGUAGE language..."
    mvn clean test -DsuiteXmlFile=contractTest.xml -Denv=${ENV} -Dtest.language=${LANGUAGE}
fi

echo "✅ Test execution completed!"
echo "Environment: $ENV"
echo "Suite: $SUITE"
echo "Language: $LANGUAGE"
echo "Config File: ${ENV}.properties"
echo "Results: target/surefire-reports/"
echo "Screenshots: target/screenshots/" 