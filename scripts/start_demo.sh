#!/bin/bash
echo "--- RESETTING LAB ---"
docker-compose down -v
echo "--- BUILDING INFRASTRUCTURE ---"
./docker_setup.sh
echo "--- DEPLOYING SCRIPTS ---"
docker cp ./scripts/. gateway:/home/ipv4-host/
docker exec gateway bash -c "chmod +x /home/ipv4-host/*.sh && sed -i 's/\r$//' /home/ipv4-host/*.sh"
docker exec gateway bash -c "sed -i '2i export PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin' /home/ipv4-host/*.sh"
echo "--- LAUNCHING GUI ---"
java -cp ".;jsch-0.1.55.jar" Main