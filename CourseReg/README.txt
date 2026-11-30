HE THONG DANG KY MON HOC (Java + Web phan quyen)

1. YEU CAU MOI TRUONG
- JDK 17 tro len (khuyen nghi JDK 21/24/27).
- IntelliJ IDEA hoac lenh javac/java.

2. CHAY BANG INTELLIJ IDEA
- Giai nen ZIP.
- Mo thu muc CourseReg.
- Mo src/main/Main.java va Run.
- Truy cap http://localhost:8080 neu trinh duyet khong tu mo.

3. TAI KHOAN MAU
- Quan tri: ADMIN01 / 123@
- Sinh vien: SV001 / 123; SV002 / 123; SV003 / 123.
- Tai khoan sinh vien moi duoc tao tu dong khi Admin import, mat khau mac dinh 123.

4. HOC PHI VA THANH TOAN
- Moi lop hoc phan co hoc phi rieng (VND), duoc luu trong cot thu 13 cua data/courses.txt.
- Neu khong nhap hoc phi, he thong mac dinh 350.000 VND/tin chi.
- Sinh vien xem hoc phi tung mon va tong hoc phi tai muc "Hoc phi & thanh toan".
- Ung dung tao hoa don, luu chi tiet hoc phi vao invoices/invoice_details va luu giao dich vao payments trong MySQL/TiDB.
- Xac nhan thanh toan hien la MO PHONG: khong ket noi ngan hang, the hoac vi dien tu that. Trang thai SUCCESS chi la xac nhan trong ung dung.
- Truoc khi chay, mo database/course_registration.sql trong MySQL Workbench hoac TiDB SQL Editor va chay toan bo script.
- Ung dung su dung bien moi truong DB_URL, DB_USER, DB_PASSWORD de ket noi database. Khong ghi mat khau vao ma nguon/GitHub.
- DB_URL vi du: jdbc:mysql://HOST:4000/course_registration?sslMode=VERIFY_IDENTITY&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8
- Khi chay local, can tu cau hinh 3 bien moi truong tren may tinh.

5. DU LIEU
- data/accounts.txt: tai khoan dang nhap.
- data/students.txt: danh sach sinh vien khoi tao.
- data/courses.txt: danh sach hoc phan khoi tao.
- data/registrations.txt: dang ky khoi tao.
- data/system.dat: du lieu nhi phan duoc doc/ghi bang ObjectInputStream/ObjectOutputStream.
Neu system.dat ton tai, chuong trinh uu tien khoi phuc du lieu tu file nay. Xoa system.dat neu muon khoi tao lai tu cac file TXT.

6. CAU TRUC
- src/model: cac lop mo hinh.
- src/service: nghiep vu va validator.
- src/repository: doc/ghi va truy van du lieu.
- src/utils: tien ich, JSON, luu tru nhi phan.
- src/main: Main va WebServer.
- web: giao dien HTML/CSS/JavaScript.
- docs: bao cao, slide, class diagram va tinh huong kiem thu.

7. BIEN DICH VA CHAY BANG MAVEN (tu thu muc CourseReg)
- Cai JDK 17+ va Maven 3.9+.
- Chay: mvn clean package
- Chay: java -jar target/app.jar
- Maven tu dong tai MySQL Connector/J de ket noi MySQL/TiDB.
- Dockerfile da duoc bo sung de Render build va chay ung dung bang lenh java -jar app.jar.

8. LUU Y
- Ung dung doc cong tu bien moi truong PORT (mac dinh 8080 khi chay local).
- Bao cao va slide trong docs la ban mau; nhom can dien ten truong, giang vien, thanh vien va bo sung anh chup ket qua chay that.
- Xem docs/TestCases.txt de thuc hien kiem thu va ghi ket qua thuc te.
