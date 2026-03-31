package com.cafe.management.view;

import com.cafe.management.model.Role;
import com.cafe.management.model.User;
import com.cafe.management.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.cafe.management.model.Product;
import com.cafe.management.service.ProductService;
import com.cafe.management.model.Order;
import com.cafe.management.model.OrderDetail;
import javax.swing.table.DefaultTableModel;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import com.cafe.management.service.OrderService;


import javax.swing.*;
import java.awt.*;
import java.util.List;


@Component
public class MainDashboard extends JFrame {

    private List<OrderDetail> cartItems = new ArrayList<>();

    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JLabel lblTotalAmount;
    private JTable productTable; // Dùng cho bảng quản lý món
    private DefaultTableModel productTableModel;


    @Autowired
    private AuthService authService; // Tiêm cỗ máy xử lý dữ liệu vào
    private JButton btnPay; // Khai báo nút thanh toán
    private User currentUser; // Biến lưu thông tin người đang đăng nhập

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    private JButton btnStaffMgmt = new JButton("👥 Quản lý Nhân sự");
    private JButton btnProductMgmt = new JButton("☕ Quản lý Thực đơn");
    private JButton btnOrder = new JButton("🛒 Bán hàng (Order)");
    private JButton btnReport = new JButton("📊 Báo cáo doanh thu");

    public void setCurrentUser(User user) {
        this.currentUser = user;
        System.out.println("Đã nhận user: " + user.getUsername()); // Log kiểm tra
    }

    public MainDashboard() {
        setTitle("Hệ Thống Quản Lý Cafe");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Dùng BorderLayout hoặc FlowLayout tùy ý, ở đây mình dùng FlowLayout cho đơn giản
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));

        // GẮN SỰ KIỆN: Khi bấm nút thì gọi hàm mở bảng
        btnStaffMgmt.addActionListener(e -> showStaffMgmtDialog());

        add(btnOrder);
        add(btnProductMgmt);
        add(btnStaffMgmt);
        btnProductMgmt.addActionListener(e -> showProductMgmtDialog());
        btnOrder.addActionListener(e -> showOrderDialog());

        btnReport.addActionListener(e -> showRevenueReport());
        add(btnOrder);
        add(btnProductMgmt);
        add(btnStaffMgmt);
        add(btnReport);
    }


    private void showProductMgmtDialog() {
        JDialog dialog = new JDialog(this, "Quản Lý Thực Đơn", true);
        dialog.setSize(900, 600);
        dialog.setLayout(new BorderLayout(10, 10));

        // --- PANEL NHẬP LIỆU (NORTH) ---
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField txtName = new JTextField();
        JTextField txtPrice = new JTextField();
        String[] categories = {"Cà phê", "Trà trái cây", "Đồ ăn", "Khác"};
        JComboBox<String> cbCategory = new JComboBox<>(categories);
        JButton btnAdd = new JButton("➕ Thêm món");

        inputPanel.add(new JLabel("Tên món:"));
        inputPanel.add(txtName);
        inputPanel.add(new JLabel("Giá (VNĐ):"));
        inputPanel.add(txtPrice);
        inputPanel.add(new JLabel("Loại:"));
        inputPanel.add(cbCategory);
        inputPanel.add(new JLabel("")); // Khoảng trống
        inputPanel.add(btnAdd);

        dialog.add(inputPanel, BorderLayout.NORTH);

        // --- BẢNG HIỂN THỊ (CENTER) ---
        String[] columns = {"ID", "Tên món", "Giá tiền", "Loại"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);

        // Load dữ liệu từ DB lên bảng
        refreshProductTable(model);

        dialog.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- PANEL CHỨC NĂNG (SOUTH) ---
        JPanel actionPanel = new JPanel();
        JButton btnEditProduct = new JButton("✏️ Sửa món");
        JButton btnDelete = new JButton("❌ Xóa món đã chọn");
        actionPanel.add(btnEditProduct);
        actionPanel.add(btnDelete);
        dialog.add(actionPanel, BorderLayout.SOUTH);

        // --- XỬ LÝ SỰ KIỆN ---

        // Sự kiện Thêm
        btnAdd.addActionListener(e -> {
            try {
                Product p = new Product();
                p.setName(txtName.getText());
                p.setPrice(Double.parseDouble(txtPrice.getText()));
                p.setCategory(cbCategory.getSelectedItem().toString());

                productService.saveProduct(p);
                JOptionPane.showMessageDialog(dialog, "Thêm món thành công!");
                refreshProductTable(model); // Cập nhật lại bảng
                txtName.setText(""); txtPrice.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Lỗi: Vui lòng kiểm tra lại dữ liệu (Giá phải là số)!");
            }
        });

        // Xử lý sự kiện Sửa
        btnEditProduct.addActionListener(e -> {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        Long id = (Long) table.getValueAt(row, 0);
                        String currentName = table.getValueAt(row, 1).toString();

                        String newName = JOptionPane.showInputDialog(dialog, "Tên mới:", currentName);
                        String newPrice = JOptionPane.showInputDialog(dialog, "Giá mới:", table.getValueAt(row, 2).toString().replaceAll("[^0-9]", ""));

                        if (newName != null && newPrice != null) {
                            Product p = new Product();
                            p.setId(id);
                            p.setName(newName);
                            p.setPrice(Double.parseDouble(newPrice));
                            p.setCategory(table.getValueAt(row, 3).toString());

                            productService.saveProduct(p); // Lưu đè lên ID cũ là sẽ thành Sửa
                            refreshProductTable(model);
                            JOptionPane.showMessageDialog(dialog, "Cập nhật thành công!");
                        }
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Vui lòng chọn món cần sửa!");
                    }
        });

        // Sự kiện Xóa
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                Long id = (Long) table.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(dialog, "Xóa món này?");
                if (confirm == JOptionPane.YES_OPTION) {
                    productService.deleteProduct(id);
                    refreshProductTable(model);
                }
            }
        });

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Hàm bổ trợ để load lại dữ liệu bảng
    private void refreshProductTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Product> list = productService.getAllProducts();
        for (Product p : list) {
            // PHẢI dùng formatVND ở đây để đồng nhất dữ liệu với lúc lấy ra
            model.addRow(new Object[]{p.getId(), p.getName(), formatVND(p.getPrice()), p.getCategory()});
        }
    }

    public void setupPermissions(Role role) {
        if (role == Role.ADMIN) {
            btnStaffMgmt.setVisible(true);
            btnProductMgmt.setVisible(true);
        } else if (role == Role.MANAGER) {
            btnStaffMgmt.setVisible(false);
            btnProductMgmt.setVisible(true);
        } else {
            btnStaffMgmt.setVisible(false);
            btnProductMgmt.setVisible(false);
        }
    }

    private void showStaffMgmtDialog() {
        List<User> userList = authService.getAllUsers();
        String[] columns = {"ID", "Tên đăng nhập", "Email", "Chức vụ"};
        Object[][] data = new Object[userList.size()][4];
        for (int i = 0; i < userList.size(); i++) {
            User u = userList.get(i);
            data[i][0] = u.getId();
            data[i][1] = u.getUsername();
            data[i][2] = u.getEmail();
            data[i][3] = u.getRole();
        }

        JTable table = new JTable(data, columns);
        JDialog dialog = new JDialog(this, "Hệ Thống Quản Trị Nhân Sự", true);
        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel chứa các nút bấm
        JPanel buttonPanel = new JPanel(new FlowLayout());

        // 1. NÚT SỬA
        JButton btnEdit = new JButton("✏️ Sửa");
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                Long id = (Long) table.getValueAt(row, 0);
                String newName = JOptionPane.showInputDialog(dialog, "Nhập tên mới:", table.getValueAt(row, 1));
                String newEmail = JOptionPane.showInputDialog(dialog, "Nhập email mới:", table.getValueAt(row, 2));
                if (newName != null && newEmail != null) {
                    authService.updateUser(id, newName, newEmail);
                    refreshDialog(dialog);
                }
            }
        });

        // 2. NÚT XÓA
        JButton btnDelete = new JButton("❌ Xóa");
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int confirm = JOptionPane.showConfirmDialog(dialog, "Bạn có chắc muốn xóa nhân viên này?");
                if (confirm == JOptionPane.YES_OPTION) {
                    authService.deleteUser((Long) table.getValueAt(row, 0));
                    refreshDialog(dialog);
                }
            }
        });

        // 3. NÚT THĂNG/HẠ CHỨC
        JButton btnRole = new JButton("🔄 Đổi Chức Vụ");
        btnRole.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                Long id = (Long) table.getValueAt(row, 0);
                Role currentRole = (Role) table.getValueAt(row, 3);

                // Logic đổi: Nếu là STAFF thì lên MANAGER, nếu là MANAGER thì xuống STAFF
                Role nextRole = (currentRole == Role.STAFF) ? Role.MANAGER : Role.STAFF;

                authService.updateRole(id, nextRole);
                JOptionPane.showMessageDialog(dialog, "Đã đổi thành: " + nextRole);
                refreshDialog(dialog);
            }
        });

        buttonPanel.add(btnEdit);
        buttonPanel.add(btnRole);
        buttonPanel.add(btnDelete);

        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setSize(700, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Hàm phụ để load lại bảng sau khi thao tác
    private void refreshDialog(JDialog currentDialog) {
        currentDialog.dispose();
        showStaffMgmtDialog();
    }

    // Hàm bổ trợ định dạng tiền
    private String formatVND(Double amount) {
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        return formatter.format(amount) + " VNĐ";
    }

    private void showOrderDialog() {
        JDialog dialog = new JDialog(this, "Màn hình Bán hàng", true);
        dialog.setSize(1000, 700);
        dialog.setLayout(new BorderLayout(10, 10));

        // --- BÊN TRÁI: DANH SÁCH MÓN ---
        String[] prodCols = {"ID", "Tên món", "Giá"};
        DefaultTableModel prodModel = new DefaultTableModel(prodCols, 0);
        JTable prodTable = new JTable(prodModel);
        refreshProductTable(prodModel);

        // --- BÊN PHẢI: GIỎ HÀNG (SỬA Ở ĐÂY) ---
        // Không dùng: DefaultTableModel cartModel = ... (vì sẽ bị trùng biến toàn cục)
        cartTableModel = new DefaultTableModel(new String[]{"Tên món", "SL", "Giá", "Tổng"}, 0);
        cartTable = new JTable(cartTableModel);

        // Gán biến toàn cục lblTotalAmount để hàm refresh dùng được
        lblTotalAmount = new JLabel("TỔNG CỘNG: 0 VNĐ");
        lblTotalAmount.setFont(new Font("Arial", Font.BOLD, 20));

        // --- XỬ LÝ CHỌN MÓN ---
        prodTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = prodTable.getSelectedRow();
                if (row != -1) {
                    // 1. Lấy thông tin từ dòng được chọn
                    Long id = (Long) prodTable.getValueAt(row, 0);
                    String name = prodTable.getValueAt(row, 1).toString();
                    String priceStr = prodTable.getValueAt(row, 2).toString().replaceAll("[^0-9]", "");
                    Double price = Double.parseDouble(priceStr);

                    // 2. Hiện ô nhập số lượng
                    String inputQty = JOptionPane.showInputDialog(dialog, "Nhập số lượng:", "1");
                    if (inputQty != null && !inputQty.isEmpty()) {
                        try {
                            int qty = Integer.parseInt(inputQty);

                            // 3. TẠO ĐỐI TƯỢNG VÀ NẠP VÀO DANH SÁCH TOÀN CỤC (Đây là chỗ thiếu)
                            Product p = new Product();
                            p.setId(id);
                            p.setName(name);
                            p.setPrice(price);

                            OrderDetail item = new OrderDetail();
                            item.setProduct(p);
                            item.setQuantity(qty);
                            item.setPrice(price);

                            // THÊM VÀO LIST ĐỂ TÍNH TIỀN VÀ LƯU DATABASE
                            cartItems.add(item);

                            // 4. CẬP NHẬT GIAO DIỆN BẢNG BÊN PHẢI
                            refreshCartTable();

                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(dialog, "Số lượng không hợp lệ!");
                        }
                    }
                }
            }
        });

        // --- NÚT THANH TOÁN (SỬA Ở ĐÂY ĐỂ BÁO CÁO CÓ SỐ) ---
        btnPay = new JButton("💳 THANH TOÁN & IN HÓA ĐƠN");
        btnPay.addActionListener(e -> {
            try {
                // Kiểm tra danh sách thật (cartItems) thay vì nhìn bảng giao diện
                if (cartItems.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Giỏ hàng đang trống!");
                    return;
                }

                Order order = new Order();
                order.setOrderDate(LocalDateTime.now());
                order.setStatus("PAID");
                order.setTotalAmount(calculateTotal()); // Hàm này tính từ cartItems

                // QUAN TRỌNG: Gán nhân viên đang đăng nhập vào hóa đơn
                if (this.currentUser == null) {
                    JOptionPane.showMessageDialog(dialog, "Lỗi: Không tìm thấy thông tin nhân viên!");
                    return;
                }
                order.setUser(this.currentUser);

                // Lưu vào Database (Dùng danh sách cartItems)
                orderService.placeOrder(order, new ArrayList<>(cartItems));

                // Xuất hóa đơn ra file .txt
                exportInvoice(order, new ArrayList<>(cartItems));

                JOptionPane.showMessageDialog(dialog, "Thanh toán thành công!");

                // Dọn dẹp sau khi xong
                cartItems.clear();
                refreshCartTable();
                dialog.dispose();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Lỗi thanh toán: " + ex.getMessage());
            }
        });

        // Sắp xếp Layout
        dialog.add(new JScrollPane(prodTable), BorderLayout.WEST);
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        rightPanel.add(lblTotalAmount, BorderLayout.NORTH);
        rightPanel.add(btnPay, BorderLayout.SOUTH);
        dialog.add(rightPanel, BorderLayout.CENTER);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Hàm tính tổng tiền giỏ hàng
    private void updateTotal(DefaultTableModel model, JLabel label) {
        double total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            // Lấy tất cả các chữ số từ chuỗi (xóa VNĐ, dấu phẩy, dấu chấm)
            String val = model.getValueAt(i, 2).toString().replaceAll("[^0-9]", "");
            total += Double.parseDouble(val);
        }
        label.setText("TỔNG CỘNG: " + formatVND(total));
    }

    // in hóa đơn
    private void exportInvoice(Order order, List<OrderDetail> details) {
        try {
            String fileName = "HoaDon_" + order.getId() + ".txt";
            java.io.PrintWriter writer = new java.io.PrintWriter(fileName, "UTF-8");
            writer.println("---------- CAFE MANAGEMENT ----------");
            writer.println("Mã hóa đơn: " + order.getId());
            writer.println("Ngày: " + order.getOrderDate());
            writer.println("-------------------------------------");
            writer.println(String.format("%-20s %-5s %-10s", "Tên món", "SL", "Giá"));

            for (OrderDetail d : details) {
                writer.println(String.format("%-20s %-5d %-10s",
                        d.getProduct().getName(), d.getQuantity(), formatVND(d.getPrice())));
            }

            writer.println("-------------------------------------");
            writer.println("TỔNG CỘNG: " + formatVND(order.getTotalAmount()));
            writer.println("---------- HẸN GẶP LẠI ----------");
            writer.close();

            // Mở file ngay sau khi xuất (Tùy chọn)
            Desktop.getDesktop().open(new java.io.File(fileName));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Báo cáo doanh thu
    private void showRevenueReport() {
        try {
            // GỌI ĐÚNG TÊN HÀM MỚI: getRevenue(currentUser)
            List<Order> orders = orderService.getRevenue(currentUser);
            double dailyTotal = 0;

            StringBuilder report = new StringBuilder();
            report.append("📊 BÁO CÁO DOANH THU\n");
            report.append("Người xem: ").append(currentUser.getUsername()).append("\n");
            report.append("------------------------------------------\n");

            for (Order o : orders) {
                String seller = (o.getUser() != null) ? o.getUser().getUsername() : "N/A";
                report.append(String.format("HĐ #%-4d | NV: %-10s | %s\n",
                        o.getId(), seller, formatVND(o.getTotalAmount())));
                dailyTotal += o.getTotalAmount();
            }

            report.append("------------------------------------------\n");
            report.append("💰 TỔNG CỘNG: ").append(formatVND(dailyTotal));

            JTextArea textArea = new JTextArea(report.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Thống kê", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi hiển thị báo cáo: " + e.getMessage());
        }
    }
    // Trong MainDashboard.java - Đoạn xử lý thanh toán
    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng đang trống!");
            return;
        }

        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(calculateTotal());
        order.setStatus("PAID");

        // QUAN TRỌNG: Gán người bán để cột user_id không bị NULL
        order.setUser(this.currentUser);

        try {
            orderService.placeOrder(order, new ArrayList<>(cartItems));
            JOptionPane.showMessageDialog(this, "Thanh toán thành công!");

            cartItems.clear();
            refreshCartTable(); // Làm trống bảng giỏ hàng
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
        }
    }

    private void refreshCartTable() {
        // 1. Kiểm tra xem bảng đã được khởi tạo chưa
        if (cartTableModel == null) return;

        // 2. Xóa sạch các dòng cũ trên giao diện
        cartTableModel.setRowCount(0);

        // 3. Duyệt danh sách món đang có và thêm vào bảng bên phải
        for (OrderDetail item : cartItems) {
            cartTableModel.addRow(new Object[]{
                    item.getProduct().getName(),    // Tên món
                    item.getQuantity(),             // Số lượng
                    formatVND(item.getPrice()),     // Đơn giá
                    formatVND(item.getQuantity() * item.getPrice()) // Thành tiền
            });
        }

        // 4. Cập nhật nhãn tổng tiền bên dưới bảng
        if (lblTotalAmount != null) {
            lblTotalAmount.setText("TỔNG CỘNG: " + formatVND(calculateTotal()));
        }
    }

    private Double calculateTotal() {
        double total = 0.0;
        // Giả sử cartItems là List<OrderDetail> hoặc danh sách các món bạn đang chọn
        for (OrderDetail item : cartItems) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }
}