package repository;

import model.Student;
import utils.FileUtil;
import java.util.*;

/** Đọc/ghi danh sách sinh viên từ file. */
public class StudentRepository {
    private final Map<String, Student> students = new LinkedHashMap<>();

    public void load(String path) {
        for (String line : FileUtil.readLines(path)) {
            try {
                Student s = parseLine(line);
                students.put(s.getId().toUpperCase(), s);
            } catch (IllegalArgumentException e) {
                System.err.println("Bỏ qua dòng lỗi trong " + path + ": " + e.getMessage());
            }
        }
    }

    public void save(String path) {
        List<String> lines = new ArrayList<>();
        lines.add("# mã SV|họ tên|lớp|ngành|số TC tối đa|số TC tối thiểu");
        for (Student s : students.values()) lines.add(toLine(s));
        FileUtil.writeLines(path, lines);
    }

    public static Student parseLine(String line) {
        String[] f = line.split("\\|", -1);
        if (f.length < 5) throw new IllegalArgumentException("Thiếu cột (cần ít nhất 5 cột ngăn bởi dấu |): " + line);
        try {
            String id = f[0].trim().toUpperCase();
            if (id.isEmpty()) throw new IllegalArgumentException("Mã sinh viên đang để trống.");
            if (f[1].isBlank()) throw new IllegalArgumentException("Họ tên đang để trống (mã " + id + ").");
            int max = Integer.parseInt(f[4].trim());
            int min = f.length > 5 && !f[5].isBlank() ? Integer.parseInt(f[5].trim()) : 8;
            if (min < 0 || max < min)
                throw new IllegalArgumentException("Số TC tối thiểu phải >= 0 và không lớn hơn tối đa (mã " + id + ").");
            return new Student(id, f[1].trim(), f[2].trim(), f[3].trim(), max, min);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cột số bị sai định dạng: " + line);
        }
    }

    public static String toLine(Student s) {
        return String.join("|", s.getId(), s.getName(), s.getClassName(), s.getMajor(),
                String.valueOf(s.getMaxCredits()), String.valueOf(s.getMinCredits()));
    }

    public void replaceAll(Collection<Student> values) { students.clear(); for (Student s : values) students.put(s.getId().toUpperCase(), s); }

    public void add(Student s) { students.put(s.getId().toUpperCase(), s); }
    public Student remove(String id) { return id == null ? null : students.remove(id.trim().toUpperCase()); }
    public void clear() { students.clear(); }
    public Student findById(String id) { return id == null ? null : students.get(id.trim().toUpperCase()); }
    public Collection<Student> findAll() { return students.values(); }
}
