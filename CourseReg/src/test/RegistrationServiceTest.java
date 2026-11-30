package test;

import exception.RegistrationException;
import model.Course;
import model.Schedule;
import model.Student;
import repository.CourseRepository;
import repository.StudentRepository;
import service.RegistrationService;
import java.util.Arrays;

/** Kiểm thử nhanh các business rule theo đề tài nhóm 02. */
public class RegistrationServiceTest {
    private static int passed;

    public static void main(String[] args) throws Exception {
        testRegisterValidCourse();
        testUnknownCourse();
        testCourseAtCapacity();
        testScheduleConflict();
        testCreditLimit();
        testCancelNotRegisteredCourse();
        testDuplicateRegistration();
        System.out.println("KET QUA: 7/7 tinh huong kiem thu thanh cong (" + passed + " assertions).");
    }

    private static void testRegisterValidCourse() throws Exception {
        Fixture f = new Fixture(16);
        f.courses.add(course("INT101", 3, 10, 20, 2, 1, 2));
        f.service.register("SV001", "INT101");
        check(f.student.getRegistration().getTotalCredits() == 3, "Đăng ký hợp lệ phải cộng 3 tín chỉ");
        check(f.courses.findByCode("INT101").getEnrolled() == 11, "Sĩ số phải tăng sau đăng ký");
    }

    private static void testUnknownCourse() throws Exception {
        Fixture f = new Fixture(16);
        expectFailure(() -> f.service.register("SV001", "NOTFOUND"), "không tồn tại");
    }

    private static void testCourseAtCapacity() throws Exception {
        Fixture f = new Fixture(16);
        f.courses.add(course("INT102", 3, 20, 20, 2, 1, 2));
        expectFailure(() -> f.service.register("SV001", "INT102"), "đã đủ số lượng");
    }

    private static void testScheduleConflict() throws Exception {
        Fixture f = new Fixture(16);
        f.courses.add(course("INT103", 3, 0, 20, 2, 1, 3));
        f.courses.add(course("INT104", 3, 0, 20, 2, 3, 4));
        f.service.register("SV001", "INT103");
        expectFailure(() -> f.service.register("SV001", "INT104"), "Trùng lịch học");
    }

    private static void testCreditLimit() throws Exception {
        Fixture f = new Fixture(5);
        f.courses.add(course("INT105", 3, 0, 20, 2, 1, 2));
        f.courses.add(course("INT106", 3, 0, 20, 4, 1, 2));
        f.service.register("SV001", "INT105");
        expectFailure(() -> f.service.register("SV001", "INT106"), "Vượt giới hạn tín chỉ");
    }

    private static void testCancelNotRegisteredCourse() throws Exception {
        Fixture f = new Fixture(16);
        f.courses.add(course("INT107", 3, 0, 20, 2, 1, 2));
        expectFailure(() -> f.service.cancel("SV001", "INT107"), "chưa đăng ký");
    }

    private static void testDuplicateRegistration() throws Exception {
        Fixture f = new Fixture(16);
        f.courses.add(course("INT108", 3, 0, 20, 2, 1, 2));
        f.service.register("SV001", "INT108");
        expectFailure(() -> f.service.register("SV001", "INT108"), "đã đăng ký");
    }

    private static Course course(String code, int credits, int enrolled, int max, int day, int start, int end) {
        return new Course(code, code, credits, "Giảng viên", max, enrolled,
                new Schedule(Arrays.asList(day), start, end), "Lý thuyết", "", "");
    }

    private static void expectFailure(CheckedAction action, String expectedMessage) throws Exception {
        try {
            action.run();
            throw new AssertionError("Đáng lẽ phải báo lỗi: " + expectedMessage);
        } catch (RegistrationException e) {
            check(e.getMessage().contains(expectedMessage), "Thông báo lỗi không đúng: " + e.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }

    @FunctionalInterface
    private interface CheckedAction { void run() throws Exception; }

    private static class Fixture {
        final StudentRepository students = new StudentRepository();
        final CourseRepository courses = new CourseRepository();
        final Student student;
        final RegistrationService service;
        Fixture(int maxCredits) {
            student = new Student("SV001", "Nguyen Van A", "CNTT-K19", "CNTT", maxCredits, 0);
            students.add(student);
            service = new RegistrationService(students, courses);
        }
    }
}
