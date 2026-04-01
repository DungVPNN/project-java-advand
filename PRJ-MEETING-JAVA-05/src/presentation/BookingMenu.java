package presentation;

import model.Room;
import model.User;
import model.Booking;
import service.BookingService;
import service.RoomService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class BookingMenu {
    private final Scanner sc = new Scanner(System.in);
    private final BookingService bookingService = new BookingService();
    private final RoomService roomService = new RoomService();
    private final User currentUser;

    public BookingMenu(User user) {
        this.currentUser = user;
    }

    public void show() {
        while (true) {
            System.out.println();
            System.out.println("╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                    QUẢN LÝ BOOKING                        ║");
            System.out.println("╠════╦═══════════════════════════════════════════════════════╣");
            System.out.println("║ 1  ║ Đặt phòng họp theo giờ                               ║");
            System.out.println("║ 2  ║ Xem danh sách Booking                                ║");
            System.out.println("║ 3  ║ Hủy Booking                                          ║");
            System.out.println("║ 4  ║ Quay lại Menu                                        ║");
            System.out.println("╚════╩═══════════════════════════════════════════════════════╝");
            System.out.print("Chọn: ");

            int choice = getIntInput();

            switch (choice) {
                case 1 -> createBooking();
                case 2 -> showAllBookings();
                case 3 -> cancelBooking();
                case 4 -> {
                    return;
                }
                default -> System.err.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private void createBooking() {
        showAllRooms();

        Booking booking = new Booking();
        booking.setUserId(currentUser.getUserId());

        System.out.print("Nhập Room ID: ");
        booking.setRoomId(getIntInput());

        LocalDate bookingDate = inputDate("Nhập ngày đặt (yyyy-MM-dd): ");
        LocalTime startTime = inputTime("Nhập giờ bắt đầu (HH:mm): ");
        LocalTime endTime = inputTime("Nhập giờ kết thúc (HH:mm): ");

        if (!endTime.isAfter(startTime)) {
            System.err.println("Giờ kết thúc phải lớn hơn giờ bắt đầu!");
            return;
        }
        if (bookingService.isTimeSlotBooked(booking.getRoomId(), bookingDate, startTime, endTime)) {
            System.err.println("Khung giờ này đã có người đặt phòng!");
            return;
        }

        booking.setBookingDate(bookingDate);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus("PENDING");

        boolean success = bookingService.createBooking(booking);
        if (success) {
            System.out.println("Đặt phòng thành công!");
        } else {
            System.err.println("Đặt phòng thất bại!");
        }
    }

    private void showAllBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        boolean found = false;

        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            System.out.println("\n╔════╦═════════╦═════════╦══════════════╦══════════╦══════════╦════════════╗");
            System.out.println("║ ID ║ User ID ║ Room ID ║ Ngày đặt     ║ Bắt đầu  ║ Kết thúc ║ Trạng thái ║");
            System.out.println("╠════╬═════════╬═════════╬══════════════╬══════════╬══════════╬════════════╣");

            for (Booking b : bookings) {
                found = true;
                System.out.printf("║ %-2d ║ %-7d ║ %-7d ║ %-12s ║ %-8s ║ %-8s ║ %-10s ║%n",
                        b.getBookingId(),
                        b.getUserId(),
                        b.getRoomId(),
                        b.getBookingDate(),
                        b.getStartTime(),
                        b.getEndTime(),
                        b.getStatus());
            }

            System.out.println("╚════╩═════════╩═════════╩══════════════╩══════════╩══════════╩════════════╝");
        } else {
            System.out.println("\n╔════╦═════════╦══════════════╦══════════╦══════════╦════════════╗");
            System.out.println("║ ID ║ Room ID ║ Ngày đặt     ║ Bắt đầu  ║ Kết thúc ║ Trạng thái ║");
            System.out.println("╠════╬═════════╬══════════════╬══════════╬══════════╬════════════╣");

            for (Booking b : bookings) {
                if (b.getUserId() == currentUser.getUserId()) {
                    found = true;
                    System.out.printf("║ %-2d ║ %-7d ║ %-12s ║ %-8s ║ %-8s ║ %-10s ║%n",
                            b.getBookingId(),
                            b.getRoomId(),
                            b.getBookingDate(),
                            b.getStartTime(),
                            b.getEndTime(),
                            b.getStatus());
                }
            }

            System.out.println("╚════╩═════════╩══════════════╩══════════╩══════════╩════════════╝");
        }

        if (!found) {
            System.out.println("Không có booking nào!");
        }
    }

    private void showAllRooms() {
        List<Room> rooms = roomService.getAllRooms();

        System.out.println("\n╔════╦════════════════╦══════════╦════════════════════╦════════════════╦══════════════╗");
        System.out.println("║ ID ║ Tên phòng      ║ Sức chứa ║ Vị trí             ║ Loại phòng     ║ Giá (VND)    ║");
        System.out.println("╠════╬════════════════╬══════════╬════════════════════╬════════════════╬══════════════╣");

        for (Room r : rooms) {
            System.out.printf("║ %-2d ║ %-14s ║ %-8d ║ %-18s ║ %-14s ║ %12.2f ║%n",
                    r.getRoomId(),
                    r.getRoomName(),
                    r.getCapacity(),
                    r.getLocation(),
                    formatRoomType(r.getRoomType()),
                    r.getBasePrice());
        }

        System.out.println("╚════╩════════════════╩══════════╩════════════════════╩════════════════╩══════════════╝");
    }

    private void cancelBooking() {
        System.out.print("Nhập Booking ID cần hủy: ");
        int id = getIntInput();

        boolean success = bookingService.cancelBooking(id);
        if (success) {
            System.out.println("Hủy Booking thành công!");
        } else {
            System.err.println("Hủy Booking thất bại!");
        }
    }

    private String formatRoomType(String type) {
        return switch (type) {
            case "TYPE1" -> "Phòng Loại 1";
            case "TYPE2" -> "Phòng Loại 2";
            case "TYPE3" -> "Phòng Loại 3";
            default -> type;
        };
    }

    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.err.print("Nhập số hợp lệ: ");
            }
        }
    }

    private LocalDate inputDate(String message) {
        while (true) {
            try {
                System.out.print(message);
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.err.println("Sai định dạng ngày! Ví dụ: 2026-03-31");
            }
        }
    }

    private LocalTime inputTime(String message) {
        while (true) {
            try {
                System.out.print(message);
                return LocalTime.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.err.println("Sai định dạng giờ! Ví dụ: 08:30");
            }
        }
    }
}