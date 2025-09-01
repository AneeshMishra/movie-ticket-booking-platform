#!/bin/bash
set -e

echo "🚀 Building all microservices with Jib..."
for service in common-library config-service discovery-service gateway-service \
               user-service theatre-service booking-service payment-service notification-service
do
  echo "📦 Building $service ..."
  (cd $service && mvn clean install -DskipTests jib:dockerBuild)
done

echo "🐳 Starting infra + all services..."
cd infra
docker-compose up --build
