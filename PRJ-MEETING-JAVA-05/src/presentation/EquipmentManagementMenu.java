package presentation;

import model.Equipment;
import service.EquipmentService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class EquipmentManagementMenu {
    private final Scanner sc = new Scanner(System.in);
    private final EquipmentService equipmentService = new EquipmentService();

    // ================= MENU =================
    public void show() {
        while (true) {
            System.out.println();
            System.out.println("╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                    QUẢN LÝ THIẾT BỊ                       ║");
            System.out.println("╠════╦═══════════════════════════════════════════════════════╣");
            System.out.println("║ 1  ║ Thêm thiết bị                                        ║");
            System.out.println("║ 2  ║ Danh sách thiết bị                                   ║");
            System.out.println("║ 3  ║ Cập nhật thiết bị                                    ║");
            System.out.println("║ 4  ║ Xóa thiết bị                                         ║");
            System.out.println("║ 5  ║ Quay lại                                             ║");
            System.out.println("╚════╩═══════════════════════════════════════════════════════╝");
            System.out.print("Chọn: ");
            int choice = getIntInput();

            switch (choice) {
                case 1 -> addEquipment();
                case 2 -> showAllEquipment();
                case 3 -> updateEquipment();
                case 4 -> deleteEquipment();
                case 5 -> { return; }
                default -> System.err.println(" Lựa chọn không hợp lệ!");
            }
        }
    }

    // ================= ADD =================
    private void addEquipment() {
        Equipment eq = new Equipment();

        // ===== NAME =====
        while (true) {
            System.out.print("Tên thiết bị: ");
            String name = sc.nextLine().trim();

            if (name.isEmpty()) {
                System.err.println(" Không được trống!");
                continue;
            }
            if (name.length() < 2) {
                System.err.println(" >= 2 ký tự!");
                continue;
            }

            eq.setEquipmentName(name);
            break;
        }

        // ===== TOTAL =====
        while (true) {
            System.out.print("Tổng số lượng: ");
            try {
                int total = Integer.parseInt(sc.nextLine());

                if (total <= 0) {
                    System.err.println("Phải > 0!");
                    continue;
                }

                eq.setTotalQuantity(total);
                eq.setAvailableQuantity(total);
                break;

            } catch (Exception e) {
                System.err.println(" Nhập số!");
            }
        }

        // ===== STATUS =====
        while (true) {
            System.out.println("1. Sẵn sàng | 2. Hỏng | 3. Đang dùng");
            try {
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1 -> eq.setStatus("AVAILABLE");
                    case 2 -> eq.setStatus("BROKEN");
                    case 3 -> eq.setStatus("IN_USE");
                    default -> {
                        System.err.println("Chọn 1-3!");
                        continue;
                    }
                }
                break;

            } catch (Exception e) {
                System.err.println(" Nhập số!");
            }
        }

        // ===== PRICE =====
        while (true) {
            System.out.print("Đơn giá: ");
            try {
                double price = Double.parseDouble(sc.nextLine());

                if (price <= 0) {
                    System.err.println(" Phải > 0!");
                    continue;
                }

                eq.setUnitPrice(BigDecimal.valueOf(price));
                break;

            } catch (Exception e) {
                System.err.println(" Nhập số!");
            }
        }

        boolean success = equipmentService.addEquipment(eq);
        System.out.println(success ? "✔ Thêm thành công!" : "❌ Thêm thất bại!");
    }

    // ================= SHOW =================
    private void showAllEquipment() {
        List<Equipment> list = equipmentService.getAllEquipment();

        System.out.println("\n╔════╦════════════════════╦══════════════╦════════════════╦════════════╦════════════════╗");
        System.out.println("║ ID ║ Tên thiết bị       ║ Tổng SL      ║ Còn lại        ║ Trạng thái ║ Đơn giá       ║");
        System.out.println("╠════╬════════════════════╬══════════════╬════════════════╬════════════╬════════════════╣");

        for (Equipment e : list) {
            System.out.printf("║ %-2d ║ %-18s ║ %-12d ║ %-14d ║ %-10s ║ %-14s ║%n",
                    e.getEquipmentId(),
                    e.getEquipmentName(),
                    e.getTotalQuantity(),
                    e.getAvailableQuantity(),
                    formatStatus(e.getStatus()),
                    formatMoney(e.getUnitPrice())
            );
        }

        System.out.println("╚════╩════════════════════╩══════════════╩════════════════╩════════════╩════════════════╝");
    }

    // ================= UPDATE =================
    private void updateEquipment() {
        System.out.print("Nhập ID: ");
        int id = getIntInput();

        Equipment eq = equipmentService.getEquipmentById(id);
        if (eq == null) {
            System.err.println(" Không tìm thấy!");
            return;
        }

        // NAME
        System.out.print("Tên mới (Enter bỏ qua): ");
        String name = sc.nextLine().trim();
        if (!name.isEmpty()) eq.setEquipmentName(name);

        // TOTAL
        while (true) {
            System.out.print("Tổng SL mới (0 bỏ qua): ");
            try {
                int total = Integer.parseInt(sc.nextLine());

                if (total < 0) {
                    System.err.println(" Không âm!");
                    continue;
                }

                if (total > 0) {
                    eq.setTotalQuantity(total);
                    if (eq.getAvailableQuantity() > total) {
                        eq.setAvailableQuantity(total);
                    }
                }
                break;

            } catch (Exception e) {
                System.err.println(" Nhập số!");
            }
        }

        // STATUS
        while (true) {
            System.out.println("0.Giữ | 1.Sẵn sàng | 2.Hỏng | 3.Đang dùng");
            try {
                int c = Integer.parseInt(sc.nextLine());

                if (c == 0) break;
                if (c == 1) eq.setStatus("AVAILABLE");
                else if (c == 2) eq.setStatus("BROKEN");
                else if (c == 3) eq.setStatus("IN_USE");
                else {
                    System.err.println(" Sai!");
                    continue;
                }
                break;

            } catch (Exception e) {
                System.err.println(" Nhập số!");
            }
        }

        // PRICE
        while (true) {
            System.out.print("Giá mới (0 bỏ qua): ");
            try {
                double price = Double.parseDouble(sc.nextLine());

                if (price < 0) {
                    System.err.println(" Không âm!");
                    continue;
                }

                if (price > 0) {
                    eq.setUnitPrice(BigDecimal.valueOf(price));
                }
                break;

            } catch (Exception e) {
                System.err.println(" Nhập số!");
            }
        }

        boolean success = equipmentService.updateEquipment(eq);
        System.out.println(success ? " Cập nhật OK" : " Thất bại");
    }

    // ================= DELETE =================
    private void deleteEquipment() {
        System.out.print("Nhập ID: ");
        int id = getIntInput();

        boolean success = equipmentService.deleteEquipment(id);
        System.out.println(success ? " Xóa OK" : " Xóa thất bại");
    }

    // ================= FORMAT =================
    private String formatStatus(String s) {
        return switch (s) {
            case "AVAILABLE" -> "Sẵn sàng";
            case "BROKEN" -> "Hỏng";
            case "IN_USE" -> "Đang dùng";
            default -> s;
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
}