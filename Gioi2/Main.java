package Ss17Rikke.Gioi2;

import java.util.Scanner;
import java.sql.Date;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        OrderManager db = new OrderManager();
        int choice = 0;

        while (choice != 7) {
            System.out.println("\n===== QUẢN LÝ ĐƠN HÀNG =====");
            System.out.println("1. Thêm sản phẩm mới");
            System.out.println("2. Thêm khách hàng mới");
            System.out.println("3. Cập nhật thông tin khách hàng");
            System.out.println("4. Tạo đơn hàng mới");
            System.out.println("5. Hiển thị danh sách đơn hàng");
            System.out.println("6. Tìm kiếm đơn hàng theo khách hàng");
            System.out.println("7. Thoát");
            System.out.print("Chọn chức năng (1-7): ");

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Vui lòng nhập một số hợp lệ!");
                continue;
            }

            switch (choice) {
                case 1:
                    try {
                        System.out.print("Nhập tên sản phẩm: ");
                        String productName = scanner.nextLine().trim();
                        if (productName.isEmpty()) {
                            throw new IllegalArgumentException("Lỗi: Tên sản phẩm không được để trống!");
                        }
                        System.out.print("Nhập giá sản phẩm: ");
                        double price = Double.parseDouble(scanner.nextLine().trim());
                        db.addProduct(new Product(productName, price));
                    } catch (NumberFormatException e) {
                        System.out.println("Lỗi: Giá sản phẩm phải là số!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 2:
                    try {
                        System.out.print("Nhập tên khách hàng: ");
                        String customerName = scanner.nextLine().trim();
                        System.out.print("Nhập email khách hàng: ");
                        String email = scanner.nextLine().trim();
                        if (customerName.isEmpty() || email.isEmpty()) {
                            throw new IllegalArgumentException("Lỗi: Tên và email không được để trống!");
                        }
                        db.addCustomer(new Customer(customerName, email));
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 3:
                    try {
                        System.out.print("Nhập ID khách hàng cần cập nhật: ");
                        int customerId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Nhập tên mới: ");
                        String newName = scanner.nextLine().trim();
                        System.out.print("Nhập email mới: ");
                        String newEmail = scanner.nextLine().trim();
                        if (newName.isEmpty() || newEmail.isEmpty()) {
                            throw new IllegalArgumentException("Lỗi: Tên và email không được để trống!");
                        }
                        db.updateCustomer(customerId, new Customer(newName, newEmail));
                    } catch (NumberFormatException e) {
                        System.out.println("Lỗi: ID khách hàng phải là số!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 4:
                    try {
                        System.out.print("Nhập ID khách hàng: ");
                        int orderCustomerId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Nhập ID sản phẩm: ");
                        int productId = Integer.parseInt(scanner.nextLine().trim());

                        double price = db.getProductPrice(productId);
                        if (price == -1) {
                            System.out.println("Lỗi: Sản phẩm không tồn tại!");
                            break;
                        }

                        System.out.print("Nhập số lượng: ");
                        int quantity = Integer.parseInt(scanner.nextLine().trim());
                        if (quantity <= 0) {
                            throw new IllegalArgumentException("Lỗi: Số lượng phải lớn hơn 0!");
                        }

                        double totalAmount = price * quantity;
                        Date currentDate = new Date(System.currentTimeMillis());

                        db.createOrder(new Order(orderCustomerId, currentDate, totalAmount));
                    } catch (NumberFormatException e) {
                        System.out.println("Lỗi: ID và số lượng phải là số!");
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 5:
                    db.listAllOrders();
                    break;

                case 6:
                    try {
                        System.out.print("Nhập ID khách hàng cần tìm: ");
                        int searchCustomerId = Integer.parseInt(scanner.nextLine().trim());
                        db.getOrdersByCustomer(searchCustomerId);
                    } catch (NumberFormatException e) {
                        System.out.println("Lỗi: ID khách hàng phải là số!");
                    }
                    break;

                case 7:
                    System.out.println("Chương trình kết thúc!");
                    break;

                default:
                    System.out.println("Lỗi: Lựa chọn không hợp lệ!");
            }
        }
    }
}
