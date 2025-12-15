# 🏠 BKJob Backend

**BKJob** là hệ thống liên kết người tìm việc và nhà tuyển dụng được xây dựng bằng **Spring + java**, phục vụ việc tìm kiếm việc làm, ứng tuyển công việc và tìm kiếm nhân viên, đáp ứng các nhu cầu việc làm trong thời đại ngày nay.

## 🚀 Công nghệ sử dụng

- 🌱️ Spring
- ☕ Java
- 🐳 Docker
- 🐬 MySQL
- 🔴 Redis
- 📦 Maven
- 🦉 Kafka
- 🔌 WebSocket
- 🔍 Elastic search
- 📁 AWS S3

---

## 📂 Cấu trúc thư mục

```bash
bkjob/
├── configuration/          # Cấu hình chung của ứng dụng
├── controller/             # Xử lí request từ client
├── dto/        
    ├── request/            # dto nhận dữ liệu từ client
    ├── response/           # dto trả dữ liệu về client
├── entity/                 # Chứa entity ứng với bảng trong db
├── enums/                  # Các enums dùng trong toàn bộ dự án
├── exception/              # Custom, handle exception
├── mapper/                 # Mapping data
├── repository/             # Các interface JPA Repository
├── scheduler/              # Các task chạy theo lịch
├── security/               # Cấu hình bảo mật JWT, OAuth2
├── service/                # Các chức năng nghiệp vụ
├── validator/              # Validator custom, check input data.
└── BkjobApplication.java   # Entry point của Spring boot application.
```

---

## 📦 Cài đặt

```bash
# Clone project
git clone https://github.com/nKhanGh/BKJob-Backend.git
cd BKJob-Backend

# Tạo mySql + redis container
docker-compose up -d

# Chạy dev
mvn spring-boot:run
```

---

## 🧪 Các tính năng đã có

(Đang cập nhật)_

---

> Made with 💙 by BKJob Team - Integration Project - Software Technology L02 - Team 01 - 2025