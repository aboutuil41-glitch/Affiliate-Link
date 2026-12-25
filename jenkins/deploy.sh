# Runs on the server. Jenkins sends it over SSH with TAG set.
set -e
trap 'docker logout > /dev/null' EXIT
cd /opt/affiliatelink-docker

APP_TAG=$TAG docker compose -f compose.prod.yaml pull app
APP_TAG=$TAG docker compose -f compose.prod.yaml up -d app

for i in $(seq 40); do
    sleep 3
    if curl -sf http://localhost:8080/actuator/health/readiness; then
        sed -i "s/^APP_TAG=.*/APP_TAG=$TAG/" .env   # keep this version
        echo " $TAG is live"
        exit 0
    fi
done

echo "$TAG did not start, going back to the previous version"
docker compose -f compose.prod.yaml logs --tail=30 app
docker compose -f compose.prod.yaml up -d app   # .env still has the old tag
exit 1
