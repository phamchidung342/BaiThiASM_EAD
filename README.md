# Travel Application - Enterprise Application Development Assignment

Ứng dụng du lịch cho phép người dùng tìm kiếm, đánh giá và chia sẻ thông tin về các địa điểm du lịch.

## Kiến trúc tổng quan

- **Backend**: Spring Boot REST API
- **Frontend**: React
- **Database**: H2 (development) / PostgreSQL (production)
- **Authentication**: JWT Token

## Cấu trúc dự án

```
BaiThiASM_EAD/
├── backend/          # Spring Boot Application
│   ├── src/
│   │   └── main/
│   │       ├── java/com/travel/
│   │       │   ├── model/      # Entity models
│   │       │   ├── repository/ # Data repositories
│   │       │   ├── service/    # Business logic
│   │       │   ├── controller/ # REST controllers
│   │       │   ├── dto/        # Data Transfer Objects
│   │       │   └── security/   # Security configuration
│   │       └── resources/
│   │           └── application.properties
│   └── pom.xml
├── frontend/         # React Application
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── context/
│   │   └── services/
│   └── package.json
└── README.md
```

## Tính năng đã triển khai

### User Stories đã hoàn thành:

1. ✅ **As a user, I want to login** - Đăng nhập/đăng xuất và bảo vệ tài nguyên
2. ✅ **As a guide, I want to add a place** - Guide có thể thêm địa điểm với hình ảnh và thông tin
3. ✅ **As a guide, I want CRUD images and information** - Guide có thể CRUD hình ảnh và thông tin
4. ✅ **As a traveler, I want to search places** - Traveller có thể tìm kiếm địa điểm, hình ảnh và thông tin
5. ✅ **As a traveler, I want to rate & comment** - Traveller có thể đánh giá và bình luận
6. ✅ **As an unregistered user, I want to register** - Người dùng chưa đăng ký có thể đăng ký

## Cài đặt và chạy ứng dụng

### Yêu cầu hệ thống

- Java 17+
- Maven 3.6+
- Node.js 16+
- npm hoặc yarn

### Backend Setup

1. Di chuyển vào thư mục backend:
```bash
cd backend
```

2. Build và chạy ứng dụng:
```bash
mvn clean install
mvn spring-boot:run
```

Backend sẽ chạy tại: `http://localhost:8080`

### Frontend Setup

1. Di chuyển vào thư mục frontend:
```bash
cd frontend
```

2. Cài đặt dependencies:
```bash
npm install
```

3. Chạy ứng dụng:
```bash
npm start
```

Frontend sẽ chạy tại: `http://localhost:3000`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Đăng ký người dùng mới
- `POST /api/auth/login` - Đăng nhập

### Places (Public)
- `GET /api/places` - Lấy danh sách tất cả địa điểm
- `GET /api/places/{id}` - Lấy chi tiết địa điểm
- `GET /api/places/search?keyword={keyword}` - Tìm kiếm địa điểm

### Places (Authenticated)
- `POST /api/places` - Tạo địa điểm mới (Guide)
- `PUT /api/places/{id}` - Cập nhật địa điểm (Guide)
- `DELETE /api/places/{id}` - Xóa địa điểm (Guide)

### Images
- `GET /api/images/place/{placeId}` - Lấy hình ảnh của địa điểm
- `GET /api/images/{id}` - Lấy chi tiết hình ảnh

### Guide Operations
- `GET /api/guides/places` - Lấy danh sách địa điểm của guide
- `POST /api/guides/places/{placeId}/images` - Thêm hình ảnh (Guide)
- `PUT /api/guides/images/{id}` - Cập nhật hình ảnh (Guide)
- `DELETE /api/guides/images/{id}` - Xóa hình ảnh (Guide)

### Comments (Authenticated)
- `GET /api/comments/place/{placeId}` - Lấy bình luận của địa điểm
- `GET /api/comments/image/{imageId}` - Lấy bình luận của hình ảnh
- `POST /api/comments` - Tạo bình luận mới
- `PUT /api/comments/{id}` - Cập nhật bình luận
- `DELETE /api/comments/{id}` - Xóa bình luận

### Ratings (Authenticated)
- `GET /api/ratings/place/{placeId}` - Lấy đánh giá của địa điểm
- `GET /api/ratings/image/{imageId}` - Lấy đánh giá của hình ảnh
- `POST /api/ratings` - Tạo/cập nhật đánh giá
- `DELETE /api/ratings/{id}` - Xóa đánh giá

## Database Schema

- **User**: id, username, password, email, role (TRAVELLER/GUIDE)
- **Place**: id, name, description, location, category, guide_id, created_at
- **Image**: id, url, caption, place_id
- **Comment**: id, content, user_id, place_id, image_id, created_at
- **Rating**: id, score (1-5), user_id, place_id, image_id, created_at

## Deployment

### Standalone Server Deployment

1. **Build Backend JAR:**
```bash
cd backend
mvn clean package
```

JAR file sẽ được tạo tại: `backend/target/travel-app-1.0.0.jar`

2. **Run Backend:**
```bash
java -jar target/travel-app-1.0.0.jar
```

3. **Build Frontend:**
```bash
cd frontend
npm run build
```

4. **Serve Frontend:**
Có thể sử dụng serve hoặc nginx:
```bash
npm install -g serve
serve -s build
```

Hoặc cấu hình Spring Boot để serve static files từ frontend build folder.

## Testing

### Test Accounts

Sau khi chạy ứng dụng, bạn có thể đăng ký tài khoản mới:
- **Guide**: Đăng ký với role "GUIDE"
- **Traveller**: Đăng ký với role "TRAVELLER"

### Test Flow

1. Đăng ký tài khoản Guide
2. Đăng nhập và vào Dashboard
3. Thêm địa điểm mới
4. Thêm hình ảnh cho địa điểm
5. Đăng xuất và đăng ký tài khoản Traveller
6. Tìm kiếm địa điểm
7. Xem chi tiết địa điểm
8. Đánh giá và bình luận

## Lưu ý

- Backend sử dụng H2 in-memory database cho development
- Để chuyển sang PostgreSQL, cập nhật `application.properties`
- JWT token được lưu trong localStorage của browser
- CORS đã được cấu hình cho frontend tại `http://localhost:3000`

## Tác giả

Enterprise Application Development Assignment
