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
