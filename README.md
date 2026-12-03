# HƯỚNG DẪN TRIỂN KHAI COURSE REGISTRATION LÊN RENDER + TIDB CLOUD
link web https://dang-ki-mon-hoc-final01-2.onrender.com

## 1. Cấu trúc repository

Các nội dung trong ZIP này đã được đặt trực tiếp ở thư mục gốc:
- `Dockerfile`
- `pom.xml`
- `render.yaml`
- `src/`
- `web/`
- `data/`
- `database/`

Khi tải lên GitHub, hãy tải **các mục bên trong ZIP** lên thư mục gốc repository, không tạo thêm thư mục bao ngoài.

## 2. Tạo database trên TiDB Cloud

1. Mở TiDB Cloud, chọn cluster Starter đang Active.
2. Mở SQL Editor và kết nối vào cluster.
3. Mở file `database/course_registration.sql`, sao chép toàn bộ nội dung vào SQL Editor và chạy.
4. File SQL có lệnh `DROP TABLE` để tạo lại cấu trúc. Chỉ chạy trên database mới hoặc sau khi đã sao lưu dữ liệu.
5. Kiểm tra:

   ```sql
   USE course_registration;
   SHOW TABLES;
   ```

## 3. Cấu hình Render

1. Render → New → Blueprint (nếu dùng `render.yaml`) hoặc New → Web Service.
2. Chọn repository GitHub.
3. Runtime: Docker.
4. Nếu tải nội dung ZIP này trực tiếp lên **root repository**:
   - Root Directory: để trống
   - Dockerfile Path: `./Dockerfile`
   - Docker Context Directory: `.`
5. Chọn Free nếu tài khoản cho phép.
6. Trong Environment Variables thêm đúng ba biến:

   **`DB_URL`**

   ```text
   jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/course_registration?sslMode=VERIFY_IDENTITY&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8
   ```

   **`DB_USER`**

   ```text
   4XF3zqgEzs3HV4X.root
   ```

   **`DB_PASSWORD`**

   Nhập mật khẩu TiDB Cloud của bạn (không đưa mật khẩu vào GitHub hoặc chia sẻ công khai).

7. Deploy và xem Logs. Chỉ coi là triển khai thành công khi Render báo Live và log có thông báo kết nối database thành công.

## 4. Nếu giữ cấu trúc repository lồng thư mục cũ

Nếu không di chuyển các file lên root và vẫn giữ `dang-ky-mon-hoc-main/` ở trong repository, cấu hình Render phải là:
- Root Directory: `dang-ky-mon-hoc-main`
- Dockerfile Path: `./Dockerfile`
- Docker Context Directory: `.`

Đảm bảo thư mục `web/` cũng được commit và push bên trong `dang-ky-mon-hoc-main/`. Dockerfile cần thư mục này để build.

## 5. Lưu ý

- TiDB Cloud Starter dùng kết nối TLS; URL ở trên dùng `sslMode=VERIFY_IDENTITY`.
- Không lưu `DB_PASSWORD` trong source code, file SQL hoặc GitHub.
- Dữ liệu trong `data/system.dat` nằm trên filesystem của container; filesystem dịch vụ Free có thể bị thay thế khi deploy/restart. Database TiDB mới là nơi lưu dữ liệu chính.
- Nếu build thất bại, xem dòng lỗi đầu tiên trong Render → Logs → Build Logs; nếu ứng dụng chạy nhưng DB lỗi, xem Runtime Logs và kiểm tra ba biến môi trường.

