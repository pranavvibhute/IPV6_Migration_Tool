#!/bin/bash
# Force use of the correct key and disable interactive prompts
SSH_OPTS="-i /home/ipv4-host/.ssh/id_rsa -o StrictHostKeyChecking=no"

echo "[METRIC: DUAL_V4_RTT]"
ping -c 4 -q 192.168.50.128

# Start Server
ssh $SSH_OPTS -f ipv4-host@192.168.50.128 "nohup iperf3 -s -1 >/dev/null 2>&1 &"
sleep 2

echo "[METRIC: DUAL_THROUGHPUT]"
iperf3 -c 192.168.50.128 -t 5 -f m | grep "sender"