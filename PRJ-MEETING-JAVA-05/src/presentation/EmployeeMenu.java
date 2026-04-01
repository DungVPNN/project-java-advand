package presentation;

import model.Booking;
import model.User;
import service.BookingService;
import service.UserService;

import java.util.Scanner;

public class EmployeeMenu {
    private final Scanner sc = new Scanner(System.in);
    private final User currentUser;
    private final UserService userService = new UserService();
    private final BookingService bookingService = new BookingService();

    public EmployeeMenu(User user) {
        this.currentUser = user;
    }

    public void show() {
        while (true) {
            printEmployeeMenu();
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    new BookingMenu(currentUser).show();
                    break;
                case 2:
                    showMyBookings();
                    break;
                case 3:
                    showPersonalInfo();
                    break;
                case 4:
                    updatePersonalInfo();
                    break;
                case 5:
                    System.out.println("Đăng xuất...");
                    return;
                default:
                    printError("Lựa chọn không hợp lệ, vui lòng thử lại!");
            }
        }
    }

    private void printEmployeeMenu() {
        System.out.println();
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                      EMPLOYEE MENU                        ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.printf("║ Xin chào: %-48s║%n", safe(currentUser.getFullName()));
        System.out.println("╠════╦═══════════════════════════════════════════════════════╣");
        System.out.println("║ 1  ║ Tạo booking mới                                      ║");
        System.out.println("║ 2  ║ Xem booking của tôi                                  ║");
        System.out.println("║ 3  ║ Xem thông tin cá nhân                                ║");
        System.out.println("║ 4  ║ Cập nhật thông tin cá nhân                           ║");
        System.out.println("║ 5  ║ Đăng xuất                                            ║");
        System.out.println("╚════╩═══════════════════════════════════════════════════════╝");
        System.out.print("Chọn chức năng (1-5): ");
    }

    private void showPersonalInfo() {
        System.out.println();
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                   THÔNG TIN CÁ NHÂN                       ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.printf("║ ID           : %-43s║%n", currentUser.getUserId());
        System.out.printf("║ Username     : %-43s║%n", safe(currentUser.getUsername()));
        System.out.printf("║ Họ tên       : %-43s║%n", safe(currentUser.getFullName()));
        System.out.printf("║ Email        : %-43s║%n", safeOrDefault(currentUser.getEmail(), "Chưa cập nhật"));
        System.out.printf("║ Số điện thoại: %-43s║%n", safeOrDefault(currentUser.getPhone(), "Chưa cập nhật"));
        System.out.printf("║ Phòng ban    : %-43s║%n", safeOrDefault(currentUser.getDepartment(), "Chưa cập nhật"));
        System.out.printf("║ Vai trò      : %-43s║%n", safe(currentUser.getRole()));
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }

    private void updatePersonalInfo() {
        System.out.println();
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║               CẬP NHẬT THÔNG TIN CÁ NHÂN                  ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");

        System.out.print("Họ tên mới (bỏ trống nếu giữ nguyên): ");
        String fullName = sc.nextLine().trim();
        if (!fullName.isEmpty()) {
            currentUser.setFullName(fullName);
        }

        System.out.print("Email mới (bỏ trống nếu giữ nguyên): ");
        String email = sc.nextLine().trim();
        if (!email.isEmpty()) {
            currentUser.setEmail(email);
        }

        while (true) {
            System.out.print("Số điện thoại mới (bỏ trống nếu giữ nguyên): ");
            String phone = sc.nextLine().trim();

            if (phone.isEmpty()) {
                break;
            }

            if (!phone.matches("\\d{10}")) {
                printError("Số điện thoại phải là 10 chữ số!");
                continue;
            }

            if (userService.isPhoneExistsExceptUser(phone, currentUser.getUserId())) {
                printError("Số điện thoại đã tồn tại!");
                continue;
            }

            currentUser.setPhone(phone);
            break;
        }

        System.out.print("Phòng ban mới (bỏ trống nếu giữ nguyên): ");
        String dept = sc.nextLine().trim();
        if (!dept.isEmpty()) {
            currentUser.setDepartment(dept);
        }

        boolean success = userService.updateUser(currentUser);
        if (success) {
            printSuccess("Cập nhật thông tin thành công!");
        } else {
            printError("Cập nhật thất bại!");
        }
    }

    private void showMyBookings() {
        boolean found = false;

        System.out.println();
        System.out.println("╔════╦═════════╦══════════════╦══════════╦══════════╦══════════════╦══════════════════╗");
        System.out.println("║ ID ║ Room ID ║ Ngày đặt     ║ Bắt đầu  ║ Kết thúc ║ Trạng thái   ║ Ghi chú          ║");
        System.out.println("╠════╬═════════╬══════════════╬══════════╬══════════╬══════════════╬══════════════════╣");

        for (Booking b : bookingService.getAllBookings()) {
            if (b.getUserId() == currentUser.getUserId()) {
                found = true;
                System.out.printf("║ %-2d ║ %-7d ║ %-12s ║ %-8s ║ %-8s ║ %-12s ║ %-16s ║%n",
                        b.getBookingId(),
                        b.getRoomId(),
                        b.getBookingDate(),
                        b.getStartTime(),
                        b.getEndTime(),
                        safe(b.getStatus()),
                        "");
            }
        }

        System.out.println("╚════╩═════════╩══════════════╩══════════╩══════════╩══════════════╩══════════════════╝");

        if (!found) {
            printError("Bạn chưa có booking nào!");
        }
    }

    private String formatSession(String session) {
        if (session == null) return "";
        switch (session) {
            case "MORNING":
                return "Sáng";
            case "AFTERNOON":
                return "Chiều";
            case "EVENING":
                return "Tối";
            default:
                return session;
        }
    }

    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.print("Nhập số hợp lệ: ");
            }
        }
    }

    private String safe(String text) {
        return text == null ? "" : text;
    }

    private String safeOrDefault(String text, String defaultValue) {
        return (text == null || text.trim().isEmpty()) ? defaultValue : text;
    }

    private void printSuccess(String message) {
        System.out.println("[THÀNH CÔNG] " + message);
    }

    private void printError(String message) {
        System.err.println("[LỖI] " + message);
    }
}