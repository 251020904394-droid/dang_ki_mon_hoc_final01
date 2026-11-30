package service;

import exception.RegistrationException;
import model.*;
import repository.*;
import java.util.*;

/** Quản lý dữ liệu: thêm/xóa môn học và sinh viên, nhập hàng loạt, tải lại file. */
public class AdminService {
    /** Kết quả nhập hàng loạt. */
    public static class ImportResult {
        public final int added;
        public final List<String> errors;
        public ImportResult(int added, List<String> errors) { this.added = added; this.errors = errors; }
    }

    private final CourseRepository courseRepo;
    private final StudentRepository studentRepo;
    private final RegistrationRepository regRepo;
    private final AccountRepository accountRepo;
    private final String coursesFile, studentsFile, regFile, accountsFile;

    public AdminService(CourseRepository cr, StudentRepository sr, RegistrationRepository rr, AccountRepository ar,
                        String coursesFile, String studentsFile, String regFile, String accountsFile) {
        this.courseRepo = cr; this.studentRepo = sr; this.regRepo = rr; this.accountRepo = ar;
        this.coursesFile = coursesFile; this.studentsFile = studentsFile;
        this.regFile = regFile; this.accountsFile = accountsFile;
    }

    public ImportResult importCourses(String text) {
        List<String> errors = new ArrayList<>();
        int added = 0, lineNo = 0;
        for (String raw : text.split("\\R")) {
            lineNo++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                Course c = CourseRepository.parseLine(line);
                if (courseRepo.findByCode(c.getCode()) != null)
                    throw new IllegalArgumentException("Mã môn " + c.getCode() + " đã tồn tại.");
                courseRepo.add(c);
                added++;
            } catch (IllegalArgumentException e) {
                errors.add("Dòng " + lineNo + ": " + e.getMessage());
            }
        }
        if (added > 0) courseRepo.save(coursesFile);
        return new ImportResult(added, errors);
    }

    public ImportResult importStudents(String text) {
        List<String> errors = new ArrayList<>();
        int added = 0, lineNo = 0;
        for (String raw : text.split("\\R")) {
            lineNo++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                Student s = StudentRepository.parseLine(line);
                if (studentRepo.findById(s.getId()) != null)
                    throw new IllegalArgumentException("Mã sinh viên " + s.getId() + " đã tồn tại.");
                studentRepo.add(s);
                accountRepo.addAndSave(accountsFile, s.getId(), "123", s.getId());
                added++;
            } catch (IllegalArgumentException e) {
                errors.add("Dòng " + lineNo + ": " + e.getMessage());
            }
        }
        if (added > 0) studentRepo.save(studentsFile);
        return new ImportResult(added, errors);
    }

    /** Xóa môn học và gỡ môn đó khỏi phiếu đăng ký của mọi sinh viên. */
    public void deleteCourse(String code) throws RegistrationException {
        Course c = courseRepo.findByCode(code);
        if (c == null) throw new RegistrationException("Môn học '" + code + "' không tồn tại.");
        for (Student s : studentRepo.findAll()) s.getRegistration().remove(c.getCode());
        courseRepo.remove(c.getCode());
        courseRepo.save(coursesFile);
        regRepo.save(regFile, studentRepo);
    }

    /** Xóa sinh viên và trả lại chỗ ở các môn họ đã đăng ký. */
    public void deleteStudent(String id) throws RegistrationException {
        Student s = studentRepo.findById(id);
        if (s == null) throw new RegistrationException("Sinh viên '" + id + "' không tồn tại.");
        for (RegistrationDetail d : s.getRegistration().getDetails()) d.getCourse().removeStudent();
        studentRepo.remove(s.getId());
        studentRepo.save(studentsFile);
        regRepo.save(regFile, studentRepo);
    }

    /** Đọc lại toàn bộ file (dùng khi sửa tay file .txt). */
    public void reload() {
        courseRepo.clear(); studentRepo.clear(); accountRepo.clear();
        courseRepo.load(coursesFile);
        studentRepo.load(studentsFile);
        accountRepo.load(accountsFile);
        regRepo.load(regFile, studentRepo, courseRepo);
    }
}
