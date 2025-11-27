#!/bin/bash
USERNAME="ipv4-host"
PASSWORD="host@ipv4"
GATEWAY_C="gateway"
HOST_C="ipv4_host"
CLIENT_C="ipv6_client"
CONTAINERS=($GATEWAY_C $HOST_C $CLIENT_C)

# Target IP for verification (Must match your yaml)
TARGET_IP="192.168.50.128" 

echo "[*] Starting Setup (Subnet 192.168.50.x | Port 2222)..."

# 1. Clean up old mess (Crucial step)
echo "[*] Cleaning up old containers..."
docker-compose down -v >/dev/null 2>&1
docker network prune -f >/dev/null 2>&1

# 2. Start Environment
echo "[*] Bringing up Docker..."
docker-compose up -d

# 3. Wait for containers to boot
echo "[*] Waiting 20s for SSH services to initialize..."
sleep 20

# 4. Configure Containers
for CONTAINER in "${CONTAINERS[@]}"; do
    echo "    -> Configuring $CONTAINER..."
    # Install tools
    docker exec $CONTAINER bash -c "apt-get update -qq && apt-get install -y -qq openssh-server sudo iproute2 iputils-ping iperf3 iptables net-tools nano tayga" > /dev/null 2>&1
    
    # Create User & Pass
    docker exec $CONTAINER bash -c "useradd -m -s /bin/bash $USERNAME"
    docker exec $CONTAINER bash -c "echo '$USERNAME:$PASSWORD' | chpasswd"
    docker exec $CONTAINER bash -c "echo '$USERNAME ALL=(ALL) NOPASSWD:ALL' >> /etc/sudoers"
    
    # Start SSH
    docker exec $CONTAINER bash -c "mkdir -p /run/sshd"
    docker exec $CONTAINER bash -c "service ssh start"
done

# 5. Key Exchange (Gateway -> Others)
echo "[*] Exchanging SSH Keys..."
docker exec $GATEWAY_C su - $USERNAME -c "ssh-keygen -t rsa -N '' -f ~/.ssh/id_rsa"
PUB_KEY=$(docker exec $GATEWAY_C cat /home/$USERNAME/.ssh/id_rsa.pub)

for TARGET in $HOST_C $CLIENT_C $GATEWAY_C; do
    docker exec $TARGET bash -c "mkdir -p /home/$USERNAME/.ssh"
    docker exec $TARGET bash -c "echo '$PUB_KEY' >> /home/$USERNAME/.ssh/authorized_keys"
    docker exec $TARGET bash -c "chown -R $USERNAME:$USERNAME /home/$USERNAME/.ssh && chmod 600 /home/$USERNAME/.ssh/authorized_keys"
done

echo "---------------------------------------------------"
echo "Setup Complete."
echo "Gateway External Port: localhost:2222 (For Java)"
echo "Gateway Internal IP:   $(docker exec $GATEWAY_C ip -4 addr show eth0 | grep -oP '(?<=inet\s)\d+(\.\d+){3}')"
echo "Testing Internal SSH..."
if docker exec $GATEWAY_C su - $USERNAME -c "ssh -o StrictHostKeyChecking=no $USERNAME@$TARGET_IP 'echo SSH_SUCCESS'"; then
    echo "SUCCESS: Gateway can control the network."
else
    echo "FAILURE: Internal SSH failed."
fi
echo "---------------------------------------------------"