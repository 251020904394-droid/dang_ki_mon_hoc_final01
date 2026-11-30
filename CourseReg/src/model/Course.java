package model;

import java.io.Serializable;
import java.io.ObjectInputStream;
import java.io.IOException;

/** Lớp học phần được mở trong học kỳ. */
public class Course implements Registrable, Serializable {
    private static final long serialVersionUID = -6293852812768580379L;
    private String code;
    private String name;
    private int credits;
    private long tuitionFee;
    private String lecturerName;
    private int maxStudents;
    private int seedEnrolled;   // số SV đã đăng ký sẵn (ghi trong file courses.txt)
    private int enrolled;       // = seedEnrolled + số phiếu đăng ký trong hệ thống
    private Schedule schedule;
    private String type;        // Lý thuyết / Thực hành / ...
    private String startDate;   // dd/MM/yyyy (chỉ để hiển thị)
    private String endDate;

    public Course(String code, String name, int credits, String lecturerName, int maxStudents,
                  int seedEnrolled, Schedule schedule, String type, String startDate, String endDate) {
        this(code, name, credits, lecturerName, maxStudents, seedEnrolled, schedule, type, startDate, endDate, credits * 350000L);
    }

    public Course(String code, String name, int credits, String lecturerName, int maxStudents,
                  int seedEnrolled, Schedule schedule, String type, String startDate, String endDate, long tuitionFee) {
        this.code = code; this.name = name; this.credits = credits;
        this.lecturerName = lecturerName; this.maxStudents = maxStudents;
        this.seedEnrolled = seedEnrolled; this.enrolled = seedEnrolled;
        this.schedule = schedule; this.type = type; this.tuitionFee = tuitionFee;
        this.startDate = startDate; this.endDate = endDate;
    }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCredits() { return credits; }
    public long getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(long tuitionFee) { this.tuitionFee = tuitionFee; }
    public void setCredits(int credits) { this.credits = credits; }
    public String getLecturerName() { return lecturerName; }
    public void setLecturerName(String l) { this.lecturerName = l; }
    public int getMaxStudents() { return maxStudents; }
    public void setMaxStudents(int m) { this.maxStudents = m; }
    public int getSeedEnrolled() { return seedEnrolled; }
    public int getEnrolled() { return enrolled; }
    public Schedule getSchedule() { return schedule; }
    public void setSchedule(Schedule s) { this.schedule = s; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String d) { this.startDate = d; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String d) { this.endDate = d; }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (tuitionFee == 0) tuitionFee = credits * 350000L;
    }

    @Override public boolean hasSlot() { return enrolled < maxStudents; }
    @Override public void addStudent() { enrolled++; }
    @Override public void removeStudent() { if (enrolled > 0) enrolled--; }

    @Override public String toString() {
        return String.format("%-7s %-30s %dTC  %-18s %2d/%-2d  %s",
                code, name, credits, lecturerName, enrolled, maxStudents, schedule);
    }
}
