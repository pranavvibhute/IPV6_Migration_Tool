#!/bin/bash
HOST_IP="192.168.50.128"
GATEWAY_IP="192.168.50.1"

# KEY FIX: Explicitly use the generated key and disable prompts
SSH_OPTS="-i /home/ipv4-host/.ssh/id_rsa -o StrictHostKeyChecking=no"

echo "[*] Configuring 6to4 Tunneling Strategy..."

# 1. Clean up local
ip tunnel del sit1 2>/dev/null

# 2. Configure Gateway side (Local)
ip tunnel add sit1 mode sit remote $HOST_IP local $GATEWAY_IP
ip link set sit1 up
ip addr add 2002:c0a8:3201::1/64 dev sit1

# 3. Configure Host side (Remote via SSH)
# We use $SSH_OPTS here to ensure sudo works without hanging
ssh $SSH_OPTS ipv4-host@$HOST_IP "sudo ip tunnel del sit1 2>/dev/null; \
sudo ip tunnel add sit1 mode sit remote $GATEWAY_IP local $HOST_IP; \
sudo ip link set sit1 up; \
sudo ip addr add 2002:c0a8:3201::2/64 dev sit1"

echo "SUCCESS: Tunnel sit1 established between Gateway and Host."