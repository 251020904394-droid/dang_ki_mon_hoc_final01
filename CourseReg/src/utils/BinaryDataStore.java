package utils;

import model.Course;
import model.Student;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Lưu và đọc toàn bộ dữ liệu nghiệp vụ bằng ObjectOutputStream/ObjectInputStream. */
public class BinaryDataStore {
    private final Path file;
    public BinaryDataStore(String file) { this.file = Paths.get(file); }

    public static class Data implements Serializable {
        private static final long serialVersionUID = 1L;
        private final ArrayList<Course> courses;
        private final ArrayList<Student> students;
        public Data(Collection<Course> courses, Collection<Student> students) {
            this.courses = new ArrayList<>(courses);
            this.students = new ArrayList<>(students);
        }
        public ArrayList<Course> getCourses() { return courses; }
        public ArrayList<Student> getStudents() { return students; }
    }

    public boolean exists() { return Files.isRegularFile(file); }
    public void save(Collection<Course> courses, Collection<Student> students) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
                out.writeObject(new Data(courses, students));
            }
        } catch (IOException e) {
            throw new RuntimeException("Không thể ghi dữ liệu nhị phân: " + e.getMessage(), e);
        }
    }
    public Data load() {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return (Data) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Không thể đọc dữ liệu nhị phân: " + e.getMessage(), e);
        }
    }
}
