#!/bin/bash
SSH_OPTS="-i /home/ipv4-host/.ssh/id_rsa -o StrictHostKeyChecking=no"

# Target the Host using the CAFE Prefix
TARGET="fd00:db8:cafe::192.168.50.128"

echo "[METRIC: NAT64_RTT]"
ping6 -c 4 -q $TARGET

# Start Server
ssh $SSH_OPTS -f ipv4-host@192.168.50.128 "nohup iperf3 -s -1 >/dev/null 2>&1 &"
sleep 2

echo "[METRIC: NAT64_THROUGHPUT]"
# Client connects via IPv6 (Gateway translates to IPv4)
iperf3 -6 -c $TARGET -t 5 -f m | grep "sender"
