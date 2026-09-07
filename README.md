# 🎬 PrimeWave — OTT Streaming Platform Backend <br>

 A production-grade, scalable OTT (Over-The-Top) streaming platform backend built with Java Spring Boot. PrimeWave supports video-on-demand (VOD) content management, JWT-based authentication, subscription billing via Razorpay, adaptive HLS video streaming via AWS MediaConvert, and CloudFront-signed playback URLs.

---
## 📌 Table of Contents

- [Project Overview](#-project-overview)
- [Architecture](#-architecture)
- [Tech Stack](#-tech-stack)
- [Features](#-features)
- [Project Structure](#-project-structure)
- [Database Schema](#-database-schema)
- [Getting Started](#-getting-started)
- [Environment Configuration](#-environment-configuration)
- [API Documentation](#-api-documentation)
- [Auth Module](#1-auth-module)
- [Catalog Module](#2-catalog-module)
- [Video Module](#3-video-module)
- [Subscription Module](#4-subscription-module)
- [Playback Module](#5-playback-module)
- [Video Pipeline](#-video-pipeline)
- [Payment Flow](#-payment-flow)
- [Playback Flow](#-playback-flow)
- [Security](#-security)
- [Interview Q&A](#-interview-qa)
- [Future Enhancements](#-future-enhancements)

---

## 🎯 Project Overview

PrimeWave is a full-featured OTT backend platform — similar in architecture to Hotstar or Netflix — built for a real startup use case. It handles:

- Content management (movies, series, seasons, episodes)
- Secure user authentication with JWT
- Subscription plans and Razorpay payment integration
- Video upload → AWS transcoding → adaptive HLS streaming
- CloudFront-signed playback URLs with entitlement checks
- Watch history and resume position tracking

The architecture follows a **modular monolith** pattern — clean domain separation that can be broken into microservices as the platform scales.

---

## 🏗 Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     CLIENT (Web / Android / iOS)            │
└───────────────────────────────┬─────────────────────────────┘
                                │ HTTPS Request
                                ▼
┌─────────────────────────────────────────────────────────────┐
│                  PrimeWave Spring Boot REST API             │
│                                                             │
│  ┌──────────┐  ┌─────────┐  ┌──────────┐  ┌────────────┐    │
│  │   Auth   │  │ Catalog │  │  Video   │  │Subscription│    │
│  │  Module  │  │ Module  │  │  Module  │  │   Module   │    │
│  └──────────┘  └─────────┘  └──────────┘  └────────────┘    │
│                                                             │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              Playback Module (Core)                  │   │
│  │ Entitlement Check → Signed URL → Watch History       │   │
│  └──────────────────────────────────────────────────────┘   │
└──────────┬───────────────────┬───────────────────┬──────────┘
           │                   │                   │
           ▼                   ▼                   ▼
    ┌─────────────┐   ┌──────────────┐   ┌──────────────────┐
    │   MySQL 8   │   │   RabbitMQ   │   │   AWS Services   │
    │  Database   │   │ Message Queue│   │ S3 + MediaConvert│
    └─────────────┘   └──────────────┘   │ + CloudFront     │
                                         └────────┬─────────┘
                                                  │
                                         ┌────────▼────────┐
                                         │ Razorpay API    │
                                         │ Payment Gateway │
                                         └─────────────────┘
---


## 🛠 Tech Stack

---

| Category | Technology | Purpose |
|---|---|---|
| Language | Java 17 | Core backend language |
| Framework | Spring Boot 3.x | Application framework |
| Security | Spring Security + JWT (JJWT 0.12.6) | Auth & authorization |
| Database | MySQL 8.0 | Primary relational database |
| ORM | Spring Data JPA + Hibernate | Database interaction |
| Messaging | RabbitMQ + Spring AMQP | Async transcoding events |
| Object Storage | AWS S3 | Raw & transcoded video storage |
| Transcoding | AWS MediaConvert | HLS adaptive bitrate encoding |
| CDN | AWS CloudFront | Video delivery + signed URLs |
| Payment | Razorpay | Subscription billing |
| Build Tool | Maven | Dependency management |
| Containerization | Docker + Docker Compose | Local development |
| Code Simplification | Lombok | Boilerplate reduction |
| API Validation | Jakarta Validation | Request validation |

---

## ✨ Features

### Authentication & Authorization
- User registration and login with BCrypt password hashing
- Stateless JWT access tokens (15-minute expiry)
- Refresh token rotation (7-day expiry)
- Role-based access control: `VIEWER`, `CREATOR`, `ADMIN`
- Spring Security filter chain with public/protected route separation

### Content Catalog
- Admin CRUD for movies and series
- Seasons and episodes management for series content
- Genre management with predefined list
- Content status workflow: `DRAFT → PUBLISHED → ARCHIVED`
- Public browse API with filtering by type, genre, and keyword search
- Pagination support on all list endpoints

### Video Pipeline
- Pre-signed S3 upload URLs (video never proxied through app server)
- Async transcoding trigger via RabbitMQ
- AWS MediaConvert job creation with 3 HLS renditions (1080p, 720p, 360p)
- Adaptive bitrate HLS output stored to separate S3 bucket
- AWS EventBridge webhook for transcoding completion
- Video asset status tracking: `UPLOAD_PENDING → UPLOADED → TRANSCODING → READY / FAILED`

### Subscription & Billing
- Flexible plan management (Monthly / Yearly, SD / HD / UHD quality tiers)
- Razorpay order creation and HMAC-SHA256 signature verification
- Subscription lifecycle: `PENDING → ACTIVE → CANCELLED / EXPIRED / PAST_DUE`
- Payment recording with full audit trail
- Razorpay webhook handling for payment events and auto-renewal
- Subscription history and payment history APIs

### Playback
- Entitlement check before generating any playback URL
- CloudFront signed URL generation with configurable expiry
- HLS manifest delivery for adaptive bitrate streaming
- Watch progress tracking (updated every ~30 seconds by player)
- Resume position on re-open
- "Continue Watching" list (incomplete, ordered by last watched)
- Full paginated watch history

---

## 📁 Project Structure

```
primewave-backend/
├── src/
│   ├── main/
│   │   ├── java/com/primewave/ott/
│   │   │   ├── PrimewaveBackendApplication.java
│   │   │   │
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java        # JWT filter chain, CORS, role matchers
│   │   │   │   ├── S3Config.java              # AWS S3, S3Presigner, MediaConvert beans
│   │   │   │   └── RabbitMQConfig.java        # Queue, exchange, binding, message converter
│   │   │   │
│   │   │   ├── common/
│   │   │   │   ├── exception/
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   │   └── BadRequestException.java
│   │   │   │   └── response/
│   │   │   │       └── ApiResponse.java       # Unified API response wrapper
│   │   │   │
│   │   │   ├── auth/
│   │   │   │   ├── controller/AuthController.java
│   │   │   │   ├── service/AuthService.java
│   │   │   │   ├── service/JwtService.java
│   │   │   │   ├── filter/JwtAuthFilter.java
│   │   │   │   └── dto/                       # LoginRequest, RegisterRequest, AuthResponse
│   │   │   │
│   │   │   ├── user/
│   │   │   │   ├── entity/User.java           # Implements UserDetails
│   │   │   │   ├── entity/Role.java           # VIEWER, CREATOR, ADMIN
│   │   │   │   ├── entity/UserStatus.java     # ACTIVE, SUSPENDED, DELETED
│   │   │   │   ├── repository/UserRepository.java
│   │   │   │   └── service/CustomUserDetailsService.java
│   │   │   │
│   │   │   ├── catalog/
│   │   │   │   ├── entity/                    # Content, Season, Episode, Genre
│   │   │   │   ├── repository/                # ContentRepository, SeasonRepository, etc.
│   │   │   │   ├── service/                   # ContentService, GenreService, SeasonEpisodeService
│   │   │   │   ├── mapper/CatalogMapper.java
│   │   │   │   ├── dto/                       # ContentRequest/Response, SeasonRequest/Response, etc.
│   │   │   │   └── controller/
│   │   │   │       ├── AdminContentController.java
│   │   │   │       ├── AdminGenreController.java
│   │   │   │       └── PublicCatalogController.java
│   │   │   │
│   │   │   ├── video/
│   │   │   │   ├── entity/VideoAsset.java
│   │   │   │   ├── entity/VideoStatus.java
│   │   │   │   ├── repository/VideoAssetRepository.java
│   │   │   │   ├── service/VideoUploadService.java
│   │   │   │   ├── service/TranscodingService.java
│   │   │   │   ├── service/WebhookService.java
│   │   │   │   ├── messaging/
│   │   │   │   │   ├── TranscodingEventPublisher.java
│   │   │   │   │   └── TranscodingEventListener.java
│   │   │   │   ├── dto/                       # UploadUrlRequest/Response, TranscodingMessage
│   │   │   │   └── controller/
│   │   │   │       ├── VideoUploadController.java
│   │   │   │       └── TranscodingWebhookController.java
│   │   │   │
│   │   │   ├── subscription/
│   │   │   │   ├── entity/                    # Plan, Subscription, Payment + enums
│   │   │   │   ├── repository/                # PlanRepository, SubscriptionRepository, PaymentRepository
│   │   │   │   ├── service/
│   │   │   │   │   ├── PlanService.java
│   │   │   │   │   ├── SubscriptionService.java
│   │   │   │   │   └── RazorpayService.java
│   │   │   │   ├── mapper/SubscriptionMapper.java
│   │   │   │   ├── dto/                       # CreatePlanRequest, RazorpayOrderResponse, etc.
│   │   │   │   ├── controller/
│   │   │   │   │   ├── SubscriptionController.java
│   │   │   │   │   └── AdminPlanController.java
│   │   │   │   └── webhook/PaymentWebhookController.java
│   │   │   │
│   │   │   └── playback/
│   │   │       ├── entity/WatchHistory.java
│   │   │       ├── repository/WatchHistoryRepository.java
│   │   │       ├── service/
│   │   │       │   ├── EntitlementService.java
│   │   │       │   ├── SignedUrlService.java
│   │   │       │   ├── PlaybackService.java
│   │   │       │   └── WatchHistoryService.java
│   │   │       ├── dto/                       # PlaybackRequest/Response, WatchProgressRequest
│   │   │       └── controller/PlaybackController.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── cloudfront-private-key.pem     # CloudFront signing key (gitignored)
│   │
│   └── test/
│       └── java/com/primewave/ott/            # Mirrors main structure
│
├── docker-compose.yml
├── Dockerfile
├── pom.xml
└── README.md
```

---

## 🗄 Database Schema

### Entity Relationship Overview

```
users ──────────────────────────────────────────────────────┐
  │                                                          │
  ├──< subscriptions >──── plans                            │
  │         │                                               │
  │         └──< payments                                   │
  │                                                         │
  └──< watch_history                                        │
                                                            │
content ──< content_genres >── genres         (created by) ┘
  │
  ├──< seasons ──< episodes
  │
  └── video_assets (MOVIE)
          │
      episodes ── video_assets (EPISODE)
```

### Core Tables

```sql
-- Users & Auth
users           (id, email, password_hash, name, role, status, created_at, updated_at)
refresh_tokens  (id, user_id, token_hash, expires_at, revoked, created_at)

-- Catalog
genres          (id, name)
content         (id, title, description, type, release_year, poster_url, backdrop_url,
                 trailer_url, age_rating, status, avg_rating, created_at, updated_at)
content_genres  (content_id, genre_id)
seasons         (id, content_id, season_number, title)
episodes        (id, season_id, episode_number, title, description,
                 duration_seconds, thumbnail_url)

-- Video
video_assets    (id, content_id, episode_id, raw_s3_key, hls_manifest_url,
                 status, duration_seconds, mediaconvert_job_id, created_at, updated_at)

-- Subscription & Billing
plans           (id, name, price_paise, currency, billing_interval,
                 max_quality, max_screens, is_active, description)
subscriptions   (id, user_id, plan_id, status, current_period_start, current_period_end,
                 razorpay_order_id, razorpay_payment_id, created_at, updated_at)
payments        (id, subscription_id, amount_paise, currency, status,
                 razorpay_payment_id, razorpay_order_id, failure_reason, created_at)

-- Playback
watch_history   (id, user_id, content_id, episode_id, progress_seconds,
                 completed, last_watched_at)
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- AWS Account (S3, MediaConvert, CloudFront)
- Razorpay Account (test mode)
- IntelliJ IDEA or any Java IDE

### 1. Clone the Repository

```bash
git clone https://github.com/yourcompany/primewave-backend.git
cd primewave-backend
```

### 2. Start Local Infrastructure via Docker

```bash
# MySQL
docker run --name primewave-mysql \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=primewave_db \
  -p 3306:3306 -d mysql:8.0

# RabbitMQ
docker run --name primewave-rabbitmq \
  -p 5672:5672 -p 15672:15672 \
  -e RABBITMQ_DEFAULT_USER=guest \
  -e RABBITMQ_DEFAULT_PASS=guest \
  -d rabbitmq:3-management
```

Or use Docker Compose (runs everything together):

```bash
docker-compose up -d
```

### 3. Configure Environment

Copy `application.yml` and fill in your credentials:

```bash
cp src/main/resources/application.yml src/main/resources/application-dev.yml
```

Edit `application-dev.yml` with your AWS keys, Razorpay credentials, etc. (see [Environment Configuration](#-environment-configuration)).

### 4. Run the Application

```bash
mvn spring-boot:run
```

Or from your IDE: Run `PrimewaveBackendApplication.java`.

The server starts at: `http://localhost:8080`

### 5. Verify It's Running

```bash
curl http://localhost:8080/api/catalog/public/genres
```

Expected response:
```json
{ "success": true, "message": "Genres fetched", "data": [] }
```

---

## ⚙ Environment Configuration

```yaml
# application.yml

spring:
  application:
    name: primewave-backend
  datasource:
    url: jdbc:mysql://localhost:3306/primewave_db
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update           # Use 'validate' in production with Flyway
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

server:
  port: 8080

jwt:
  secret: ThisIsAVeryLongSecretKeyForPrimeWaveJWTSigningPurposeOnly123456
  access-token-expiration-ms: 900000        # 15 minutes
  refresh-token-expiration-ms: 604800000    # 7 days

aws:
  region: ap-south-1
  access-key: YOUR_AWS_ACCESS_KEY
  secret-key: YOUR_AWS_SECRET_KEY
  s3:
    bucket-name: primewave-videos
    presigned-url-expiration-minutes: 15
  cloudfront:
    domain: https://your-cloudfront-domain.cloudfront.net
    signed-url-expiration-minutes: 60
    key-pair-id: YOUR_CLOUDFRONT_KEY_PAIR_ID
    private-key-path: classpath:cloudfront-private-key.pem
  mediaconvert:
    endpoint: https://YOUR_ENDPOINT.mediaconvert.ap-south-1.amazonaws.com
    role-arn: arn:aws:iam::ACCOUNT_ID:role/MediaConvert_Role
    output-bucket: primewave-transcoded

razorpay:
  key-id: YOUR_RAZORPAY_KEY_ID
  key-secret: YOUR_RAZORPAY_KEY_SECRET
  webhook-secret: YOUR_RAZORPAY_WEBHOOK_SECRET
  currency: INR

rabbitmq:
  queue:
    transcoding: primewave.transcoding.queue
  exchange:
    transcoding: primewave.transcoding.exchange
  routing-key:
    transcoding: transcoding.key
```

> ⚠️ Never commit real AWS keys or Razorpay secrets to Git. Use environment variables or AWS Secrets Manager in production.

---

## 📡 API Documentation

All responses follow a unified structure:

```json
{
  "success": true | false,
  "message": "Human readable message",
  "data": { ... } | null
}
```

### Base URL
```
http://localhost:8080
```

### Authentication Header
```
Authorization: Bearer <access_token>
```

---

### 1. Auth Module

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new user |
| POST | `/api/auth/login` | Public | Login and get tokens |
| POST | `/api/auth/refresh` | Public | Refresh access token |

#### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@primewave.com",
  "password": "password123"
}
```
```json
// 201 Created
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "accessToken": "eyJhbGci...",
    "refreshToken": "eyJhbGci...",
    "tokenType": "Bearer",
    "userId": 1,
    "email": "john@primewave.com",
    "name": "John Doe",
    "role": "VIEWER"
  }
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "john@primewave.com",
  "password": "password123"
}
```
```json
// 200 OK
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGci...",
    "refreshToken": "eyJhbGci...",
    "tokenType": "Bearer",
    "userId": 1,
    "email": "john@primewave.com",
    "role": "VIEWER"
  }
}
```

#### Refresh Token
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGci..."
}
```
```json
// 200 OK — returns new access + refresh tokens
```

---

### 2. Catalog Module

#### Public Routes (No Auth Required)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/catalog/public/genres` | List all genres |
| GET | `/api/catalog/public/browse` | Browse published content |
| GET | `/api/catalog/public/{id}` | Get content detail |
| GET | `/api/catalog/public/{id}/seasons` | Get seasons for a series |

#### Browse with Filters
```http
GET /api/catalog/public/browse?type=MOVIE&genreId=1&keyword=horizon&page=0&size=20
```
```json
// 200 OK
{
  "success": true,
  "message": "Catalog fetched",
  "data": {
    "content": [
      {
        "id": 1,
        "title": "The Last Horizon",
        "type": "MOVIE",
        "releaseYear": 2024,
        "posterUrl": "https://cdn.primewave.com/posters/last-horizon.jpg",
        "ageRating": "PG-13",
        "status": "PUBLISHED",
        "avgRating": 0.0,
        "genres": [{ "id": 1, "name": "Action" }]
      }
    ],
    "totalElements": 1,
    "totalPages": 1,
    "number": 0,
    "size": 20
  }
}
```

#### Admin Routes (Require `ROLE_ADMIN`)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/admin/genres` | Create genre |
| PUT | `/api/admin/genres/{id}` | Update genre |
| DELETE | `/api/admin/genres/{id}` | Delete genre |
| POST | `/api/admin/content` | Create content |
| PUT | `/api/admin/content/{id}` | Update content |
| PATCH | `/api/admin/content/{id}/publish` | Publish content |
| PATCH | `/api/admin/content/{id}/archive` | Archive content |
| DELETE | `/api/admin/content/{id}` | Delete content |
| POST | `/api/admin/content/{id}/seasons` | Add season to series |
| POST | `/api/admin/content/seasons/{id}/episodes` | Add episode to season |
| DELETE | `/api/admin/content/seasons/{id}` | Delete season |
| DELETE | `/api/admin/content/episodes/{id}` | Delete episode |

#### Create Content (Admin)
```http
POST /api/admin/content
Authorization: Bearer <ADMIN_TOKEN>
Content-Type: application/json

{
  "title": "The Last Horizon",
  "description": "A space explorer ventures beyond known galaxies.",
  "type": "MOVIE",
  "releaseYear": 2024,
  "posterUrl": "https://cdn.primewave.com/posters/last-horizon.jpg",
  "ageRating": "PG-13",
  "genreIds": [1, 2]
}
```
```json
// 201 Created — status starts as DRAFT
{
  "success": true,
  "message": "Content created",
  "data": { "id": 1, "status": "DRAFT", ... }
}
```

---

### 3. Video Module

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/admin/video/upload-url` | Admin | Get pre-signed S3 upload URL |
| POST | `/api/admin/video/{id}/confirm-upload` | Admin | Confirm upload, trigger transcoding |
| GET | `/api/admin/video/{id}/status` | Admin | Poll video asset status |
| POST | `/api/admin/video/{id}/mark-ready` | Admin | Dev: manually mark as READY |
| POST | `/api/webhook/transcoding-complete` | Public | AWS EventBridge webhook |

#### Get Upload URL
```http
POST /api/admin/video/upload-url
Authorization: Bearer <ADMIN_TOKEN>
Content-Type: application/json

{
  "contentId": 1,
  "fileName": "the-last-horizon.mp4",
  "contentType": "video/mp4"
}
```
```json
// 200 OK
{
  "success": true,
  "message": "Upload URL generated",
  "data": {
    "videoAssetId": 1,
    "uploadUrl": "https://primewave-videos.s3.ap-south-1.amazonaws.com/raw/content/1/uuid_the-last-horizon.mp4?X-Amz-...",
    "s3Key": "raw/content/1/uuid_the-last-horizon.mp4",
    "expiresInMinutes": 15
  }
}
```

### 4. Subscription Module

#### Public Routes

| Method | Endpoint | Auth | Description |
|---     |---|---|---|
| GET | `/api/subscriptions/plans` | Public | List active plans |

#### Authenticated Routes

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/subscriptions/order` | Viewer | Create Razorpay order |
| POST | `/api/subscriptions/verify` | Viewer | Verify payment & activate |
| GET | `/api/subscriptions/me` | Viewer | Get current subscription |
| POST | `/api/subscriptions/cancel` | Viewer | Cancel subscription |
| GET | `/api/subscriptions/history` | Viewer | Subscription history |
| GET | `/api/subscriptions/payments` | Viewer | Payment history |

#### Admin Routes

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/admin/plans` | Admin | Create plan |
| GET | `/api/admin/plans` | Admin | Get all plans |
| PATCH | `/api/admin/plans/{id}/deactivate` | Admin | Deactivate plan |

#### Create Order
```http
POST /api/subscriptions/order
Authorization: Bearer <VIEWER_TOKEN>
Content-Type: application/json

{
  "planId": 1
}
```
```json
// 200 OK
{
  "success": true,
  "message": "Order created",
  "data": {
    "subscriptionId": 1,
    "razorpayOrderId": "order_XXXXXXXXXXXX",
    "razorpayKeyId": "rzp_test_XXXXXXXXX",
    "amountPaise": 19900,
    "currency": "INR",
    "planName": "PrimeWave Basic"
  }
}
```

#### Verify Payment
```http
POST /api/subscriptions/verify
Authorization: Bearer <VIEWER_TOKEN>
Content-Type: application/json

{
  "razorpayOrderId": "order_XXXXXXXXXXXX",
  "razorpayPaymentId": "pay_XXXXXXXXXXXX",
  "razorpaySignature": "HMAC_SHA256_signature"
}
```
```json
// 200 OK
{
  "success": true,
  "message": "Subscription activated",
  "data": {
    "id": 1,
    "status": "ACTIVE",
    "currentPeriodStart": "2025-01-01T10:00:00",
    "currentPeriodEnd": "2025-02-01T10:00:00",
    "plan": { "name": "PrimeWave Basic", "pricePaise": 19900 }
  }
}
```

> 💡 **Paise Note:** Razorpay uses the smallest currency unit. ₹199 = `19900` paise. Always multiply rupees × 100.

---

### 5. Playback Module

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/playback/stream` | Viewer | Get signed HLS playback URL |
| POST | `/api/playback/progress` | Viewer | Update watch progress |
| GET | `/api/playback/continue-watching` | Viewer | Continue watching list |
| GET | `/api/playback/history` | Viewer | Full watch history (paginated) |

#### Get Playback URL
```http
POST /api/playback/stream
Authorization: Bearer <VIEWER_TOKEN>
Content-Type: application/json

{
  "contentId": 1
}
```
```json
// 200 OK
{
  "success": true,
  "message": "Playback URL generated",
  "data": {
    "signedHlsUrl": "https://cdn.primewave.com/hls/content/1/index.m3u8?Expires=...&Signature=...&Key-Pair-Id=...",
    "tokenType": "CLOUDFRONT_SIGNED",
    "expiresInMinutes": 60,
    "resumeFromSeconds": 1240,
    "contentId": 1,
    "episodeId": null
  }
}
```

#### Update Watch Progress (called by player every ~30s)
```http
POST /api/playback/progress
Authorization: Bearer <VIEWER_TOKEN>
Content-Type: application/json

{
  "contentId": 1,
  "progressSeconds": 1240,
  "completed": false
}
```

#### Common Error Responses

```json
// 400 — No active subscription
{
  "success": false,
  "message": "You need an active subscription to watch this content."
}

// 400 — Video not ready
{
  "success": false,
  "message": "This content is not yet available for playback. Status: TRANSCODING"
}

// 403 — No auth token
// Spring Security returns 403 Forbidden automatically
```

## 🔐 Security

### JWT Flow
- **Access token**: 15-minute expiry, sent with every API request in `Authorization: Bearer` header
- **Refresh token**: 7-day expiry, used only to obtain new access token without re-login
- Tokens signed with HMAC-SHA256 using a strong secret key

### Role-Based Access Control

| Role | Access |
|---|---|
| `VIEWER` | Browse catalog, stream content, manage own subscription |
| `CREATOR` | (Future) Upload and manage own content |
| `ADMIN` | Full access: manage genres, content, plans, video assets |

### Route Protection Summary

| Pattern | Access |
|---|---|
| `/api/auth/**` | Public |
| `/api/catalog/public/**` | Public |
| `/api/subscriptions/plans` | Public |
| `/api/webhook/**` | Public (signature-verified) |
| `/api/admin/**` | `ROLE_ADMIN` only |
| `/api/playback/**` | Any authenticated user |
| Everything else | Authenticated |

### Payment Security
- Razorpay payment signature verified with HMAC-SHA256 before any subscription activation
- Webhook signature verified with webhook secret before processing any event
- Payments never processed without signature validation

### Video Security
- Videos served exclusively via CloudFront signed URLs (60-minute expiry)
- Raw S3 bucket is private — never directly accessible
- Pre-signed upload URLs expire in 15 minutes

## 🔮 Future Enhancements

| Feature | Description |
|---|---|
| **Notification Module** | Email alerts for subscription activation, renewal reminders, payment failures, new content |
| **Flyway Migrations** | Replace `ddl-auto: update` with versioned SQL scripts |
| **Redis Caching** | Cache homepage catalog rows, trending content, user entitlement checks |
| **Refresh Token DB Storage** | Store refresh tokens in MySQL to enable logout and "sign out all devices" |
| **DRM Integration** | Widevine/FairPlay for content protection required by major studios |
| **CloudFront Signed Cookies** | Replace signed URLs with cookies for full HLS segment protection |
| **Concurrent Stream Limiting** | Enforce `plan.maxScreens` by tracking active sessions in Redis |
| **Ratings & Reviews** | User ratings that update `content.avg_rating` |
| **Search with Elasticsearch** | Full-text catalog search at scale beyond MySQL LIKE queries |
| **Admin Dashboard Metrics** | Revenue analytics, active subscribers, content views |
| **CI/CD Pipeline** | GitHub Actions → Docker build → ECR → ECS/EC2 deployment |
| **Kubernetes Deployment** | Helm charts for production-grade orchestration |
| **Microservice Extraction** | Split video transcoding and billing into independent services |
| **Content Recommendations** | Personalized rows based on watch history |

---

## 🐳 Docker Compose

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: primewave-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: primewave_db
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  rabbitmq:
    image: rabbitmq:3-management
    container_name: primewave-rabbitmq
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
    ports:
      - "5672:5672"
      - "15672:15672"

  app:
    build: .
    container_name: primewave-app
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - rabbitmq
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/primewave_db
      SPRING_RABBITMQ_HOST: rabbitmq

volumes:
  mysql_data:
```

---

## 📄 License

This project is licensed under the MIT License. See `LICENSE` for details.

---

## 👨‍💻 Author
Ajit Kumar Sahu
sahuajitkumara@gmail.com

**PrimeWave Backend Team**
Built with ❤️ using Java Spring Boot

---

*PrimeWave — Stream Everything.*
