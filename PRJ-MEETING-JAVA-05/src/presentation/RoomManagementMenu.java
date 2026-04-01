package presentation;

import model.Room;
import service.RoomService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class RoomManagementMenu {
    private final Scanner sc = new Scanner(System.in);
    private final RoomService roomService = new RoomService();

    public void show() {
        while (true) {
            System.out.println();
            System.out.println("╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                   QUẢN LÝ PHÒNG HỌP                       ║");
            System.out.println("╠════╦═══════════════════════════════════════════════════════╣");
            System.out.println("║ 1  ║ Thêm phòng mới                                       ║");
            System.out.println("║ 2  ║ Xem danh sách phòng                                  ║");
            System.out.println("║ 3  ║ Cập nhật thông tin phòng                             ║");
            System.out.println("║ 4  ║ Xóa phòng                                            ║");
            System.out.println("║ 5  ║ Tìm kiếm phòng                                       ║");
            System.out.println("║ 6  ║ Quay lại                                             ║");
            System.out.println("╚════╩═══════════════════════════════════════════════════════╝");
            System.out.print("Chọn: ");
            int choice = getIntInput();

            switch (choice) {
                case 1 -> addRoom();
                case 2 -> showAllRooms();
                case 3 -> updateRoom();
                case 4 -> deleteRoom();
                case 5 -> searchRoomByName();
                case 6 -> { return; }
                default -> System.err.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    // ================= ADD =================
    private void addRoom() {
        Room room = new Room();

        // ===== NAME =====
        while (true) {
            System.out.print("Tên phòng: ");
            String name = sc.nextLine().trim();

            if (name.isEmpty()) {
                System.err.println("Tên phòng không được trống!");
                continue;
            }

            if (name.length() < 3) {
                System.err.println("Tên phải >= 3 ký tự!");
                continue;
            }

            if (roomService.isRoomNameExists(name)) {
                System.err.println("Tên phòng đã tồn tại!");
                continue;
            }

            room.setRoomName(name);
            break;
        }

        // ===== CAPACITY =====
        while (true){
        System.out.print("Sức chứa: ");
        int capacity = getIntInput();
        if (capacity <= 0) {
            System.err.println(" Sức chứa phải > 0!");
            continue;
        }
        if (capacity > 500) {
            System.err.println("Sức chứa quá lớn!");
            continue;
        }
        room.setCapacity(capacity);
            break;
        }

        // ===== LOCATION =====
        while (true) {
        System.out.print("Vị trí: ");
        String location = sc.nextLine().trim();
        if (location.isEmpty()) {
            System.err.println(" Vị trí không được trống!");
            continue;
        }
        room.setLocation(location);
            break;
        }
        // ===== TYPE =====
        while (true) {
        System.out.println("\nChọn loại phòng:");
        System.out.println("1. Phòng Loại 1");
        System.out.println("2. Phòng Loại 2");
        System.out.println("3. Phòng Loại 3");

        int type = getIntInput();
        if (type < 1 || type > 3) {
            System.err.println(" Loại phòng không hợp lệ!");
            continue;
        }

        switch (type) {
            case 1 -> room.setRoomType("TYPE1");
            case 2 -> room.setRoomType("TYPE2");
            case 3 -> room.setRoomType("TYPE3");
        }
            break;
        }


        // ===== PRICE =====
        while (true) {
        System.out.print("Giá cơ bản: ");
        double price = getDoubleInput();
        if (price <= 0) {
            System.err.println(" Giá phải > 0!");
            continue;
        }
        room.setBasePrice(BigDecimal.valueOf(price));
            break;
        }
        // ===== SAVE =====
        boolean success = roomService.addRoom(room);
        System.out.println(success ? " Thêm thành công!" : " Thêm thất bại!");
    }

    // ================= SHOW =================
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

    // ================= UPDATE =================
    private void updateRoom() {
        System.out.print("Nhập ID: ");
        int id = getIntInput();

        Room room = roomService.getRoomById(id);
        if (room == null) {
            System.err.println("Không tìm thấy!");
            return;
        }
        System.out.println("\n--- Thông tin phòng hiện tại ---");
        System.out.println("ID: " + room.getRoomId());
        System.out.println("Tên phòng: " + room.getRoomName());
        System.out.println("Sức chứa: " + room.getCapacity());
        System.out.println("Vị trí: " + room.getLocation());
        System.out.println("Loại phòng: " + formatRoomType(room.getRoomType()));
        System.out.println("Giá hiện tại: " + formatMoney(room.getBasePrice()));
        System.out.println("--------------------------------");

        System.out.print("Tên mới (Enter bỏ qua): ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) {
            if (name.length() < 3) {
                System.err.println(" Tên phải >= 3 ký tự!");
                return;
            }
            room.setRoomName(name);
        }

        System.out.print("Sức chứa mới (0 bỏ qua): ");
        int cap = getIntInput();
        if (cap < 0) {
            System.err.println(" Không được nhập số âm!");
            return;
        }
        if (cap > 0) {
            if (cap > 500) {
                System.err.println(" Sức chứa quá lớn!");
                return;
            }
            room.setCapacity(cap);
        }

        System.out.print("Vị trí mới (Enter bỏ qua): ");
        String loc = sc.nextLine().trim();
        if (!loc.isEmpty()) {
            room.setLocation(loc);
        }

        System.out.println("\nChọn loại phòng:");
        System.out.println("1. Phòng Loại 1");
        System.out.println("2. Phòng Loại 2");
        System.out.println("3. Phòng Loại 3");
        System.out.println("0. Để giữ nguyên");
        int type = getIntInput();
        if (type < 0 || type > 3) {
            System.err.println(" Loại phòng không hợp lệ!");
            return;
        }

        if (type == 1) room.setRoomType("TYPE1");
        else if (type == 2) room.setRoomType("TYPE2");
        else if (type == 3) room.setRoomType("TYPE3");

        System.out.print("Giá mới (0 bỏ qua): ");
        double price = getDoubleInput();
        if (price < 0) {
            System.err.println(" Không được nhập số âm!");
            return;
        }
        if (price > 0) {
            room.setBasePrice(BigDecimal.valueOf(price));
        }
        boolean success = roomService.updateRoom(room);
        System.out.println(success ? " Cập nhật OK" : " Thất bại");
    }

    private void deleteRoom() {
        System.out.print("Nhập ID: ");
        int id = getIntInput();

        Room room = roomService.getRoomById(id);
        if (room == null) {
            System.err.println("Không tìm thấy phòng!");
            return;
        }

        System.out.println("\nBạn sắp xóa phòng:");
        System.out.println("ID: " + room.getRoomId());
        System.out.println("Tên phòng: " + room.getRoomName());
        System.out.println("Vị trí: " + room.getLocation());
        System.out.print("Bạn có chắc muốn xóa? (Y/N): ");

        String confirm = sc.nextLine().trim().toUpperCase();
        if (!confirm.equals("Y")) {
            System.out.println("Đã hủy thao tác xóa.");
            return;
        }

        boolean success = roomService.deleteRoom(id);
        System.out.println(success ? "Xóa OK" : "Xóa thất bại");
    }

    // ================= SEARCH =================
    private void searchRoomByName() {
        System.out.print("Nhập tên: ");
        String keyword = sc.nextLine();

        List<Room> rooms = roomService.searchRoomsByName(keyword);

        if (rooms.isEmpty()) {
            System.out.println(" Không tìm thấy!");
            return;
        }
        showRooms(rooms); 
    }
    private void showRooms(List<Room> rooms) {
        System.out.println("\n╔════╦════════════════╦══════════╦════════════════════╦════════════════╦════════════════╗");
        System.out.println("║ ID ║ Tên phòng      ║ Sức chứa ║ Vị trí             ║ Loại phòng     ║ Giá            ║");
        System.out.println("╠════╬════════════════╬══════════╬════════════════════╬════════════════╬════════════════╣");

        for (Room r : rooms) {
            System.out.printf("║ %-2d ║ %-14s ║ %-8d ║ %-18s ║ %-14s ║ %-14s ║%n",
                    r.getRoomId(),
                    r.getRoomName(),
                    r.getCapacity(),
                    r.getLocation(),
                    formatRoomType(r.getRoomType()),
                    formatMoney(r.getBasePrice())
            );
        }

        System.out.println("╚════╩════════════════╩══════════╩════════════════════╩════════════════╩════════════════╝");
    }

    // ================= FORMAT =================
    private String formatRoomType(String type) {
        return switch (type) {
            case "TYPE1" -> "Phòng Loại 1";
            case "TYPE2" -> "Phòng Loại 2";
            case "TYPE3" -> "Phòng Loại 3";
            default -> type;
        };
    }
    private String formatMoney(BigDecimal money) {
        return String.format("%,.0f VND", money);
    }

    // ================= INPUT SAFE =================
    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.err.print("Nhập số hợp lệ: ");
            }
        }
    }

    private double getDoubleInput() {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine());
            } catch (Exception e) {
                System.err.print("Nhập số hợp lệ: ");
            }
        }
    }
}