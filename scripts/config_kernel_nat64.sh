#!/bin/bash
echo "[*] Configuring Kernel NAT64 (Tayga - Private Mode)..."

# 1. TUN Device Fix
if [ ! -c /dev/net/tun ]; then
    mkdir -p /dev/net
    mknod /dev/net/tun c 10 200
    chmod 666 /dev/net/tun
fi

# 2. Config File (PREFIX: fd00:db8:cafe::/96)
mkdir -p /var/db/tayga
cat <<CONF > /etc/tayga.conf
tun-device nat64
ipv4-addr 192.168.255.1
ipv6-addr fd00:db8:a::64
prefix fd00:db8:cafe::/96     
dynamic-pool 192.168.255.0/24
data-dir /var/db/tayga
CONF

# 3. Interfaces & Routes
tayga --mktun
ip link set nat64 up
ip route add 192.168.255.0/24 dev nat64
ip route add fd00:db8:cafe::/96 dev nat64 

# 4. NAT Masquerade
iptables -t nat -A POSTROUTING -s 192.168.255.0/24 -o eth0 -j MASQUERADE

# 5. Start Daemon
tayga

echo "SUCCESS: NAT64 Configured (Prefix: fd00:db8:cafe::/96)"
