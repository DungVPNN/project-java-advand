package presentation;

import model.User;
import service.RoomService;
import service.EquipmentService;
import service.BookingService;
import model.Booking;

import java.util.Scanner;

public class AdminMenu {
    private final Scanner sc = new Scanner(System.in);
    private final User currentUser;
    private final RoomService roomService = new RoomService();
    private final EquipmentService equipmentService = new EquipmentService();
    private final BookingService bookingService = new BookingService();

    public AdminMenu(User user) {
        this.currentUser = user;
    }

    public void show() {
        while (true) {
            System.out.println();
            System.out.println("╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                      ADMIN DASHBOARD                      ║");
            System.out.println("╠════════════════════════════════════════════════════════════╣");
            System.out.printf ("║ Xin chào: %-48s║%n", currentUser.getFullName());
            System.out.println("╠════════════════════════════════════════════════════════════╣");
            System.out.println("║ 1. Quản lý người dùng                                     ║");
            System.out.println("║ 2. Quản lý phòng họp                                      ║");
            System.out.println("║ 3. Quản lý thiết bị                                       ║");
            System.out.println("║ 4. Quản lý dịch vụ                                        ║");
            System.out.println("║ 5. Quản lý booking                                        ║");
            System.out.println("║ 6. Xem báo cáo                                            ║");
            System.out.println("║ 7. Đăng xuất                                              ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            System.out.print("Chọn chức năng (1-7): ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    new UserManagementMenu().show();
                    break;
                case 2:
                    new RoomManagementMenu().show();
                    break;
                case 3:
                    new EquipmentManagementMenu().show();
                    break;
                case 4:
                    System.out.println(">>> Gọi ServiceService.manageServices()");
                    break;
                case 5:
                    manageBookings();
                    break;
                case 6:
                    System.out.println(">>> Gọi ReportService.generateReports()");
                    break;
                case 7:
                    System.out.println("Đăng xuất...");
                    return;
                default:
                    System.err.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private void manageBookings() {
        while (true) {
            System.out.println();
            System.out.println("╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                    QUẢN LÝ BOOKING                        ║");
            System.out.println("╠════╦═══════════════════════════════════════════════════════╣");
            System.out.println("║ 1  ║ Xem tất cả booking                                   ║");
            System.out.println("║ 2  ║ Duyệt booking                                        ║");
            System.out.println("║ 3  ║ Hủy booking                                          ║");
            System.out.println("║ 4  ║ Quay lại                                             ║");
            System.out.println("╚════╩═══════════════════════════════════════════════════════╝");
            System.out.print("Chọn: ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    showAdminBookings();
                    break;
                case 2:
                    System.out.print("Nhập Booking ID cần duyệt: ");
                    int approveId = readInt();
                    boolean approved = bookingService.approveBooking(approveId);
                    System.out.println(approved ? "Duyệt thành công!" : "Duyệt thất bại!");
                    break;
                case 3:
                    System.out.print("Nhập Booking ID cần hủy: ");
                    int cancelId = readInt();
                    boolean cancelBooking = bookingService.cancelBooking(cancelId);
                    System.out.println(cancelBooking ? "Hủy thành công!" : "Hủy thất bại!");
                    break;
                case 4:
                    return;
                default:
                    System.err.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private void showAdminBookings() {
        System.out.println();
        System.out.println("╔════╦═════════╦═════════╦══════════════╦══════════╦══════════╦══════════════╗");
        System.out.println("║ ID ║ User ID ║ Room ID ║ Ngày đặt     ║ Bắt đầu  ║ Kết thúc ║ Trạng thái   ║");
        System.out.println("╠════╬═════════╬═════════╬══════════════╬══════════╬══════════╬══════════════╣");

        for (Booking b : bookingService.getAllBookings()) {
            System.out.printf("║ %-2d ║ %-7d ║ %-7d ║ %-12s ║ %-8s ║ %-8s ║ %-12s ║%n",
                    b.getBookingId(),
                    b.getUserId(),
                    b.getRoomId(),
                    b.getBookingDate(),
                    b.getStartTime(),
                    b.getEndTime(),
                    b.getStatus());
        }

        System.out.println("╚════╩═════════╩═════════╩══════════════╩══════════╩══════════╩══════════════╝");
    }

    private String formatSession(String session) {
        return switch (session) {
            case "MORNING" -> "Sáng";
            case "AFTERNOON" -> "Chiều";
            case "EVENING" -> "Tối";
            default -> session;
        };
    }

    private int readInt() {
        while (true) {
            try {
                int value = Integer.parseInt(sc.nextLine().trim());
                return value;
            } catch (Exception e) {
                System.err.print("Nhập số hợp lệ: ");
            }
        }
    }
}