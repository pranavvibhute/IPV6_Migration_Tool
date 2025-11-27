# IPv6 Migration Tool

A comprehensive Java GUI application for testing and comparing IPv6 migration strategies in a containerized network environment. This tool enables network administrators and researchers to evaluate the performance characteristics of different IPv6 migration approaches including Dual-Stack, Tunneling (6to4), and NAT64 implementations.

## 🚀 Features

- **Interactive GUI Control Panel**: User-friendly interface for managing migration strategies
- **Multiple Migration Strategies**:
  - Dual-Stack (IPv4/IPv6 baseline)
  - Tunneling (6to4 implementation)
  - Kernel NAT64 translation
- **Performance Metrics**: Real-time RTT and throughput measurements
- **Containerized Test Environment**: Docker-based network simulation
- **SSH Automation**: Automated configuration and testing via SSH
- **Live Results Comparison**: Side-by-side performance comparison table

## 📋 Prerequisites

### System Requirements
- Windows 10/11 (PowerShell support)
- Java Development Kit (JDK) 8 or higher
- Docker Desktop with Docker Compose
- Network administrator privileges (for container networking)

### Dependencies
- `jsch-0.1.55.jar` - Java SSH library (included)
- Ubuntu Docker images
- Docker Compose v3.8+

## 🛠️ Installation

1. **Clone or Download the Project**
   ```bash
   git clone <repository-url>
   cd IPV6_Migration_Tool
   ```

2. **Verify Prerequisites**
   - Ensure Docker Desktop is running
   - Verify Java installation: `java -version`
   - Check Docker Compose: `docker-compose --version`

3. **Build the Application**
   ```powershell
   javac -cp ".;jsch-0.1.55.jar" Main.java
   ```

## 🚀 Quick Start

### Option 1: Automated Demo (Recommended)
```bash
./scripts/start_demo.sh
```
This script will:
- Reset the lab environment
- Build Docker infrastructure
- Deploy configuration scripts
- Launch the GUI application

### Option 2: Manual Setup
1. **Start the Container Environment**
   ```bash
   docker-compose up -d
   ./docker_setup.sh
   ```

2. **Deploy Scripts to Gateway**
   ```bash
   docker cp ./scripts/. gateway:/home/ipv4-host/
   docker exec gateway bash -c "chmod +x /home/ipv4-host/*.sh"
   ```

3. **Launch the GUI**
   ```powershell
   java -cp ".;jsch-0.1.55.jar" Main
   ```

## 🏗️ Architecture

### Network Topology
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   IPv4 Host     │    │    Gateway      │    │   IPv6 Client   │
│ 192.168.50.128  │────│ 192.168.50.1    │────│ fd00:db8:a::2   │
│                 │    │ fd00:db8:a::1   │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Container Services
- **Gateway Container**: Central router with dual-stack capabilities
- **IPv4 Host**: Legacy IPv4-only client
- **IPv6 Client**: Modern IPv6-capable client

### Migration Strategies
1. **Dual-Stack**: Native IPv4/IPv6 coexistence
2. **Tunneling (6to4)**: IPv6 over IPv4 tunnel encapsulation
3. **Kernel NAT64**: Network Address Translation between IPv6 and IPv4

## 🎮 Usage Guide

### GUI Controls
1. **Strategy Selection**: Choose migration approach via radio buttons
2. **Configure Network**: Set up the selected migration strategy
3. **Run Performance Test**: Execute RTT and throughput measurements
4. **View Results**: Compare performance metrics in real-time

### Performance Metrics
- **RTT (Round Trip Time)**: Network latency in milliseconds
- **Throughput**: Data transfer rate in Gbps/Mbps
- **Comparison Table**: Side-by-side strategy performance

### SSH Configuration
Default credentials (⚠️ **Change in production**):
- Username: `ipv4-host`
- Password: `host@ipv4`
- Gateway IP: `192.168.10.1`
- SSH Port: `22`

## 📁 Project Structure

```
IPV6_Migration_Tool/
├── Main.java                 # GUI application source
├── Main.class               # Compiled Java application
├── jsch-0.1.55.jar         # SSH library dependency
├── docker-compose.yml       # Container orchestration
├── docker_setup.sh         # Environment setup script
├── credentials.txt         # SSH credentials (if used)
├── scripts/                # Configuration and test scripts
│   ├── start_demo.sh       # Automated demo launcher
│   ├── config_dual_stack.sh    # Dual-stack configuration
│   ├── config_tunneling.sh     # Tunneling setup
│   ├── config_kernel_nat64.sh  # NAT64 configuration
│   ├── run_test_dual_stack.sh  # Dual-stack testing
│   ├── run_test_tunneling.sh   # Tunneling testing
│   └── run_test_kernel_nat64.sh # NAT64 testing
└── README.md               # This documentation
```

## 🔧 Configuration

### Network Settings
- IPv4 Network: `192.168.50.0/24`
- IPv6 Network: `fd00:db8:a::/64`
- Gateway Ports: `2222:22` (SSH access)

### SSH Connection
Update connection parameters in `Main.java`:
```java
private static final String SSH_USER = "ipv4-host";
private static final String SSH_PASSWORD = "host@ipv4";
private static final String GATEWAY_IP = "192.168.10.1";
private static final int SSH_PORT = 22;
```

## 🐛 Troubleshooting

### Common Issues

**Docker Connection Problems**
```bash
docker-compose down -v
docker system prune -f
docker-compose up -d
```

**SSH Authentication Failures**
- Verify container is running: `docker ps`
- Check SSH service: `docker exec gateway service ssh status`
- Validate credentials in `Main.java`

**Java Compilation Errors**
```powershell
# Ensure correct classpath
javac -cp ".;jsch-0.1.55.jar" Main.java

# Verify Java version
java -version
```

**GUI Not Launching**
- Check if port 2222 is available
- Verify Docker containers are healthy
- Review console output for error messages

### Debugging Commands
```bash
# Check container status
docker ps -a

# View container logs
docker logs gateway

# Interactive container access
docker exec -it gateway /bin/bash

# Network connectivity test
docker exec gateway ping 192.168.50.128
```

## 📊 Performance Analysis

The tool measures and compares:
- **RTT Baseline**: Dual-stack performance reference
- **Tunneling Overhead**: 6to4 encapsulation impact
- **Translation Latency**: NAT64 processing delay
- **Throughput Comparison**: Bandwidth efficiency across strategies

## ⚠️ Security Notes

- **Default credentials are hardcoded for demo purposes**
- **Change SSH passwords before production use**
- **Configure sudo NOPASSWD for automation scripts**
- **Use secure networks for testing**

---

**⚡ Quick Commands Reference:**
```bash
# Build and run (automated)
./scripts/start_demo.sh

# Manual compilation
javac -cp ".;jsch-0.1.55.jar" Main.java

# Manual execution  
java -cp ".;jsch-0.1.55.jar" Main

# Environment reset
docker-compose down -v && docker-compose up -d
```