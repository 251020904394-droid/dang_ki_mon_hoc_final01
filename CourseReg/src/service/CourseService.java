package service;

import model.Course;
import repository.CourseRepository;
import java.util.*;

/** Nghiệp vụ về môn học: liệt kê, tìm kiếm, kiểm tra chỗ trống. */
public class CourseService {
    private final CourseRepository repo;
    public CourseService(CourseRepository repo) { this.repo = repo; }

    public Collection<Course> listAll() { return repo.findAll(); }
    public List<Course> search(String keyword) { return repo.search(keyword); }
    public boolean hasSlot(String code) {
        Course c = repo.findByCode(code);
        return c != null && c.hasSlot();
    }
}
