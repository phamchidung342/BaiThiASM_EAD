# Hướng dẫn chạy nhanh

## Bước 1: Chạy Backend

```bash
cd backend
mvn spring-boot:run
```

Backend sẽ chạy tại: http://localhost:8080

## Bước 2: Chạy Frontend (Terminal mới)

```bash
cd frontend
npm install
npm start
```

Frontend sẽ chạy tại: http://localhost:3000

## Bước 3: Sử dụng ứng dụng

1. Mở trình duyệt và truy cập: http://localhost:3000
2. Đăng ký tài khoản Guide
3. Đăng nhập và vào Dashboard để thêm địa điểm
4. Đăng xuất và đăng ký tài khoản Traveller
5. Tìm kiếm và xem địa điểm
6. Đánh giá và bình luận

## Lưu ý

- Đảm bảo Java 17+ và Maven đã được cài đặt
- Đảm bảo Node.js 16+ đã được cài đặt
- Backend sử dụng H2 in-memory database (dữ liệu sẽ mất khi restart)

