package service;

import exception.RegistrationException;
import model.*;
import repository.*;
import java.util.*;

/** Quản lý dữ liệu: thêm/xóa môn học và sinh viên, nhập hàng loạt, tải lại file. */
public class AdminService {
    /** Kết quả nhập hàng loạt. */
    public static class ImportResult {
        private final int added;
        private final List<String> errors;
        public ImportResult(int added, List<String> errors) { this.added = added; this.errors = new ArrayList<>(errors); }
        public int getAdded() { return added; }
        public List<String> getErrors() { return Collections.unmodifiableList(errors); }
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


    public void updateCourse(String code, String name, int credits, String lecturer, int maxStudents, long tuitionFee) throws RegistrationException {
        Course c = courseRepo.findByCode(code);
        if (c == null) throw new RegistrationException("Môn học '" + code + "' không tồn tại.");
        if (name == null || name.isBlank() || credits <= 0 || maxStudents <= 0 || maxStudents < c.getEnrolled() || tuitionFee < 0)
            throw new RegistrationException("Thông tin cập nhật không hợp lệ hoặc sĩ số tối đa nhỏ hơn số đã đăng ký.");
        c.setName(name.trim()); c.setCredits(credits); c.setLecturerName(lecturer == null ? "" : lecturer.trim());
        c.setMaxStudents(maxStudents); c.setTuitionFee(tuitionFee); courseRepo.save(coursesFile);
    }

    public void updateStudent(String id, String name, String className, String major, int minCredits, int maxCredits) throws RegistrationException {
        Student s = studentRepo.findById(id);
        if (s == null) throw new RegistrationException("Sinh viên '" + id + "' không tồn tại.");
        if (name == null || name.isBlank() || minCredits < 0 || maxCredits < minCredits || maxCredits < s.getRegistration().getTotalCredits())
            throw new RegistrationException("Thông tin cập nhật không hợp lệ hoặc giới hạn tín chỉ thấp hơn số tín chỉ đã đăng ký.");
        s.setName(name.trim()); s.setClassName(className == null ? "" : className.trim());
        s.setMajor(major == null ? "" : major.trim()); s.setMinCredits(minCredits); s.setMaxCredits(maxCredits);
        studentRepo.save(studentsFile);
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
