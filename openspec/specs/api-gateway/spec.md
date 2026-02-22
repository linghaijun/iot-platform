# api-gateway Specification

## Purpose
IoT 平台 API 网关，提供统一的 API 入口，负责请求路由、认证、限流和 CORS 处理。

## Requirements
### Requirement: API Gateway Routing
The API Gateway SHALL route incoming requests to appropriate backend services.

#### Scenario: Route request to service
- **WHEN** client sends request to API Gateway with valid path
- **THEN** Gateway routes request to corresponding backend service
- **AND** response is returned to client

#### Scenario: Route to non-existent service
- **WHEN** client requests non-existent API path
- **THEN** Gateway returns 404 Not Found
- **AND** error message indicates valid paths

### Requirement: Authentication
The API Gateway SHALL enforce authentication on protected routes.

#### Scenario: Valid authentication
- **WHEN** client provides valid JWT token in Authorization header
- **THEN** request is forwarded to backend service
- **AND** user identity is passed in request headers (X-User-Id, X-Username)

#### Scenario: Invalid or missing token
- **WHEN** client provides invalid or missing JWT token
- **THEN** Gateway returns 401 Unauthorized
- **AND** error message indicates authentication required

### Requirement: Rate Limiting
The API Gateway SHALL enforce rate limiting to prevent abuse.

#### Scenario: Rate limit within quota
- **WHEN** client makes request within rate limit (100 requests/second)
- **THEN** request is processed normally
- **AND** response includes rate limit headers (X-RateLimit-Limit, X-RateLimit-Remaining)

#### Scenario: Rate limit exceeded
- **WHEN** client exceeds rate limit
- **THEN** Gateway returns 429 Too Many Requests
- **AND** Retry-After header indicates when to retry

### Requirement: Request Validation
The API Gateway SHALL validate incoming requests before forwarding.

#### Scenario: Valid request format
- **WHEN** client sends request with valid format
- **THEN** request is forwarded to backend

#### Scenario: Invalid request format
- **WHEN** client sends request with invalid format or missing required fields
- **THEN** Gateway returns 400 Bad Request
- **AND** error describes validation failure

### Requirement: API Versioning
The API Gateway SHALL support API versioning through URL path.

#### Scenario: Versioned API request
- **WHEN** client requests `/api/v1/devices`
- **THEN** request is routed to v1 service

#### Scenario: Invalid API version
- **WHEN** client requests unsupported API version
- **THEN** Gateway returns 400 Bad Request
- **AND** message indicates supported versions

### Requirement: CORS Support
The API Gateway SHALL handle Cross-Origin Resource Sharing (CORS).

#### Scenario: Cross-origin request
- **WHEN** browser sends OPTIONS preflight request
- **THEN** Gateway returns CORS headers
- **AND** actual request is processed if origin is allowed
