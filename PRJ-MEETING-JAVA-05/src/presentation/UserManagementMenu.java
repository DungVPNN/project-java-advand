package presentation;

import service.UserService;
import model.User;

import java.util.List;
import java.util.Scanner;

public class UserManagementMenu {
    private final Scanner sc = new Scanner(System.in);
    private final UserService userService = new UserService();

    public void show() {
        while (true) {
            System.out.println();
            System.out.println("╔══════════════════════════════════════════════════════╗");
            System.out.println("║                QUẢN LÝ NGƯỜI DÙNG                   ║");
            System.out.println("╠════╦═════════════════════════════════════════════════╣");
            System.out.println("║ 1  ║ Xem danh sách người dùng                       ║");
            System.out.println("║ 2  ║ Cập nhật thông tin người dùng                  ║");
            System.out.println("║ 3  ║ Khóa người dùng                                ║");
            System.out.println("║ 4  ║ Quay lại Admin Menu                            ║");
            System.out.println("╚════╩═════════════════════════════════════════════════╝");
            System.out.print("Chọn: ");

            int choice = getIntInput();

            switch (choice) {
                case 1:
                    showAllUsers();
                    break;
                case 2:
                    updateUser();
                    break;
                case 3:
                    lockUser();
                    break;
                case 4:
                    return;
                default:
                    System.err.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private void showAllUsers() {
        System.out.println("\n╔════╦════════════╦══════════════════════╦════════════╦════════════╗");
        System.out.println("║ ID ║ Username   ║ Họ tên               ║ Vai trò    ║ Trạng thái ║");
        System.out.println("╠════╬════════════╬══════════════════════╬════════════╬════════════╣");

        List<User> users = userService.getAllUsers();
        for (User u : users) {
            System.out.printf("║ %-2d ║ %-10s ║ %-20s ║ %-10s ║ %-10s ║%n",
                    u.getUserId(),
                    cut(u.getUsername(), 10),
                    cut(u.getFullName(), 20),
                    cut(u.getRole(), 10),
                    cut(u.getStatus(), 10));
        }

        System.out.println("╚════╩════════════╩══════════════════════╩════════════╩════════════╝");
    }

    private void updateUser() {
        System.out.print("Nhập ID người dùng cần cập nhật: ");
        int id = getIntInput();

        User oldUser = findUserById(id);
        if (oldUser == null) {
            System.err.println("Không tìm thấy người dùng!");
            return;
        }

        System.out.println("\n--- Thông tin hiện tại ---");
        System.out.println("ID: " + oldUser.getUserId());
        System.out.println("Username: " + oldUser.getUsername());
        System.out.println("Họ tên: " + oldUser.getFullName());
        System.out.println("Email: " + safe(oldUser.getEmail()));
        System.out.println("Số điện thoại: " + safe(oldUser.getPhone()));
        System.out.println("Phòng ban: " + safe(oldUser.getDepartment()));
        System.out.println("Vai trò: " + oldUser.getRole());
        System.out.println("Trạng thái: " + oldUser.getStatus());
        System.out.println("--------------------------");

        User user = new User();
        user.setUserId(id);

        System.out.print("Họ tên mới (Enter để giữ nguyên): ");
        String fullName = sc.nextLine().trim();
        user.setFullName(fullName.isEmpty() ? oldUser.getFullName() : fullName);

        System.out.print("Email mới (Enter để giữ nguyên): ");
        String email = sc.nextLine().trim();
        user.setEmail(email.isEmpty() ? oldUser.getEmail() : email);

        while (true) {
            System.out.print("Số điện thoại mới (Enter để giữ nguyên): ");
            String phone = sc.nextLine().trim();

            if (phone.isEmpty()) {
                user.setPhone(oldUser.getPhone());
                break;
            }

            if (!phone.matches("\\d{10}")) {
                System.err.println("Số điện thoại phải là 10 chữ số!");
                continue;
            }

            if (userService.isPhoneExistsExceptUser(phone, id)) {
                System.err.println("Số điện thoại đã tồn tại!");
                continue;
            }

            user.setPhone(phone);
            break;
        }

        System.out.print("Phòng ban mới (Enter để giữ nguyên): ");
        String department = sc.nextLine().trim();
        user.setDepartment(department.isEmpty() ? oldUser.getDepartment() : department);

        boolean success = userService.updateUser(user);
        if (success) {
            System.out.println("Cập nhật thành công!");
        } else {
            System.err.println("Cập nhật thất bại!");
        }
    }

    private void lockUser() {
        System.out.print("Nhập ID người dùng cần khóa: ");
        int id = getIntInput();

        User user = findUserById(id);
        if (user == null) {
            System.err.println("Không tìm thấy người dùng!");
            return;
        }

        System.out.println("Bạn sắp khóa tài khoản:");
        System.out.println("ID: " + user.getUserId());
        System.out.println("Username: " + user.getUsername());
        System.out.println("Họ tên: " + user.getFullName());
        System.out.print("Xác nhận khóa? (Y/N): ");

        String confirm = sc.nextLine().trim().toUpperCase();
        if (!confirm.equals("Y")) {
            System.out.println("Đã hủy thao tác khóa.");
            return;
        }

        boolean success = userService.lockUser(id);
        if (success) {
            System.out.println("Khóa người dùng thành công!");
        } else {
            System.err.println("Khóa người dùng thất bại!");
        }
    }

    private User findUserById(int id) {
        List<User> users = userService.getAllUsers();
        for (User u : users) {
            if (u.getUserId() == id) {
                return u;
            }
        }
        return null;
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

    private String cut(String text, int max) {
        if (text == null) return "";
        if (text.length() <= max) return text;
        return text.substring(0, max - 3) + "...";
    }

    private String safe(String text) {
        return text == null ? "" : text;
    }
}