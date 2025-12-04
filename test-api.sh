#!/bin/bash

# Simple test script to send API logs to the collector service
# Make sure the collector service is running on localhost:8080

COLLECTOR_URL="http://localhost:8080"

echo "Testing API Monitoring Platform..."
echo "Sending test logs to $COLLECTOR_URL"

# Send a normal API log
curl -X POST "$COLLECTOR_URL/api/logs" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "test-service",
    "endpoint": "/api/test",
    "method": "GET",
    "requestSize": 100,
    "responseSize": 500,
    "statusCode": 200,
    "timestamp": "'$(date -u +"%Y-%m-%dT%H:%M:%SZ")'",
    "latency": 150,
    "requestId": "'$(uuidgen)'"
  }'

echo -e "\n\nSending slow API log (>500ms)..."
curl -X POST "$COLLECTOR_URL/api/logs" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "test-service",
    "endpoint": "/api/slow",
    "method": "GET",
    "requestSize": 100,
    "responseSize": 500,
    "statusCode": 200,
    "timestamp": "'$(date -u +"%Y-%m-%dT%H:%M:%SZ")'",
    "latency": 750,
    "requestId": "'$(uuidgen)'"
  }'

echo -e "\n\nSending broken API log (5xx)..."
curl -X POST "$COLLECTOR_URL/api/logs" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "test-service",
    "endpoint": "/api/broken",
    "method": "GET",
    "requestSize": 100,
    "responseSize": 200,
    "statusCode": 500,
    "timestamp": "'$(date -u +"%Y-%m-%dT%H:%M:%SZ")'",
    "latency": 200,
    "requestId": "'$(uuidgen)'"
  }'

echo -e "\n\nSending rate limit hit..."
curl -X POST "$COLLECTOR_URL/api/logs/rate-limit" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "test-service",
    "endpoint": "/api/test",
    "timestamp": "'$(date -u +"%Y-%m-%dT%H:%M:%SZ")'",
    "limit": 100,
    "currentCount": 101
  }'

echo -e "\n\nTest logs sent! Check the dashboard at http://localhost:3000"

