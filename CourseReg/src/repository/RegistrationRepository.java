package repository;

import model.*;
import utils.FileUtil;
import java.util.*;

/** Lưu/đọc các phiếu đăng ký (mỗi dòng: maSV|maMon). */
public class RegistrationRepository {
    public void load(String path, StudentRepository sr, CourseRepository cr) {
        for (String line : FileUtil.readLines(path)) {
            String[] f = line.split("\\|");
            if (f.length < 2) continue;
            Student s = sr.findById(f[0]);
            Course c = cr.findByCode(f[1]);
            if (s != null && c != null && !s.getRegistration().contains(c.getCode())) {
                s.getRegistration().add(c);
                c.addStudent();
            }
        }
    }
    public void save(String path, StudentRepository sr) {
        List<String> lines = new ArrayList<>();
        lines.add("# mã SV|mã môn (file này do chương trình tự ghi)");
        for (Student s : sr.findAll())
            for (RegistrationDetail d : s.getRegistration().getDetails())
                lines.add(s.getId() + "|" + d.getCourse().getCode());
        FileUtil.writeLines(path, lines);
    }
}
