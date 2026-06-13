# 🎓 HỆ THỐNG QUẢN LÝ GIÁO DỤC (EMS) - BACKEND

## 📖 Giới thiệu

Education Management System (EMS) là hệ thống quản lý giáo dục được xây dựng nhằm hỗ trợ quản lý sinh viên, giảng viên, học phí và các hoạt động đào tạo trong nhà trường.

Repository này chứa toàn bộ Backend API được phát triển bằng Spring Boot, cung cấp các dịch vụ dữ liệu cho ứng dụng Web Frontend.

---

## 🎯 Mục tiêu

* Quản lý thông tin sinh viên
* Quản lý giảng viên
* Quản lý học phí
* Quản lý kết quả học tập
* Phân quyền người dùng
* Cung cấp RESTful API cho Frontend

---

## 🏗️ Kiến trúc hệ thống

```text
Frontend (React + Vite)
          │
          ▼
REST API (Spring Boot)
          │
          ▼
Business Layer
          │
          ▼
Repository Layer
          │
          ▼
MySQL Database
```

---

## ✨ Chức năng chính

### 👨‍🎓 Sinh viên

* Xem hồ sơ cá nhân
* Xem kết quả học tập
* Xem thông tin học phí
* Cập nhật thông tin cá nhân

### 👨‍🏫 Giảng viên

* Quản lý sinh viên
* Theo dõi kết quả học tập
* Cập nhật thông tin học tập

### 💰 Kế toán

* Quản lý học phí
* Theo dõi thanh toán
* Quản lý công nợ sinh viên

### 🛠️ Quản trị viên

* Quản lý người dùng
* Quản lý tài khoản
* Quản lý dữ liệu hệ thống
* Phân quyền truy cập

---

## 🚀 Công nghệ sử dụng

### Backend

* Java
* Spring Boot
* Spring MVC
* Spring Data JPA
* Spring Security
* RESTful API

### Database

* MySQL

### Build Tool

* Maven

### Authentication

* JWT Authentication
* Role Based Authorization

---

## 📂 Cấu trúc dự án

```text
src/
│
├── main/
│   ├── java/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   ├── dto/
│   │   ├── config/
│   │   └── security/
│   │
│   └── resources/
│       ├── application.yml
│       └── static/
│
└── test/
```

---

## 🔐 Phân quyền hệ thống

| Vai trò    | Quyền                        |
| ---------- | ---------------------------- |
| ADMIN      | Quản lý toàn bộ hệ thống     |
| TEACHER    | Quản lý sinh viên và học tập |
| STUDENT    | Tra cứu thông tin cá nhân    |
| ACCOUNTANT | Quản lý học phí              |

---

## ⚙️ Cài đặt

### Clone source

```bash
git clone https://github.com/ThienAn242005/BE_SMS.git
```

### Cấu hình Database

Trong file:

```text
src/main/resources/application.properties
```

Cập nhật:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ems_db
spring.datasource.username=root
spring.datasource.password=your_password
```

---

### Build Project

```bash
mvn clean install
```

### Run Project

```bash
mvn spring-boot:run
```

---

## 📡 API

Ví dụ:

### Authentication

```http
POST /api/auth/login
POST /api/auth/register
```

### Student

```http
GET /api/students
GET /api/students/{id}
PUT /api/students/{id}
```

### Teacher

```http
GET /api/teachers
POST /api/teachers
```

### Payment

```http
GET /api/payments
POST /api/payments
```

---

## 🔮 Hướng phát triển

* Quản lý môn học
* Quản lý lớp học
* Đăng ký học phần
* Quản lý lịch học
* Quản lý lịch thi
* Thông báo thời gian thực
* Chat nội bộ
* Mobile Application
* AI hỗ trợ phân tích học tập

---

## 👨‍💻 Tác giả

**Lê Võ Thiên Ân**

GitHub: https://github.com/ThienAn242005

---

## 📄 Giấy phép

Dự án được phát triển phục vụ mục đích học tập, nghiên cứu và xây dựng portfolio cá nhân.
