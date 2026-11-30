package repository;

import model.*;
import utils.FileUtil;
import java.util.*;

/** Đọc/ghi danh sách lớp học phần từ file; tra cứu bằng Map. */
public class CourseRepository {
    private final Map<String, Course> courses = new LinkedHashMap<>();

    public void load(String path) {
        for (String line : FileUtil.readLines(path)) {
            try {
                Course c = parseLine(line);
                courses.put(c.getCode().toUpperCase(), c);
            } catch (IllegalArgumentException e) {
                System.err.println("Bỏ qua dòng lỗi trong " + path + ": " + e.getMessage());
            }
        }
    }

    public void save(String path) {
        List<String> lines = new ArrayList<>();
        lines.add("# Mỗi dòng 1 lớp học phần, các cột ngăn bởi dấu |");
        lines.add("# mã|tên|số TC|giảng viên|sĩ số tối đa|đã đăng ký sẵn|thứ (vd 2,4)|tiết bắt đầu|tiết kết thúc|loại|ngày bắt đầu|ngày kết thúc|học phí (VND)");
        lines.add("# Thứ: 2..7 là Thứ 2..Thứ 7, 8 là Chủ nhật. Các cột loại, ngày bắt đầu, ngày kết thúc, học phí có thể bỏ trống. Học phí mặc định = số TC x 350.000 VND.");
        for (Course c : courses.values()) lines.add(toLine(c));
        FileUtil.writeLines(path, lines);
    }

    /** Chuyển một dòng text thành Course; ném IllegalArgumentException kèm lý do nếu sai. */
    public static Course parseLine(String line) {
        String[] f = line.split("\\|", -1);
        if (f.length < 9)
            throw new IllegalArgumentException("Thiếu cột (cần ít nhất 9 cột ngăn bởi dấu |): " + line);
        try {
            String code = f[0].trim().toUpperCase();
            if (code.isEmpty()) throw new IllegalArgumentException("Mã môn học đang để trống.");
            if (f[1].isBlank()) throw new IllegalArgumentException("Tên môn học đang để trống (mã " + code + ").");
            int credits = Integer.parseInt(f[2].trim());
            int max = Integer.parseInt(f[4].trim());
            int seed = Integer.parseInt(f[5].trim());
            int start = Integer.parseInt(f[7].trim());
            int end = Integer.parseInt(f[8].trim());
            if (credits <= 0) throw new IllegalArgumentException("Số tín chỉ phải > 0 (mã " + code + ").");
            if (max <= 0) throw new IllegalArgumentException("Sĩ số tối đa phải > 0 (mã " + code + ").");
            if (seed < 0 || seed > max) throw new IllegalArgumentException("Số đã đăng ký sẵn phải từ 0 đến sĩ số tối đa (mã " + code + ").");
            if (start < 1 || end > 12 || start > end)
                throw new IllegalArgumentException("Tiết học phải trong khoảng 1-12 và bắt đầu <= kết thúc (mã " + code + ").");
            Schedule sch = new Schedule(Schedule.parseDays(f[6]), start, end);
            String type = f.length > 9 && !f[9].isBlank() ? f[9].trim() : "Lý thuyết";
            String sd = f.length > 10 ? f[10].trim() : "";
            String ed = f.length > 11 ? f[11].trim() : "";
            long fee = f.length > 12 && !f[12].isBlank() ? Long.parseLong(f[12].trim()) : credits * 350000L;
            if (fee < 0) throw new IllegalArgumentException("Học phí không được âm (mã " + code + ").");
            return new Course(code, f[1].trim(), credits, f[3].trim(), max, seed, sch, type, sd, ed, fee);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cột số bị sai định dạng: " + line);
        }
    }

    public static String toLine(Course c) {
        Schedule s = c.getSchedule();
        return String.join("|", c.getCode(), c.getName(), String.valueOf(c.getCredits()), c.getLecturerName(),
                String.valueOf(c.getMaxStudents()), String.valueOf(c.getSeedEnrolled()), s.daysText(),
                String.valueOf(s.getStartPeriod()), String.valueOf(s.getEndPeriod()),
                c.getType(), c.getStartDate(), c.getEndDate(), String.valueOf(c.getTuitionFee()));
    }

    public void replaceAll(Collection<Course> values) { courses.clear(); for (Course c : values) courses.put(c.getCode().toUpperCase(), c); }

    public void add(Course c) { courses.put(c.getCode().toUpperCase(), c); }
    public Course remove(String code) { return code == null ? null : courses.remove(code.trim().toUpperCase()); }
    public void clear() { courses.clear(); }
    public Course findByCode(String code) { return code == null ? null : courses.get(code.trim().toUpperCase()); }
    public Collection<Course> findAll() { return courses.values(); }

    /** Trả về danh sách môn học đã sắp xếp tăng dần theo số tín chỉ, sau đó theo tên. */
    public List<Course> findAllSortedByCredits() {
        List<Course> result = new ArrayList<>(courses.values());
        result.sort(Comparator.comparingInt(Course::getCredits).thenComparing(Course::getName, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    /** Tìm theo mã hoặc tên (không phân biệt hoa thường). */
    public List<Course> search(String keyword) {
        String k = keyword.trim().toLowerCase();
        List<Course> out = new ArrayList<>();
        for (Course c : courses.values())
            if (c.getCode().toLowerCase().contains(k) || c.getName().toLowerCase().contains(k)) out.add(c);
        return out;
    }
}
