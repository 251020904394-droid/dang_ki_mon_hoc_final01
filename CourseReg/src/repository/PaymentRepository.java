package repository;

import model.Course;
import model.RegistrationDetail;
import model.Student;
import utils.Database;
import utils.Json;

import java.sql.*;
import java.util.List;
import java.util.UUID;

/** Luu hoa don va giao dich hoc phi trong MySQL/TiDB. */
public class PaymentRepository {
    public static final class Invoice {
        public final long id;
        public final long total;
        public final String status;
        public Invoice(long id, long total, String status) {
            this.id = id; this.total = total; this.status = status;
        }
    }

    public Invoice getOrCreateInvoice(Student student) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                syncStudent(c, student);
                List<RegistrationDetail> details = student.getRegistration().getDetails();
                long total = 0;
                for (RegistrationDetail d : details) {
                    Course course = d.getCourse();
                    syncCourse(c, course);
                    total = Math.addExact(total, course.getTuitionFee());
                }

                String find = "SELECT invoice_id,total_amount,status FROM invoices WHERE student_id=? ORDER BY invoice_id DESC LIMIT 1";
                try (PreparedStatement ps = c.prepareStatement(find)) {
                    ps.setString(1, student.getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            long existingId = rs.getLong("invoice_id");
                            long oldTotal = rs.getLong("total_amount");
                            String existingStatus = rs.getString("status");
                            if (oldTotal == total && "PAID".equals(existingStatus)
                                    && invoiceMatches(c, existingId, details)) {
                                Invoice existing = new Invoice(existingId, total, existingStatus);
                                c.commit();
                                return existing;
                            }
                            if (oldTotal == total && "UNPAID".equals(existingStatus)) {
                                try (PreparedStatement delete = c.prepareStatement("DELETE FROM invoice_details WHERE invoice_id=?")) {
                                    delete.setLong(1, existingId); delete.executeUpdate();
                                }
                                insertDetails(c, existingId, details);
                                Invoice existing = new Invoice(existingId, total, existingStatus);
                                c.commit();
                                return existing;
                            }
                            if ("UNPAID".equals(existingStatus)) {
                                try (PreparedStatement cancel = c.prepareStatement("UPDATE invoices SET status='CANCELLED' WHERE invoice_id=?")) {
                                    cancel.setLong(1, existingId); cancel.executeUpdate();
                                }
                            }
                        }
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO invoices(student_id,total_amount,status) VALUES(?,?,'UNPAID')", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, student.getId()); ps.setLong(2, total); ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Khong tao duoc ma hoa don.");
                        long invoiceId = keys.getLong(1);
                        insertDetails(c, invoiceId, details);
                        c.commit();
                        return new Invoice(invoiceId, total, "UNPAID");
                    }
                }
            } catch (Exception e) {
                c.rollback();
                if (e instanceof SQLException) throw (SQLException)e;
                throw new SQLException("Khong the tao hoa don: " + e.getMessage(), e);
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    private boolean invoiceMatches(Connection c, long invoiceId, List<RegistrationDetail> details) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT course_code,credits,tuition_fee FROM invoice_details WHERE invoice_id=?")) {
            ps.setLong(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                int found = 0;
                while (rs.next()) {
                    found++;
                    boolean match = false;
                    for (RegistrationDetail d : details) {
                        Course course = d.getCourse();
                        if (course.getCode().equals(rs.getString("course_code"))
                                && course.getCredits() == rs.getInt("credits")
                                && course.getTuitionFee() == rs.getLong("tuition_fee")) {
                            match = true;
                            break;
                        }
                    }
                    if (!match) return false;
                }
                return found == details.size();
            }
        }
    }

    private void insertDetails(Connection c, long invoiceId, List<RegistrationDetail> details) throws SQLException {
        try (PreparedStatement detail = c.prepareStatement(
                "INSERT INTO invoice_details(invoice_id,course_code,course_name_snapshot,credits,tuition_fee) VALUES(?,?,?,?,?)")) {
            for (RegistrationDetail d : details) {
                Course course = d.getCourse();
                detail.setLong(1, invoiceId); detail.setString(2, course.getCode());
                detail.setString(3, course.getName()); detail.setInt(4, course.getCredits());
                detail.setLong(5, course.getTuitionFee()); detail.addBatch();
            }
            detail.executeBatch();
        }
    }

    public String pay(long invoiceId, String studentId, String method) throws SQLException {
        String normalized = method == null ? "" : method.toUpperCase();
        if (!List.of("BANK_TRANSFER", "CASH", "CARD", "E_WALLET").contains(normalized))
            throw new SQLException("Phuong thuc thanh toan khong hop le.");
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                long amount;
                String status;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT total_amount,status FROM invoices WHERE invoice_id=? AND student_id=? FOR UPDATE")) {
                    ps.setLong(1, invoiceId); ps.setString(2, studentId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Khong tim thay hoa don cua sinh vien.");
                        amount = rs.getLong("total_amount"); status = rs.getString("status");
                    }
                }
                if ("PAID".equals(status)) throw new SQLException("Hoa don nay da duoc thanh toan.");
                if (!"UNPAID".equals(status)) throw new SQLException("Hoa don khong o trang thai cho thanh toan.");
                if (amount <= 0) throw new SQLException("Hoa don khong co khoan tien can thanh toan.");
                String transactionCode = "CR-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO payments(invoice_id,amount,payment_method,transaction_code,paid_at,status) VALUES(?,?,?,?,CURRENT_TIMESTAMP,'SUCCESS')")) {
                    ps.setLong(1, invoiceId); ps.setLong(2, amount); ps.setString(3, normalized);
                    ps.setString(4, transactionCode); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE invoices SET status='PAID' WHERE invoice_id=?")) {
                    ps.setLong(1, invoiceId); ps.executeUpdate();
                }
                c.commit();
                return "{\"ok\":true,\"message\":" + Json.str("Thanh toán mô phỏng thành công.")
                        + ",\"transactionCode\":" + Json.str(transactionCode) + ",\"amount\":" + amount + "}";
            } catch (Exception e) {
                c.rollback();
                if (e instanceof SQLException) throw (SQLException)e;
                throw new SQLException(e.getMessage(), e);
            } finally { c.setAutoCommit(true); }
        }
    }

    public String historyJson(String studentId) throws SQLException {
        StringBuilder out = new StringBuilder("[ ");
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT i.invoice_id,i.invoice_date,i.total_amount,i.status,p.payment_method,p.transaction_code,p.paid_at,p.status AS payment_status " +
                     "FROM invoices i LEFT JOIN payments p ON p.invoice_id=i.invoice_id AND p.status='SUCCESS' " +
                     "WHERE i.student_id=? ORDER BY i.invoice_id DESC")) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) out.append(','); first = false;
                    out.append("{\"invoiceId\":").append(rs.getLong("invoice_id"))
                            .append(",\"date\":").append(Json.str(String.valueOf(rs.getTimestamp("invoice_date"))))
                            .append(",\"amount\":").append(rs.getLong("total_amount"))
                            .append(",\"status\":").append(Json.str(rs.getString("status")))
                            .append(",\"method\":").append(Json.str(rs.getString("payment_method")))
                            .append(",\"transactionCode\":").append(Json.str(rs.getString("transaction_code")))
                            .append(",\"paidAt\":").append(Json.str(String.valueOf(rs.getTimestamp("paid_at"))))
                            .append('}');
                }
            }
        }
        return out.append(" ]").toString();
    }

    private void syncStudent(Connection c, Student s) throws SQLException {
        String sql = "INSERT INTO students(student_id,full_name,class_name,major,min_credits,max_credits) VALUES(?,?,?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE full_name=VALUES(full_name),class_name=VALUES(class_name),major=VALUES(major),min_credits=VALUES(min_credits),max_credits=VALUES(max_credits)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getId()); ps.setString(2, s.getName()); ps.setString(3, s.getClassName());
            ps.setString(4, s.getMajor()); ps.setInt(5, s.getMinCredits()); ps.setInt(6, s.getMaxCredits()); ps.executeUpdate();
        }
    }

    private void syncCourse(Connection c, Course course) throws SQLException {
        String sql = "INSERT INTO courses(course_code,course_name,credits,lecturer_name,max_students,enrolled_count,course_type,tuition_fee) " +
                "VALUES(?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE course_name=VALUES(course_name),credits=VALUES(credits)," +
                "lecturer_name=VALUES(lecturer_name),max_students=GREATEST(max_students,VALUES(max_students))," +
                "enrolled_count=LEAST(max_students,GREATEST(enrolled_count,VALUES(enrolled_count))),course_type=VALUES(course_type),tuition_fee=VALUES(tuition_fee)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, course.getCode()); ps.setString(2, course.getName()); ps.setInt(3, course.getCredits());
            ps.setString(4, course.getLecturerName()); ps.setInt(5, Math.max(course.getMaxStudents(), 1));
            ps.setInt(6, Math.min(course.getEnrolled(), Math.max(course.getMaxStudents(), 1)));
            ps.setString(7, course.getType()); ps.setLong(8, course.getTuitionFee()); ps.executeUpdate();
        }
    }
}
