HE THONG DANG KY MON HOC - DE TAI NHOM 02

Yeu cau: JDK 17 tro len.

Cach chay tren Windows (CMD):
1. Mo CMD tai thu muc CourseReg.
2. Bien dich:
   javac --add-modules jdk.httpserver -encoding UTF-8 -d out src\exception\*.java src\model\*.java src\repository\*.java src\service\*.java src\utils\*.java src\main\*.java
3. Chay:
   java --add-modules jdk.httpserver -cp out main.Main
4. Mo trinh duyet tai http://localhost:8080 neu trinh duyet khong tu mo.

Du lieu duoc doc/ghi trong thu muc data. Khong xoa cac file .txt neu muon giu du lieu.

Tai khoan mau xem trong data/accounts.txt.

Kiem thu business rule:
Bien dich toan bo ma nguon (bao gom test):
   javac --add-modules jdk.httpserver -encoding UTF-8 -d out src\exception\*.java src\model\*.java src\repository\*.java src\service\*.java src\utils\*.java src\main\*.java src\test\*.java
Chay:
   java --add-modules jdk.httpserver -cp out test.RegistrationServiceTest


DEPLOY TREN RENDER (Docker)
1. Push to GitHub ca thu muc CourseReg, bao gom Dockerfile, src, web va data.
2. Tao Web Service tren Render va chon repository GitHub.
3. Root Directory: CourseReg neu Dockerfile nam trong thu muc CourseReg; neu repository root chinh la noi chua Dockerfile thi de trong.
4. Environment: Docker. Dockerfile Path: Dockerfile. Docker Context Directory: .
5. Start Command: DE TRONG (Dockerfile da co CMD).
6. Deploy. Ung dung doc cong PORT do Render cap va su dung du lieu trong /app/data.
