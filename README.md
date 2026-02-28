<div align="center">

# ⚙️ BKJob Backend

**Hệ thống kết nối việc làm thông minh — tìm việc, ứng tuyển và tuyển dụng trong một nền tảng duy nhất.**

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-6DB33F?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-Cache-DC382D?style=flat-square&logo=redis&logoColor=white)](https://redis.io/)
[![Kafka](https://img.shields.io/badge/Kafka-Messaging-231F20?style=flat-square&logo=apachekafka)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Container-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/)
[![Elasticsearch](https://img.shields.io/badge/Elasticsearch-Search-005571?style=flat-square&logo=elasticsearch)](https://www.elastic.co/)
[![AWS S3](https://img.shields.io/badge/AWS_S3-Storage-FF9900?style=flat-square&logo=amazons3&logoColor=white)](https://aws.amazon.com/s3/)

</div>

---

## 📖 Giới thiệu

**BKJob Backend** là lớp xử lý nghiệp vụ cốt lõi của nền tảng BKJob, cung cấp RESTful API và các dịch vụ nền tảng cho phép người tìm việc và nhà tuyển dụng kết nối hiệu quả. Hệ thống được xây dựng trên Spring Boot với kiến trúc phân lớp rõ ràng, tích hợp các công nghệ hiện đại như Kafka, Redis, Elasticsearch và WebSocket.

---

## ⚡ Tech Stack

| Công nghệ | Vai trò |
|---|---|
| ☕ **Java 17** | Ngôn ngữ lập trình chính |
| 🌱 **Spring Boot 3** | Backend framework |
| 🐬 **MySQL** | Cơ sở dữ liệu quan hệ |
| 🔴 **Redis** | Cache & session management |
| 🦉 **Apache Kafka** | Message broker & event streaming |
| 🔍 **Elasticsearch** | Full-text search & gợi ý thông minh |
| 🔌 **WebSocket** | Thông báo realtime |
| 📁 **AWS S3** | Lưu trữ file & media |
| 🐳 **Docker** | Containerization |
| 📦 **Maven** | Build & dependency management |

---

## 📂 Cấu trúc thư mục

```
bkjob/
├── configuration/          # Cấu hình chung của ứng dụng (CORS, Beans, ...)
├── controller/             # Xử lý request từ client (REST Controllers)
├── dto/
│   ├── request/            # DTO nhận dữ liệu từ client
│   └── response/           # DTO trả dữ liệu về client
├── entity/                 # JPA Entities ánh xạ với bảng trong database
├── enums/                  # Các enum dùng trong toàn bộ dự án
├── exception/              # Custom exceptions & global exception handler
├── mapper/                 # Mapping giữa Entity và DTO
├── repository/             # JPA Repository interfaces
├── scheduler/              # Scheduled tasks (cron jobs)
├── security/               # Cấu hình bảo mật JWT & OAuth2
├── service/                # Business logic
├── validator/              # Custom validators & input validation
└── BkjobApplication.java   # Entry point của Spring Boot application
```

---

## 🚀 Cài đặt & Khởi chạy

### Yêu cầu hệ thống

- **Java** >= 17
- **Maven** >= 3.8.x
- **Docker** & **Docker Compose**

### Các bước cài đặt

```bash
# 1. Clone repository
git clone https://github.com/nKhanGh/BKJob-Backend.git
cd BKJob-Backend

# 2. Tạo file môi trường
cp .env.example .env
# Điền các biến môi trường cần thiết vào .env

# 3. Khởi động MySQL, Redis và các service phụ thuộc
docker-compose up -d

# 4. Build và chạy ứng dụng
mvn spring-boot:run
```

Server sẽ chạy tại: `http://localhost:8080`

### Scripts khác

```bash
mvn clean install          # Build toàn bộ project
mvn test                   # Chạy unit tests
mvn spring-boot:run        # Chạy development server
docker-compose down        # Dừng toàn bộ containers
```

---

## 🎬 Demo

<div align="center">

[![BKJob Demo Video](https://img.shields.io/badge/▶_Xem_Demo-Google_Drive-4285F4?style=for-the-badge&logo=googledrive&logoColor=white)](https://drive.google.com/file/d/1HsUuQUC2Rv0FCo01XjD0tBEtNhIiCmwv/view?usp=sharing)

> 📹 Click vào badge trên để xem video demo đầy đủ trên Google Drive.

</div>

---

## ✅ Tính năng

### 👤 Job Seeker
| Tính năng | Mô tả |
|---|---|
| 🔐 Xác thực | Đăng ký / Đăng nhập qua Email, Google, GitHub, Facebook; Quên mật khẩu |
| 👤 Hồ sơ | Tạo, xem và chỉnh sửa hồ sơ cá nhân |
| 🔍 Tìm kiếm | Tìm việc theo từ khóa, địa điểm, ngành nghề, mức lương, kinh nghiệm |
| 📨 Ứng tuyển | Nộp đơn ứng tuyển và theo dõi trạng thái đơn |
| 🔖 Lưu việc | Lưu các công việc yêu thích |
| 🤖 Gợi ý thông minh | Nhận gợi ý việc làm dựa trên hồ sơ, lịch sử tìm kiếm và hoạt động |
| 🔔 Thông báo | Nhận thông báo kết quả ứng tuyển (chấp nhận / từ chối) |
| 🚩 Báo cáo | Báo cáo Job Seeker, Recruiter hoặc tin tuyển dụng vi phạm |

### 🏢 Recruiter
| Tính năng | Mô tả |
|---|---|
| 🔐 Xác thực | Đăng ký / Đăng nhập qua Email, Google, GitHub, Facebook; Quên mật khẩu |
| 🏢 Hồ sơ công ty | Tạo, xem và chỉnh sửa profile công ty |
| 📝 Đăng tin | Tạo tin tuyển dụng với mô tả chi tiết |
| 👥 Quản lý ứng viên | Xem danh sách, lọc và tìm kiếm ứng viên đã apply |
| ✅ Xét duyệt | Chấp nhận hoặc từ chối ứng viên |
| 🔎 Tìm kiếm chủ động | Tìm kiếm Job Seeker phù hợp theo tiêu chí |
| 🚩 Báo cáo | Báo cáo Job Seeker, Recruiter hoặc tin tuyển dụng vi phạm |

### 🛡️ Admin
| Tính năng | Mô tả |
|---|---|
| ⚙️ Quản lý người dùng | Vô hiệu hóa hoặc cập nhật Job Seeker, Recruiter, Job |
| 📋 Xử lý báo cáo | Xem và xử lý report từ người dùng |
| ↩️ Hoàn tác | Khôi phục lại hành động vừa thực hiện |

### ⚙️ Hệ thống
| Tính năng | Mô tả |
|---|---|
| 🤖 AI Gợi ý | Gợi ý việc làm cho ứng viên và gợi ý ứng viên cho nhà tuyển dụng |
| 🎯 Tính điểm phù hợp | Đánh giá mức độ phù hợp dựa trên skill, kinh nghiệm, địa điểm |
| 🔔 Thông báo realtime | Thông báo tức thì qua WebSocket |
| 📧 Thông báo email | Gửi email tự động cho người dùng |
| 🔒 Bảo mật | Mã hóa thông tin nhạy cảm, kiểm soát quyền truy cập |
| 📊 Thống kê | Thống kê lượt apply, số job theo tháng / năm |

---

## 🤝 Đóng góp

Pull requests luôn được chào đón! Vui lòng mở issue trước khi thực hiện thay đổi lớn để thảo luận cùng nhóm.

---

<div align="center">

Made with 💙 by **BKJob Team**

*Integration Project · Software Technology L02 · Team 01 · 2025*

</div>