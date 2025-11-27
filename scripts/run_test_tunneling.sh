#!/bin/bash
SSH_OPTS="-i /home/ipv4-host/.ssh/id_rsa -o StrictHostKeyChecking=no"

echo "[METRIC: TUNNEL_RTT]"
ping6 -c 4 -q 2002:c0a8:3201::2

# Start Server (Listening on IPv6)
ssh $SSH_OPTS -f ipv4-host@192.168.50.128 "nohup iperf3 -s -1 -6 >/dev/null 2>&1 &"
sleep 2

echo "[METRIC: TUNNEL_THROUGHPUT]"
iperf3 -6 -c 2002:c0a8:3201::2 -t 5 -f m | grep "sender"