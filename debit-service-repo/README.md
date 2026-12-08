# debit-service

Spring Boot REST service packaged as `debit-service.jar`.

## Run locally
```bash
mvn clean verify
mvn spring-boot:run
```

Port: `8082`

## Endpoints
Demo debit card and transaction REST API

Health check:
```bash
curl http://localhost:8082/actuator/health
```

## Build artifact
```bash
mvn clean package
# target/debit-service.jar
```

Use synthetic demo data only. This is a learning POC, not a production banking service.
