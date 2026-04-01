package presentation;

import model.User;
import service.UserService;
import java.util.Scanner;

public class AuthMenu {
    private final Scanner sc = new Scanner(System.in);
    private final UserService userService = new UserService();

    public void show() {
        while (true) {
            printAuthMenu();
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    System.out.println("Tạm biệt!");
                    return;
                default:
                    printError("Lựa chọn không hợp lệ!");
            }
        }
    }

    private void printAuthMenu() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║              BOOKING ROOM SYSTEM                    ║");
        System.out.println("╠════╦═════════════════════════════════════════════════╣");
        System.out.println("║ 1  ║ Đăng nhập                                      ║");
        System.out.println("║ 2  ║ Đăng ký                                        ║");
        System.out.println("║ 3  ║ Thoát                                          ║");
        System.out.println("╚════╩═════════════════════════════════════════════════╝");
        System.out.print("Chọn: ");
    }

    private void login() {
        printTitle("ĐĂNG NHẬP");

        while (true) {
            System.out.print("Tên đăng nhập: ");
            String username = sc.nextLine().trim();
            if (username.isEmpty()) {
                printError("Tên đăng nhập không được để trống!");
                continue;
            }

            System.out.print("Mật khẩu: ");
            String password = sc.nextLine().trim();
            if (password.isEmpty()) {
                printError("Mật khẩu không được để trống!");
                continue;
            }

            User user = userService.loginUser(username, password);

            if (user == null) {
                printError("Sai tên đăng nhập hoặc mật khẩu!");
                continue;
            }

            if (user.getStatus() != null && user.getStatus().equalsIgnoreCase("LOCKED")) {
                printError("Tài khoản của bạn đã bị khóa!");
                return;
            }

            printSuccess("Đăng nhập thành công! Xin chào " + user.getFullName() + " (" + user.getRole() + ")");

            switch (user.getRole()) {
                case "EMPLOYEE":
                    new EmployeeMenu(user).show();
                    break;
                case "SUPPORT":
                    // new SupportMenu(user).show();
                    printError("Chức năng SUPPORT chưa được triển khai!");
                    break;
                case "ADMIN":
                    new AdminMenu(user).show();
                    break;
                default:
                    printError("Vai trò không hợp lệ!");
            }
            break;
        }
    }

    private void register() {
        printTitle("ĐĂNG KÝ");

        User user = new User();

        while (true) {
            System.out.print("Tên đăng nhập: ");
            String username = sc.nextLine().trim();
            if (username.isEmpty()) {
                printError("Tên đăng nhập không được để trống!");
                continue;
            }
            if (userService.isUsernameExists(username)) {
                printError("Tên đăng nhập đã tồn tại!");
                continue;
            }
            user.setUsername(username);
            break;
        }

        while (true) {
            System.out.print("Mật khẩu: ");
            String password = sc.nextLine().trim();
            if (password.length() < 6) {
                printError("Mật khẩu phải có ít nhất 6 ký tự!");
                continue;
            }
            user.setPassword(password);
            break;
        }

        while (true) {
            System.out.print("Họ tên: ");
            String fullName = sc.nextLine().trim();
            if (fullName.isEmpty()) {
                printError("Họ tên không được để trống!");
                continue;
            }
            user.setFullName(fullName);
            break;
        }

        while (true) {
            System.out.print("Email: ");
            String email = sc.nextLine().trim();
            if (!email.contains("@")) {
                printError("Email không hợp lệ!");
                continue;
            }
            user.setEmail(email);
            break;
        }

        while (true) {
            System.out.print("Số điện thoại: ");
            String phone = sc.nextLine().trim();

            if (!phone.matches("\\d{10}")) {
                printError("Số điện thoại phải 10 chữ số!");
                continue;
            }

            if (userService.isPhoneExists(phone)) {
                printError("Số điện thoại đã tồn tại!");
                continue;
            }

            user.setPhone(phone);
            break;
        }

        System.out.print("Phòng ban: ");
        String department = sc.nextLine().trim();
        if (department.isEmpty()) {
            department = "Chưa cập nhật";
        }
        user.setDepartment(department);

        user.setRole("EMPLOYEE");
        user.setStatus("ACTIVE");

        boolean success = userService.registerUser(user);
        if (success) {
            printSuccess("Đăng ký thành công!");
        } else {
            printError("Đăng ký thất bại!");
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

    private void printTitle(String title) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.printf ("║ %-50s ║%n", title);
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    private void printSuccess(String message) {
        System.out.println("[THÀNH CÔNG] " + message);
    }

    private void printError(String message) {
        System.err.println("[LỖI] " + message);
    }
}