package model;

import java.util.*;

/** Lịch học: một hoặc nhiều thứ trong tuần + tiết bắt đầu/kết thúc. */
public class Schedule {
    private List<Integer> days;   // 2..7 = Thứ 2..Thứ 7, 8 = Chủ nhật
    private int startPeriod;
    private int endPeriod;

    public Schedule(List<Integer> days, int startPeriod, int endPeriod) {
        setDays(days);
        setPeriods(startPeriod, endPeriod);
    }
    public List<Integer> getDays() { return Collections.unmodifiableList(days); }
    public void setDays(List<Integer> days) {
        if (days == null || days.isEmpty()) throw new IllegalArgumentException("Lịch học phải có ít nhất một ngày.");
        TreeSet<Integer> normalized = new TreeSet<>();
        for (Integer day : days) {
            if (day == null || day < 2 || day > 8) throw new IllegalArgumentException("Thứ phải nằm trong khoảng 2 đến 8.");
            normalized.add(day);
        }
        this.days = new ArrayList<>(normalized);
    }
    public int getStartPeriod() { return startPeriod; }
    public void setStartPeriod(int s) {
        if (s < 1 || s > 12 || s > endPeriod) throw new IllegalArgumentException("Tiết bắt đầu phải từ 1 đến 12 và không lớn hơn tiết kết thúc.");
        this.startPeriod = s;
    }
    public int getEndPeriod() { return endPeriod; }
    public void setEndPeriod(int e) {
        if (e < 1 || e > 12 || e < startPeriod) throw new IllegalArgumentException("Tiết kết thúc phải từ 1 đến 12 và không nhỏ hơn tiết bắt đầu.");
        this.endPeriod = e;
    }

    public void setPeriods(int start, int end) {
        if (start < 1 || end > 12 || start > end) throw new IllegalArgumentException("Tiết học phải trong khoảng 1-12 và bắt đầu không lớn hơn kết thúc.");
        this.startPeriod = start;
        this.endPeriod = end;
    }

    /** Đọc chuỗi "2,4" thành danh sách thứ (đã sắp xếp, không trùng). */
    public static List<Integer> parseDays(String text) {
        TreeSet<Integer> set = new TreeSet<>();
        for (String part : text.split(",")) {
            if (part.isBlank()) continue;
            int d = Integer.parseInt(part.trim());
            if (d < 2 || d > 8) throw new IllegalArgumentException("Thứ phải từ 2 đến 8 (8 = Chủ nhật), bạn nhập: " + d);
            set.add(d);
        }
        if (set.isEmpty()) throw new IllegalArgumentException("Chưa nhập thứ học.");
        return new ArrayList<>(set);
    }

    /** Trùng lịch nếu có chung ít nhất một thứ và khoảng tiết giao nhau. */
    public boolean conflictsWith(Schedule o) {
        boolean sharedDay = days.stream().anyMatch(o.days::contains);
        return sharedDay && startPeriod <= o.endPeriod && o.startPeriod <= endPeriod;
    }

    public String daysText() {
        StringBuilder sb = new StringBuilder();
        for (int d : days) { if (sb.length() > 0) sb.append(','); sb.append(d); }
        return sb.toString();
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("Thứ ");
        for (int i = 0; i < days.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(days.get(i) == 8 ? "CN" : String.valueOf(days.get(i)));
        }
        return sb + " (tiết " + startPeriod + "-" + endPeriod + ")";
    }
}
