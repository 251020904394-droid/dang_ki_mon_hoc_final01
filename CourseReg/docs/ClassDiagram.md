# Class Diagram – Hệ thống đăng ký môn học

```mermaid
classDiagram
    class User { <<abstract>> -String id -String name +getRole()* }
    class Student { -String className -String major -int maxCredits -Registration registration }
    class Lecturer { -String department }
    class Admin
    class Registrable { <<interface>> +hasSlot() +addStudent() +removeStudent() }
    class Course { -String code -String name -int credits -long tuitionFee -Schedule schedule }
    class Schedule { -List~Integer~ days -int startPeriod -int endPeriod }
    class Registration { -String studentId -List~RegistrationDetail~ details }
    class RegistrationDetail { -Course course }
    class CourseValidator { <<interface>> +validate(Student, Course) }
    User <|-- Student
    User <|-- Lecturer
    User <|-- Admin
    Registrable <|.. Course
    Student "1" --> "1" Registration
    Registration "1" --> "many" RegistrationDetail
    RegistrationDetail --> Course
    Course --> Schedule
    class Invoice { -long invoiceId -long totalAmount -String status }
    class InvoiceDetail { -long tuitionFee -int credits }
    class Payment { -long amount -String method -String status }
    class PaymentRepository { +getOrCreateInvoice(Student) +pay(invoiceId, studentId, method) +historyJson(studentId) }
    class Database { +getConnection() }
    Student "1" --> "many" Invoice
    Invoice "1" --> "many" InvoiceDetail
    Invoice "1" --> "many" Payment
    InvoiceDetail --> Course
    PaymentRepository --> Database
    PaymentRepository --> Invoice
    PaymentRepository --> Payment
    CourseValidator <|.. CapacityValidator
    CourseValidator <|.. DuplicateValidator
    CourseValidator <|.. CreditLimitValidator
    CourseValidator <|.. ScheduleConflictValidator
```


Phần hóa đơn và giao dịch được lưu bằng JDBC trong MySQL/TiDB qua `PaymentRepository`; cấu hình kết nối lấy từ `DB_URL`, `DB_USER`, `DB_PASSWORD`. Dữ liệu đăng ký môn học hiện vẫn được lưu trong các tệp `data/*.txt` và `data/system.dat`.
