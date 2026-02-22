# spring-cloud-gateway Specification

## Purpose
Spring Cloud Gateway 服务，作为 IoT 平台的统一 API 网关，提供请求路由、认证、限流等功能。

## Requirements
### Requirement: Service Routing
The Spring Cloud Gateway SHALL route incoming requests to appropriate backend services based on URL path patterns.

#### Scenario: Route to auth service
- **WHEN** client sends request to `/api/auth/login`
- **THEN** Gateway routes request to iot-auth service at port 8085
- **AND** response is returned to client

#### Scenario: Route to device service
- **WHEN** client sends request to `/api/device/**`
- **THEN** Gateway routes request to iot-device service at port 8081

#### Scenario: Route to data service
- **WHEN** client sends request to `/api/data/**`
- **THEN** Gateway routes request to iot-data service at port 8082

#### Scenario: Route to alert service
- **WHEN** client sends request to `/api/alert/**`
- **THEN** Gateway routes request to iot-alert service at port 8087

#### Scenario: Route to point service
- **WHEN** client sends request to `/api/point/**`
- **THEN** Gateway routes request to iot-point service at port 8083

#### Scenario: Unknown route
- **WHEN** client requests non-configured API path
- **THEN** Gateway returns 404 Not Found

### Requirement: JWT Authentication Filter
The Spring Cloud Gateway SHALL validate JWT tokens on protected routes and pass user identity to backend services.

#### Scenario: Valid token on protected route
- **WHEN** client provides valid JWT token in Authorization header
- **THEN** request is forwarded to backend service
- **AND** user identity headers (X-User-Id, X-Username) are added to request

#### Scenario: Invalid token on protected route
- **WHEN** client provides invalid or expired JWT token
- **THEN** Gateway returns 401 Unauthorized
- **AND** response body contains error message

#### Scenario: Missing token on protected route
- **WHEN** client accesses protected route without Authorization header
- **THEN** Gateway returns 401 Unauthorized

#### Scenario: Whitelist route bypass
- **WHEN** client accesses whitelist route (`/api/auth/login`, `/api/auth/register`, `/api/auth/refresh`)
- **THEN** request is forwarded without JWT validation

### Requirement: Rate Limiting
The Spring Cloud Gateway SHALL enforce rate limiting based on client IP address.

#### Scenario: Request within rate limit
- **WHEN** client makes request within rate limit (100 requests/second)
- **THEN** request is processed normally
- **AND** response includes rate limit headers

#### Scenario: Rate limit exceeded
- **WHEN** client exceeds rate limit
- **THEN** Gateway returns 429 Too Many Requests
- **AND** response includes Retry-After header

### Requirement: CORS Configuration
The Spring Cloud Gateway SHALL handle Cross-Origin Resource Sharing for frontend applications.

#### Scenario: CORS preflight request
- **WHEN** browser sends OPTIONS preflight request
- **THEN** Gateway returns CORS headers (Access-Control-Allow-Origin, Access-Control-Allow-Methods, Access-Control-Allow-Headers)

#### Scenario: CORS actual request
- **WHEN** browser sends cross-origin request with valid origin
- **THEN** Gateway processes request and returns CORS headers

### Requirement: Request Logging
The Spring Cloud Gateway SHALL log all incoming requests for monitoring and debugging.

#### Scenario: Log incoming request
- **WHEN** client sends request to Gateway
- **THEN** Gateway logs request method, path, client IP, and timestamp

#### Scenario: Log response
- **WHEN** Gateway receives response from backend service
- **THEN** Gateway logs response status code and processing time

### Requirement: Health Check Endpoint
The Spring Cloud Gateway SHALL provide health check endpoint for monitoring.

#### Scenario: Health check request
- **WHEN** monitoring system requests `/actuator/health`
- **THEN** Gateway returns health status with HTTP 200
