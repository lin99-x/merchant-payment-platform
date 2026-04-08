# Merchant Payment Platform

A full-stack merchant payment platform with Spring Boot backend and React frontends.

## Project Structure

```
├── customer-web/           # Customer-facing storefront (React)
├── database/               # Database schemas and documentation
├── demo/                   # Docker demo configuration
└── merchant-payment-backend/  # Spring Boot backend
    ├── sky-common/         # Common utilities, exceptions, constants
    ├── sky-pojo/           # DTOs, Entities, VOs
    └── sky-server/         # Main application, controllers, services
```

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Spring Boot 3.2.5, Java 21, MyBatis |
| Database | PostgreSQL |
| Cache | Redis |
| Merchant Frontend | React 19, TypeScript, Vite, Tailwind CSS |
| Customer Frontend | React 19, TypeScript, Vite, Tailwind CSS |

## Quick Start (Docker Demo)

```bash
cd demo
docker-compose up -d
```

Services:
- http://localhost:3001 - Merchant Admin Portal
- http://localhost:3002 - Customer Storefront
- http://localhost:8081 - Backend API

## Demo Credentials

- **Merchant**: `owner@techshop.dev` / `Dev@1234!`
- **API Key**: `sk_test_techshop_api_key_001`

## Database Setup

```bash
# Apply schema
psql -U jinglin -d merchant_payment -f database/payment_schema_v2.sql

# Apply demo data
psql -U jinglin -d merchant_payment -f demo/init-demo-data.sql
```

## Development

### Backend
```bash
cd merchant-payment-backend
mvn clean install
mvn spring-boot:run
```

### Frontend
```bash
# Merchant Admin
cd customer-web
npm install
npm run dev
```

## API Documentation

Once running, visit http://localhost:8081/doc.html for Knife4j API docs.