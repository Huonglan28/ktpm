# 🚀 Microservices Order & Payment System

Hệ thống microservices demo sử dụng Spring Boot, Kafka, PostgreSQL và Docker để xử lý đơn hàng và thanh toán theo kiến trúc Event-Driven.

## 📋 Mục lục

- [Tổng quan hệ thống](#tổng-quan-hệ-thống)
- [Yêu cầu hệ thống](#yêu-cầu-hệ-thống)
- [Công nghệ sử dụng](#công-nghệ-sử-dụng)
- [Kiến trúc hệ thống](#kiến-trúc-hệ-thống)
- [Cài đặt và chạy](#cài-đặt-và-chạy)
- [API Endpoints](#api-endpoints)
- [Kiểm tra hệ thống](#kiểm-tra-hệ-thống)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Tổng quan hệ thống

Hệ thống bao gồm 2 microservices:

1. **Order Service** (Port 8081): Quản lý đơn hàng
2. **Payment Service** (Port 8082): Xử lý thanh toán

Khi một đơn hàng được tạo, Order Service sẽ publish event lên Kafka, Payment Service sẽ consume event này và xử lý thanh toán tự động.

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

### 🖥️ Cấu hình tối thiểu:
- **RAM**: 8GB trở lên (khuyến nghị 16GB)
- **Disk**: 10GB trống
- **CPU**: 4 cores trở lên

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
┌─────────────────────────────────────┐
│      Order Service (Port 8081)      │
│  ┌──────────┐      ┌─────────────┐  │
│  │   API    │ ───► │  PostgreSQL │  │
│  └────┬─────┘      └─────────────┘  │
│       │                              │
│       ▼                              │
│  ┌──────────┐                        │
│  │  Kafka   │                        │
│  │ Producer │                        │
│  └────┬─────┘                        │
└───────┼──────────────────────────────┘
        │
        │ order.created topic
        │
        ▼
┌─────────────────────────────────────┐
│     Payment Service (Port 8082)     │
│  ┌──────────┐                        │
│  │  Kafka   │                        │
│  │ Consumer │                        │
│  └────┬─────┘                        │
│       │                              │
│       ▼                              │
│  ┌──────────┐      ┌─────────────┐  │
│  │ Payment  │ ───► │  PostgreSQL │  │
│  │ Processor│      └─────────────┘  │
│  └──────────┘                        │
└─────────────────────────────────────┘
```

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
  "totalAmount": 99.99
}
```

**cURL:**
```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123",
    "totalAmount": 99.99
  }'
```

**Response thành công (200 OK):**
```json
{
  "id": 1,
  "customerId": "customer-123",
  "totalAmount": 99.99,
  "status": "PENDING",
  "createdAt": "2025-11-17T07:12:03.839"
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

## 🧪 Kiểm tra hệ thống

### Test 1: Tạo đơn hàng và kiểm tra event flow

```bash
# 1. Tạo order
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "test-customer",
    "totalAmount": 150.00
  }'

# 2. Xem logs của Order Service (phải thấy "Successfully sent order.created event")
docker logs order-service --tail 20

# 3. Xem logs của Payment Service (phải thấy "Received order.created message")
docker logs payment-service --tail 20
```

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
```

---

## 🛠️ Troubleshooting

### ❌ Vấn đề: Container không start được

**Kiểm tra:**
```bash
docker-compose logs
```

**Giải pháp:**
```bash
# Stop tất cả containers
docker-compose down

# Xóa volumes cũ
docker-compose down -v

# Build lại và start
docker-compose up --build -d
```

---

### ❌ Vấn đề: Port đã được sử dụng

**Lỗi:** `Bind for 0.0.0.0:8081 failed: port is already allocated`

**Giải pháp 1:** Dừng service đang dùng port đó

Windows:
```powershell
# Tìm process đang dùng port 8081
netstat -ano | findstr :8081

# Kill process (thay PID bằng số tìm được)
taskkill /PID <PID> /F
```

Mac/Linux:
```bash
# Tìm và kill process
lsof -ti:8081 | xargs kill -9
```

**Giải pháp 2:** Đổi port trong `docker-compose.yml`

---

### ❌ Vấn đề: Database connection failed

**Lỗi:** `Failed to configure a DataSource`

**Kiểm tra:**
```bash
# Xem logs của postgres
docker logs order-postgres
docker logs payment-postgres
```

**Giải pháp:**
```bash
# Restart databases
docker-compose restart postgres payment-postgres

# Hoặc rebuild toàn bộ
docker-compose down -v
docker-compose up --build -d
```

---

### ❌ Vấn đề: Payment Service không nhận message từ Kafka

**Kiểm tra:**
```bash
# 1. Kafka có chạy không?
docker logs kafka

# 2. Topic đã được tạo chưa?
docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092

# 3. Consumer có kết nối được không?
docker logs payment-service | grep "partitions assigned"
```

**Giải pháp:**
```bash
# Restart Kafka và services
docker-compose restart kafka order-service payment-service
```

---

### ❌ Vấn đề: Out of memory

**Lỗi:** `Cannot allocate memory`

**Giải pháp:**
1. Mở Docker Desktop
2. Settings → Resources
3. Tăng Memory lên ít nhất 8GB
4. Apply & Restart

---

## 🔄 Các lệnh hữu ích

```bash
# Dừng tất cả services
docker-compose down

# Dừng và xóa volumes (database sẽ bị xóa)
docker-compose down -v

# Restart một service cụ thể
docker-compose restart order-service

# Rebuild một service
docker-compose up --build order-service -d

# Xem logs realtime
docker-compose logs -f

# Xem logs của service cụ thể
docker logs -f order-service

# Vào shell của container
docker exec -it order-service sh

# Kiểm tra resource usage
docker stats

# Xóa tất cả containers và images (cẩn thận!)
docker system prune -a
```

---

## 📚 Tài liệu tham khảo

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
- [Docker Documentation](https://docs.docker.com/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

---

## 👥 Đóng góp

Mọi đóng góp đều được chào đón! Vui lòng:

1. Fork repository
2. Tạo branch mới (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Mở Pull Request

---

## 📝 License

Project này được phân phối dưới giấy phép MIT License.

---

## 📞 Liên hệ

Nếu có bất kỳ câu hỏi nào, vui lòng mở issue trên GitHub hoặc liên hệ qua email.

---

## ⭐ Cảm ơn

Nếu project này hữu ích, hãy cho một ⭐ trên GitHub!

---

**Made with ❤️ using Spring Boot, Kafka & Docker**
