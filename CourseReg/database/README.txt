HUONG DAN MYSQL / TIDB VA THANH TOAN

1. Mo database/course_registration.sql trong MySQL Workbench hoac TiDB SQL Editor.
2. Chay toan bo script mot lan de tao database course_registration va cac bang:
   students, courses, registrations, invoices, invoice_details, payments.
3. Ung dung ket noi database bang JDBC qua cac bien moi truong:
   DB_URL      = jdbc:mysql://HOST:4000/course_registration?sslMode=VERIFY_IDENTITY&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8
   DB_USER     = tai khoan MySQL/TiDB
   DB_PASSWORD = mat khau MySQL/TiDB
4. Khong dua DB_PASSWORD vao GitHub, README, Dockerfile hoac ma nguon.
5. Khi sinh vien mo trang Hoc phi & thanh toan, ung dung tao/cap nhat hoa don trong invoices va invoice_details.
6. Khi sinh vien bam Xac nhan thanh toan, ung dung ghi payments va cap nhat invoices.status = 'PAID'.
7. Co the tra cuu:
   SELECT * FROM invoices ORDER BY invoice_id DESC;
   SELECT * FROM invoice_details ORDER BY invoice_detail_id DESC;
   SELECT * FROM payments ORDER BY payment_id DESC;
8. Thanh toan hien tai la MO PHONG. Khong co tien that duoc chuyen va khong ket noi ngan hang/cong thanh toan.

Luu y: du lieu dang ky mon hoc va dang nhap hien van doc/ghi tu cac file trong data/.
Phan hoa don va giao dich thanh toan duoc luu truc tiep trong MySQL/TiDB.
