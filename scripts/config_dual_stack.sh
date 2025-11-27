#!/bin/bash
# Reset iptables
echo "[*] Configuring Dual-Stack (Baseline)..."

# Note: IP Forwarding is already handled by Docker Compose.

# Flush old rules/tunnels
iptables -F
iptables -t nat -F
ip tunnel del sit1 2>/dev/null
service tayga stop 2>/dev/null

# Basic Masquerade (allows containers to talk cleanly)
iptables -t nat -A POSTROUTING -o eth0 -j MASQUERADE

echo "SUCCESS: Dual-Stack configuration active."
exit 0