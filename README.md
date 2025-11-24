# 🚀 Microservices Order & Payment System

Hệ thống microservices demo sử dụng Spring Boot, Kafka, PostgreSQL và Docker để xử lý đơn hàng và thanh toán theo kiến trúc Event-Driven.

## 📋 Mục lục

- [🎯 Tổng quan hệ thống](#-tổng-quan-hệ-thống)
- [💻 Yêu cầu hệ thống](#-yêu-cầu-hệ-thống)
- [🛠️ Công nghệ sử dụng](#️-công-nghệ-sử-dụng)
- [🏗️ Kiến trúc hệ thống](#️-kiến-trúc-hệ-thống)
- [🚀 Cài đặt và chạy](#-cài-đặt-và-chạy)
- [📡 API Endpoints](#-api-endpoints)
- [🧪 Kiểm tra hệ thống](#-kiểm-tra-hệ-thống)

---

## 🎯 Tổng quan hệ thống

Hệ thống bao gồm 3 microservices:

1. **Order Service** (Port 8081): Quản lý đơn hàng
2. **Restaurant Service** (Port 8083): Tự động phê duyệt đơn hàng
3. **Payment Service** (Port 8082): Xử lý thanh toán

**Event Flow:**

- Order Service tạo đơn hàng → publish `order.created` event
- Restaurant Service consume event → auto-approve → publish `order.approved`
- Payment Service consume `order.approved` → xử lý thanh toán (future)

---

## 💻 Yêu cầu hệ thống

Trước khi bắt đầu, đảm bảo máy tính của bạn đã cài đặt:

### ✅ Bắt buộc:
- **Docker Desktop** >= 20.10
  - [Download Docker Desktop cho Windows](https://www.docker.com/products/docker-desktop/)
  - [Download Docker Desktop cho Mac](https://www.docker.com/products/docker-desktop/)
- **Docker Compose** >= 2.0 (thường đi kèm với Docker Desktop)
- **Git** >= 2.30
  - [Download Git](https://git-scm.com/downloads)

### 📝 Tùy chọn (để test API):
- **cURL** hoặc **Postman**
- **Java 21** & **Maven 3.9+** (nếu muốn build local)

---

## 🛠️ Công nghệ sử dụng

| Công nghệ | Phiên bản | Mục đích |
|-----------|-----------|----------|
| Spring Boot | 3.5.7 | Backend framework |
| Java | 21 | Programming language |
| PostgreSQL | 15-alpine | Database |
| Apache Kafka | 7.5.0 | Message broker |
| Zookeeper | 7.5.0 | Kafka dependency |
| Docker | Latest | Containerization |
| Maven | 3.9+ | Build tool |

---

## 🏗️ Kiến trúc hệ thống

```
┌─────────────────┐
│   Client/API    │
└────────┬────────┘
         │
         ▼
┌──────────────────────────────────────────┐
│       Order Service (Port 8081)          │
│  ┌──────────┐         ┌─────────────┐    │
│  │   API    │ ──────► │  PostgreSQL │    │
│  └────┬─────┘         └─────────────┘    │
│       │                                   │
│       ▼                                   │
│  ┌──────────┐                             │
│  │  Kafka   │ publish order.created       │
│  │ Producer │ ────────────────────┐       │
│  └──────────┘                     │       │
└───────────────────────────────────┼───────┘
                                    │
                  ┌─────────────────┴────────────────┐
                  │                                  │
                  ▼                                  │
┌──────────────────────────────────────────┐         │
│    Restaurant Service (Port 8083)        │         │
│  ┌──────────┐                             │         │
│  │  Kafka   │ consume order.created       │         │
│  │ Consumer │                             │         │
│  └────┬─────┘                             │         │
│       │                                   │         │
│       ▼                                   │         │
│  ┌──────────────┐    ┌─────────────┐     │         │
│  │ Approval     │───►│  PostgreSQL │     │         │
│  │ Workflow     │    └─────────────┘     │         │
│  └────┬─────────┘                        │         │
│       │                                   │         │
│       ▼                                   │         │
│  ┌──────────┐                             │         │
│  │  Kafka   │ publish order.approved/     │         │
│  │ Producer │         order.rejected      │         │
│  └────┬─────┘                             │         │
└───────┼──────────────────────────────────┘         │
        │                                            │
        │                                            │
        ▼                                            │
┌──────────────────────────────────────────┐         │
│      Payment Service (Port 8082)         │         │
│  ┌──────────┐                             │         │
│  │  Kafka   │ consume order.approved      │ ◄───────┘
│  │ Consumer │                             │   (future)
│  └────┬─────┘                             │
│       │                                   │
│       ▼                                   │
│  ┌──────────┐      ┌─────────────┐       │
│  │ Payment  │ ───► │  PostgreSQL │       │
│  │ Processor│      └─────────────┘       │
│  └──────────┘                             │
└──────────────────────────────────────────┘
```

### Luồng xử lý Event-Driven

1. **Order Created**: Client gọi API tạo order → Order Service lưu DB → publish `order.created` event
2. **Order Approval**: Restaurant Service consume event → auto-approve → publish `order.approved`
3. **Payment Processing**: Payment Service consume `order.approved` → xử lý thanh toán (future implementation)
4. Sơ đồ Flow hoạt động:
  order-service: tạo order → publish order.created
    ↓
  restaurant-service: consume → validate menu → publish orderapproved/rejected
    ↓
  order-service: consume → cập nhật status (APPROVED/REJECTED)
    ↓
  payment-service: nếu APPROVED → xử lý payment

**Lưu ý**: Restaurant Service hiện tại tự động approve tất cả orders vì event `order.created` không chứa thông tin order items để validate.

---

## 🚀 Cài đặt và chạy

### Bước 1: Clone project từ GitHub

```bash
git clone https://github.com/your-username/your-repo-name.git
cd your-repo-name
```

### Bước 2: Kiểm tra cấu trúc project

```
your-repo-name/
├── docker-compose.yml
├── order-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
└── payment-service/
    ├── Dockerfile
    ├── pom.xml
    └── src/
```

### Bước 3: Khởi động Docker Desktop

- Mở **Docker Desktop** và đợi cho đến khi nó hiển thị trạng thái "Running"
- Đảm bảo Docker daemon đang chạy

### Bước 4: Build và chạy toàn bộ hệ thống

```bash
# Build và start tất cả services
docker-compose up --build -d
```

**Giải thích các tham số:**
- `--build`: Build lại Docker images
- `-d`: Chạy ở chế độ detached (background)

### Bước 5: Kiểm tra trạng thái containers

```bash
# Xem danh sách containers đang chạy
docker-compose ps

# Hoặc
docker ps
```

**Kết quả mong đợi:**
```
NAME                STATUS              PORTS
order-service       Up                  0.0.0.0:8081->8080/tcp
payment-service     Up                  0.0.0.0:8082->8082/tcp
order-postgres      Up (healthy)        0.0.0.0:5432->5432/tcp
payment-postgres    Up (healthy)        0.0.0.0:5433->5432/tcp
kafka               Up (healthy)        0.0.0.0:9092->9092/tcp
zookeeper           Up                  0.0.0.0:2181->2181/tcp
```

### Bước 6: Xem logs để kiểm tra

```bash
# Xem logs của Order Service
docker logs -f order-service

# Xem logs của Payment Service
docker logs -f payment-service

# Xem logs của Kafka
docker logs -f kafka
```

**Tín hiệu thành công:**
- Order Service: `Started OrderServiceApplication in XX seconds`
- Payment Service: `Started PaymentServiceApplication in XX seconds`
- Payment Service: `partitions assigned: [order.created-0]`

---

## 📡 API Endpoints

### Order Service (Port 8081)

#### 1. Tạo đơn hàng mới

```bash
POST http://localhost:8081/api/orders
Content-Type: application/json

{
  "customerId": "customer-123",
  "totalAmount": 99.99,
  "paymentMethod": "CREDIT_CARD"
}
```

**cURL:**

```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123",
    "totalAmount": 99.99,
    "paymentMethod": "CREDIT_CARD"
  }'
```

**Response thành công (200 OK):**

```json
{
  "id": 1,
  "customerId": "customer-123",
  "totalAmount": 99.99,
  "status": "PENDING",
  "createdAt": "2025-11-24T06:58:18.165"
}
```

#### 2. Lấy thông tin đơn hàng

```bash
GET http://localhost:8081/api/orders/{orderId}
```

**cURL:**

```bash
curl http://localhost:8081/api/orders/1
```

---

### Restaurant Service (Port 8083)

#### 1. Xem tất cả approval history

```bash
GET http://localhost:8083/api/approvals
```

**Response:**

```json
[
  {
    "id": 1,
    "orderId": 2,
    "customerId": "cust-123",
    "status": "APPROVED",
    "rejectionReason": null,
    "createdAt": "2025-11-24T06:58:18.627",
    "updatedAt": "2025-11-24T06:58:18.627"
  }
]
```

#### 2. Xem approval theo orderId

```bash
GET http://localhost:8083/api/approvals/order/{orderId}
```

**cURL:**

```bash
curl http://localhost:8083/api/approvals/order/1
```

---

## 🧪 Kiểm tra hệ thống

### Test 1: Kiểm tra luồng Event-Driven (Order → Approval)

```bash
# 1. Tạo order
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "test-customer",
    "totalAmount": 75000.0,
    "paymentMethod": "CREDIT_CARD"
  }'

# 2. Xem logs của Order Service (phải thấy "Successfully sent order.created event")
docker logs order-service --tail 20

# 3. Xem logs của Restaurant Service (phải thấy "Consumed order.created message" và "Successfully sent order.approved event")
docker logs restaurant-service --tail 20

# 4. Kiểm tra approval đã tạo
curl http://localhost:8083/api/approvals
```

**Kết quả mong đợi:**

- Order Service log: `Successfully sent order.created event for order ID: X`
- Restaurant Service log: `Successfully sent order.approved event for order: X`
- Approval API trả về record với `status: "APPROVED"`

**Lưu ý**: Tất cả orders sẽ được auto-approve vì Restaurant Service không validate order items.

### Test 2: Kiểm tra database

```bash
# Kết nối vào Order Database
docker exec -it order-postgres psql -U postgres -d orderdb

# Query orders
SELECT * FROM orders;

# Thoát
\q
```

```bash
# Kết nối vào Restaurant Database
docker exec -it restaurant-postgres psql -U postgres -d restaurantdb

# Query approvals
SELECT * FROM order_approvals;

# Thoát
\q
```

```bash
# Kết nối vào Payment Database
docker exec -it payment-postgres psql -U postgres -d paymentdb

# Query payments (nếu có table)
\dt
\q
```

### Test 3: Kiểm tra Kafka topics

```bash
# List tất cả topics
docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092

# Xem messages trong topic order.created
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order.created \
  --from-beginning

# Xem messages trong topic order.approved
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic order.approved \
  --from-beginning
```

---
