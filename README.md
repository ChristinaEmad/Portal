# 🚀 Test Automation Framework

A comprehensive test automation framework with complete API, Web, Mobile, and Contract testing capabilities.

## ⚡ Quick Start

### Run Tests Immediately
```bash
# Local execution (using your existing setup)
./run-tests.sh dev mobile

# Full testing suite
./run-tests.sh staging all

# Production testing
./run-tests.sh prod all
```

## 📚 Complete Documentation

Testing framework with clean, integrated configuration system supporting multiple environments and test types.

## 🎮 Common Commands

```bash
# Development
./run-tests.sh dev mobile      # Fast local mobile testing
./run-tests.sh dev api         # Quick API validation

# Testing
./run-tests.sh staging all     # Full staging suite
./run-tests.sh dev web         # Web testing

# Production
./run-tests.sh prod all        # Production testing pipeline

# Custom configurations with language support
./run-tests.sh dev api EN      # English language
./run-tests.sh staging web AR  # Arabic language
```

## 🏗️ Framework Features

### ✅ Complete Test Coverage
- **API Testing**: REST API validation and performance
- **Web Testing**: Cross-browser UI automation  
- **Mobile Testing**: Android/iOS with existing Pixel_9_Pro emulator
- **Contract Testing**: API contract validation

### ✅ Environment Support
- **Development**: Fast iteration and debugging
- **Staging**: Integration testing and validation
- **Production**: Reliable CI/CD execution

### ✅ Advanced Features
- **Parallel Execution**: Configurable thread counts
- **Multi-language Support**: English and Arabic test execution

## 📁 Project Structure

```
├── src/main/resources/config/      # ⚙️ Configuration files
│   ├── dev.properties             # Development environment
│   ├── staging.properties         # Staging environment
│   └── prod.properties            # Production environment
├── src/main/resources/             # Resources
├── run-tests.sh                    # 🚀 Unified execution script
└── templates/                      # 📋 Pipeline templates
```

## 🎯 Integration Philosophy

This framework provides a comprehensive testing solution:

- **Preserves**: All existing classes, configurations, and workflows
- **Enables**: Multi-environment testing with clean configuration
- **Maintains**: Your existing Pixel_9_Pro emulator and mobile setup
- **Supports**: Multiple languages and test types

## 🚦 Getting Started

Ready to test immediately:
```bash
# Quick API testing
./run-tests.sh dev api

# Full mobile testing
./run-tests.sh dev mobile

# Full test suite
./run-tests.sh staging all
```

## 🛠️ Framework Overview

**Clean Configuration Architecture:**
- 3 environment files (dev, staging, prod)
- Zero configuration duplication
- Multi-language support (EN/AR)

## 📋 Summary

**✅ Configuration Setup Complete:**
- **Clean, maintainable architecture** ready for production
- **Multi-language support** for English and Arabic
- **Environment-specific configurations** for dev, staging, and production

---

## 📁 Configuration Structure

```
src/main/resources/
├── config/
│   ├── dev.properties           # Development environment
│   ├── staging.properties       # Staging environment  
│   └── prod.properties          # Production environment
└── logback.xml                  # Logging configuration
```

## 🌐 Language Support

The framework supports both English and Arabic testing:
- **EN**: English language execution
- **AR**: Arabic language execution

Example: `./run-tests.sh staging mobile AR` 