package dao;

import model.Booking;
import util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // Thêm booking mới
    public boolean insert(Booking booking) {
        String sql = "INSERT INTO bookings(user_id, room_id, booking_date, start_time, end_time, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getRoomId());
            ps.setDate(3, Date.valueOf(booking.getBookingDate()));
            ps.setTime(4, Time.valueOf(booking.getStartTime()));
            ps.setTime(5, Time.valueOf(booking.getEndTime()));
            ps.setString(6, booking.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Lấy tất cả booking
    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_date, start_time";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Booking b = new Booking();
                b.setBookingId(rs.getInt("booking_id"));
                b.setUserId(rs.getInt("user_id"));
                b.setRoomId(rs.getInt("room_id"));
                b.setBookingDate(rs.getDate("booking_date").toLocalDate());
                b.setStartTime(rs.getTime("start_time").toLocalTime());
                b.setEndTime(rs.getTime("end_time").toLocalTime());
                b.setStatus(rs.getString("status"));
                list.add(b);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Hủy booking
    public boolean cancel(int bookingId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Duyệt booking
    public boolean approve(int bookingId) {
        String sql = "UPDATE bookings SET status = 'APPROVED' WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Kiểm tra phòng đã bị đặt trùng giờ chưa
    public boolean isTimeSlotBooked(int roomId,
                                    java.time.LocalDate bookingDate,
                                    java.time.LocalTime startTime,
                                    java.time.LocalTime endTime) {

        String sql = "SELECT COUNT(*) FROM bookings " +
                "WHERE room_id = ? " +
                "AND booking_date = ? " +
                "AND status IN ('PENDING', 'APPROVED') " +
                "AND (? < end_time AND ? > start_time)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.setDate(2, Date.valueOf(bookingDate));
            ps.setTime(3, Time.valueOf(startTime));
            ps.setTime(4, Time.valueOf(endTime));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Lấy booking theo ID
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Booking b = new Booking();
                    b.setBookingId(rs.getInt("booking_id"));
                    b.setUserId(rs.getInt("user_id"));
                    b.setRoomId(rs.getInt("room_id"));
                    b.setBookingDate(rs.getDate("booking_date").toLocalDate());
                    b.setStartTime(rs.getTime("start_time").toLocalTime());
                    b.setEndTime(rs.getTime("end_time").toLocalTime());
                    b.setStatus(rs.getString("status"));
                    return b;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Lấy danh sách booking theo user
    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date, start_time";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setBookingId(rs.getInt("booking_id"));
                    b.setUserId(rs.getInt("user_id"));
                    b.setRoomId(rs.getInt("room_id"));
                    b.setBookingDate(rs.getDate("booking_date").toLocalDate());
                    b.setStartTime(rs.getTime("start_time").toLocalTime());
                    b.setEndTime(rs.getTime("end_time").toLocalTime());
                    b.setStatus(rs.getString("status"));
                    list.add(b);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // Lấy danh sách booking theo room
    public List<Booking> getBookingsByRoomId(int roomId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE room_id = ? ORDER BY booking_date, start_time";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setBookingId(rs.getInt("booking_id"));
                    b.setUserId(rs.getInt("user_id"));
                    b.setRoomId(rs.getInt("room_id"));
                    b.setBookingDate(rs.getDate("booking_date").toLocalDate());
                    b.setStartTime(rs.getTime("start_time").toLocalTime());
                    b.setEndTime(rs.getTime("end_time").toLocalTime());
                    b.setStatus(rs.getString("status"));
                    list.add(b);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}