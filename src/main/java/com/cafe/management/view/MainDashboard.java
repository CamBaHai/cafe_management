package com.cafe.management.view;

import com.cafe.management.model.Role;
import com.cafe.management.model.User;
import com.cafe.management.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import com.cafe.management.model.Product;
import com.cafe.management.service.ProductService;
import com.cafe.management.model.Order;
import com.cafe.management.model.OrderDetail;

import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.cafe.management.service.OrderService;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.stream.Collectors;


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

    @Autowired
    @Lazy
    private LoginFrame loginFrame;

    // ===== PALETTE =====
    private static final Color CLR_DARK   = new Color(44, 26, 14);   // #2C1A0E
    private static final Color CLR_BROWN  = new Color(92, 51, 23);   // #5C3317
    private static final Color CLR_ACCENT = new Color(212, 137, 74); // #D4894A
    private static final Color CLR_BG     = new Color(250, 250, 248);// #FAFAF8
    private static final Color CLR_CARD   = Color.WHITE;
    private static final Color CLR_TEXT   = new Color(44, 26, 14);
    private static final Color CLR_MUTED  = new Color(154, 128, 112);// #9A8070

    private JButton btnStaffMgmt   = makeMenuButton("👥", "Nhân sự",   "Quản lý nhân viên & phân quyền");
    private JButton btnProductMgmt = makeMenuButton("☕", "Thực đơn",  "Thêm/sửa/xóa món trong menu");
    private JButton btnOrder       = makeMenuButton("🛒", "Bán hàng",  "Tạo đơn & xuất hóa đơn");
    private JButton btnReport      = makeMenuButton("📊", "Doanh thu", "Biểu đồ & thống kê hôm nay");
    private JButton btnSalary      = makeMenuButton("💰", "Tính lương","Tính lương nhân viên theo ca");

    public void setCurrentUser(User user) {
        this.currentUser = user;
        System.out.println("Đã nhận user: " + user.getUsername()); // Log kiểm tra
    }

    // ===== Factory: tạo nút menu card-style =====
    private JButton makeMenuButton(String emoji, String title, String subtitle) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hover = getModel().isRollover();
                boolean press = getModel().isPressed();
                // shadow
                if (!press) {
                    g2.setColor(new Color(44, 26, 14, hover ? 28 : 14));
                    g2.fillRoundRect(3, 5, getWidth()-6, getHeight()-4, 16, 16);
                }
                // background
                if (press) g2.setColor(new Color(235,224,215));
                else if (hover) g2.setColor(new Color(255,248,242));
                else g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth()-3, getHeight()-4, 16, 16);
                // left accent bar
                g2.setColor(hover ? CLR_ACCENT : CLR_BROWN);
                g2.fillRoundRect(0, 12, 4, getHeight()-28, 4, 4);
                // emoji
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
                g2.setColor(CLR_DARK);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(emoji, 18, 38);
                // title
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g2.setColor(CLR_DARK);
                g2.drawString(title, 18, 58);
                // subtitle
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(CLR_MUTED);
                g2.drawString(subtitle, 18, 73);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(190, 92));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public MainDashboard() {
        setTitle("Cafe Management System");
        setSize(920, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(CLR_BG);

        // ===== ROOT PANEL =====
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CLR_BG);
        setContentPane(root);

        // ===== SIDEBAR =====
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(CLR_DARK);
        sidebar.setLayout(new BorderLayout());

        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(CLR_DARK);
        logoPanel.setBorder(new EmptyBorder(28, 20, 20, 20));
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));

        JLabel logoIcon = new JLabel("☕");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        JLabel logoText = new JLabel("<html><span style='color:#FAFAF8;font-size:15px;font-weight:700'>Cafe</span><span style='color:#D4894A;font-size:15px;font-weight:700'>Mgmt</span></html>");
        JLabel logoSub  = new JLabel("<html><span style='color:rgba(250,250,248,0.4);font-size:10px'>QUẢN LÝ QUÁN</span></html>");
        logoPanel.add(logoIcon);
        logoPanel.add(Box.createVerticalStrut(6));
        logoPanel.add(logoText);
        logoPanel.add(logoSub);
        sidebar.add(logoPanel, BorderLayout.NORTH);

        // User info at bottom of sidebar
        JPanel userPanel = new JPanel();
        userPanel.setBackground(new Color(30, 15, 5));
        userPanel.setBorder(new EmptyBorder(14, 16, 14, 16));
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        JLabel userIcon = new JLabel("👤  Chưa đăng nhập");
        userIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        userIcon.setForeground(new Color(250,250,248,120));
        userPanel.add(userIcon);


// ===== NÚT ĐĂNG XUẤT =====
        // ===== NÚT ĐĂNG XUẤT (khung viền đỏ) =====
        JButton btnLogout = new JButton("🚪  Đăng xuất") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                boolean hover = getModel().isRollover();
                boolean press = getModel().isPressed();

                Color red = new Color(200, 60, 60);

                // Nền: khi hover/press thì tô đỏ nhạt, bình thường để trống (chỉ có viền)
                if (press) {
                    g2.setColor(new Color(160, 45, 45));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                } else if (hover) {
                    g2.setColor(new Color(200, 60, 60, 40));
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }

                // Viền đỏ
                g2.setColor(red);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                // Chữ
                g2.setFont(getFont());
                g2.setColor(press ? Color.WHITE : red.brighter());
                FontMetrics fm = g2.getFontMetrics();
                int textX = 14;
                int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), textX, textY);

                g2.dispose();
            }
        };
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnLogout.setForeground(new Color(250, 250, 248, 200));
        btnLogout.setBackground(new Color(30, 15, 5));
        btnLogout.setBorderPainted(false);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> handleLogout());
        userPanel.add(btnLogout);

        sidebar.add(userPanel, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);

        // ===== MAIN CONTENT =====
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(CLR_BG);
        content.setBorder(new EmptyBorder(32, 36, 32, 36));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CLR_BG);
        header.setBorder(new EmptyBorder(0, 0, 28, 0));
        JLabel titleLabel = new JLabel("Bảng điều khiển");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(CLR_DARK);
        JLabel subtitleLabel = new JLabel("Chọn chức năng để bắt đầu");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(CLR_MUTED);
        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setBackground(CLR_BG);
        titleStack.add(titleLabel);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(subtitleLabel);
        header.add(titleStack, BorderLayout.WEST);

        // Version badge
        JLabel vBadge = new JLabel("v1.0  ●  Đang hoạt động");
        vBadge.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        vBadge.setForeground(new Color(39, 100, 58));
        vBadge.setOpaque(true);
        vBadge.setBackground(new Color(220,242,224));
        vBadge.setBorder(new EmptyBorder(4,10,4,10));
        header.add(vBadge, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);

        // Card grid
        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setBackground(CLR_BG);
        grid.add(btnOrder);
        grid.add(btnProductMgmt);
        grid.add(btnStaffMgmt);
        grid.add(btnReport);
        grid.add(btnSalary);
        // Filler
        JPanel filler = new JPanel(); filler.setBackground(CLR_BG);
        grid.add(filler);
        content.add(grid, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);

        // ===== WIRE EVENTS =====
        btnStaffMgmt.addActionListener(e -> showStaffMgmtDialog());
        btnProductMgmt.addActionListener(e -> showProductMgmtDialog());
        btnOrder.addActionListener(e -> showOrderDialog());
        btnReport.addActionListener(e -> showRevenueReport());
        btnSalary.addActionListener(e -> showSalaryDialog());

    }

    // Called after login to update sidebar user label
    @Override
    public void setVisible(boolean b) {
        if (b && currentUser != null) {
            // refresh sidebar user info - find the label and update
            try {
                JPanel root = (JPanel) getContentPane();
                JPanel sidebar = (JPanel) root.getComponent(0);
                JPanel userPanel = (JPanel) sidebar.getComponent(1);
                JLabel userIcon = (JLabel) userPanel.getComponent(0);
                userIcon.setText("👤  " + currentUser.getUsername());
            } catch (Exception ignored) {}
        }
        super.setVisible(b);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn đăng xuất?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            // 1. Dọn dẹp dữ liệu phiên làm việc hiện tại
            this.currentUser = null;
            cartItems.clear();
            if (cartTableModel != null) {
                cartTableModel.setRowCount(0);
            }

            // 2. Ẩn Dashboard
            this.setVisible(false);

            // 3. Hiện lại màn hình đăng nhập
            loginFrame.setVisible(true);
        }
    }


    private void showProductMgmtDialog() {
        JDialog dialog = new JDialog(this, "Quản Lý Thực Đơn", true);
        dialog.setSize(900, 600);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.getContentPane().setBackground(CLR_BG);
        dialog.add(makeDialogHeader("☕", "Thực đơn", "Quản lý các món trong menu"), BorderLayout.NORTH);

        // --- PANEL NHẬP LIỆU (NORTH) ---
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField txtName = new JTextField();
        JTextField txtPrice = new JTextField();
        String[] categories = {"Cà phê", "Trà trái cây", "Đồ ăn", "Khác"};
        JComboBox<String> cbCategory = new JComboBox<>(categories);
        JButton btnAdd = new JButton("➕ Thêm món");
        btnAdd.setBorderPainted(false);
        btnAdd.setContentAreaFilled(false);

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
        styleTable(table);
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
            btnSalary.setVisible(true);
            btnReport.setVisible(true);
        } else if (role == Role.MANAGER) {
            btnStaffMgmt.setVisible(false);
            btnProductMgmt.setVisible(true);
            btnSalary.setVisible(true);
            btnReport.setVisible(true);
        } else {
            btnStaffMgmt.setVisible(false);
            btnProductMgmt.setVisible(false);
            btnSalary.setVisible(false);
        }
    }

    // ===== Styled dialog factory =====
    private JDialog makeStyledDialog(String title, int w, int h) {
        JDialog d = new JDialog(this, title, true);
        d.setSize(w, h);
        d.getContentPane().setBackground(CLR_BG);
        d.setLocationRelativeTo(this);
        return d;
    }

    private JPanel makeDialogHeader(String emoji, String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CLR_DARK);
        p.setBorder(new EmptyBorder(18, 24, 18, 24));
        JLabel lbl = new JLabel("<html><span style='color:#FAFAF8;font-size:15px;font-weight:700'>"
                + emoji + " " + title + "</span><br>"
                + "<span style='color:rgba(250,250,248,0.5);font-size:11px'>" + subtitle + "</span></html>");
        p.add(lbl, BorderLayout.WEST);
        return p;
    }

    private JButton makeActionBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    private void showStaffMgmtDialog() {
        List<User> userList = authService.getAllUsers();
        String[] columns = {"ID", "Tên đăng nhập", "Email", "Chức vụ"};
        DefaultTableModel staffModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (User u : userList) {
            staffModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getEmail(), u.getRole()});
        }

        JTable table = new JTable(staffModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(CLR_BROWN);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setGridColor(new Color(230,220,212));
        table.setSelectionBackground(new Color(255,240,225));

        JDialog dialog = new JDialog(this, "Quản Trị Nhân Sự", true);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(CLR_BG);
        dialog.add(makeDialogHeader("👥", "Nhân sự", "Quản lý nhân viên và phân quyền"), BorderLayout.NORTH);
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
        dialog.setSize(1000, 500);
        dialog.setLayout(new BorderLayout(10, 10));

        // --- BÊN TRÁI: DANH SÁCH MÓN ---
        String[] prodCols = {"ID", "Tên món", "Giá"};
        DefaultTableModel prodModel = new DefaultTableModel(prodCols, 0);
        JTable prodTable = new JTable(prodModel);
        styleTable(prodTable);
        refreshProductTable(prodModel);

        // --- BÊN PHẢI: GIỎ HÀNG (SỬA Ở ĐÂY) ---
        // Không dùng: DefaultTableModel cartModel = ... (vì sẽ bị trùng biến toàn cục)
        cartTableModel = new DefaultTableModel(new String[]{"Tên món", "SL", "Giá", "Tổng"}, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Bắt buộc phải có cái này để double-click hoạt động mượt
            }
        };
        cartTable = new JTable(cartTableModel);
        styleTable(cartTable);

        // Gán biến toàn cục lblTotalAmount để hàm refresh dùng được
        lblTotalAmount = new JLabel("TỔNG CỘNG: 0 VNĐ");
        lblTotalAmount.setFont(new Font("Segoe UI", Font.BOLD, 18));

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
        // --- XỬ LÝ CLICK ĐÚP ĐỂ XÓA MÓN ---
        cartTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                // Kiểm tra nếu người dùng nhấn đúp chuột (2 lần)
                if (evt.getClickCount() == 2) {
                    int row = cartTable.getSelectedRow();
                    if (row != -1) {
                        // Lấy tên món ăn để hỏi cho trực quan
                        String itemName = cartTable.getValueAt(row, 0).toString();

                        // Hiện Dialog xác nhận
                        int confirm = JOptionPane.showConfirmDialog(dialog,
                                "Bạn có chắc muốn xóa món '" + itemName + "' khỏi giỏ hàng?",
                                "Xóa món",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE);

                        if (confirm == JOptionPane.YES_OPTION) {
                            // 1. Xóa phần tử khỏi danh sách thật
                            cartItems.remove(row);

                            // 2. Cập nhật lại giao diện bảng và tính lại tổng tiền
                            refreshCartTable();
                        }
                    }
                }
            }
        });

        // --- NÚT THANH TOÁN (SỬA Ở ĐÂY ĐỂ BÁO CÁO CÓ SỐ) ---
        btnPay = new JButton("💳 THANH TOÁN & IN HÓA ĐƠN");
        btnPay.setBorderPainted(false);
        btnPay.setContentAreaFilled(false);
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
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                // 1. Xóa sạch dữ liệu trong danh sách thực tế
                cartItems.clear();

                // 2. Làm mới lại bảng giỏ hàng (sẽ thành bảng trống) và reset tổng tiền
                refreshCartTable();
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

    // ===== BÁO CÁO DOANH THU NÂNG CẤP (THEO NGÀY & TOP MÓN) =====
    private void showRevenueReport() {
        try {
            // 1. Lấy toàn bộ danh sách đơn hàng từ trước đến nay
            List<Order> allOrders = orderService.getRevenue(currentUser);

            if (allOrders == null || allOrders.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chưa có dữ liệu hóa đơn nào trong hệ thống!");
                return;
            }

            // 2. Nhóm các đơn hàng theo Ngày (LocalDate)
            Map<LocalDate, List<Order>> ordersByDateMap = allOrders.stream()
                    .collect(Collectors.groupingBy(
                            o -> o.getOrderDate().toLocalDate(),
                            LinkedHashMap::new,
                            Collectors.toList()
                    ));

            // Định dạng hiển thị ngày tháng
            DateTimeFormatter dateFormater = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            JDialog dialog = makeStyledDialog("Báo cáo Doanh thu Toàn diện", 850, 580);
            dialog.setLayout(new BorderLayout());

            // --- THANH ĐIỀU HƯỚNG & BỘ LỌC (PHÍA TRÊN) ---
            JPanel topFilterPanel = new JPanel(new BorderLayout());
            topFilterPanel.add(makeDialogHeader("📊", "Báo cáo Doanh thu", "Thống kê chi tiết theo ngày & hiệu suất"), BorderLayout.NORTH);

            JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
            controlPanel.setBackground(CLR_BG);

            JLabel lblChooseDate = new JLabel("Chọn ngày xem báo cáo:");
            lblChooseDate.setFont(new Font("Segoe UI", Font.BOLD, 12));

            JComboBox<String> cbDates = new JComboBox<>();
            cbDates.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            // Đưa các ngày có dữ liệu vào Combobox (Ngày mới nhất xếp lên đầu)
            List<LocalDate> sortedDates = new ArrayList<>(ordersByDateMap.keySet());
            sortedDates.sort((d1, d2) -> d2.compareTo(d1)); // Sắp xếp giảm dần
            for (LocalDate d : sortedDates) {
                cbDates.addItem(d.format(dateFormater));
            }

            JButton btnExportDaily = makeActionBtn("📄 Xuất báo cáo ngày (.txt)", CLR_DARK);

            controlPanel.add(lblChooseDate);
            controlPanel.add(cbDates);
            controlPanel.add(btnExportDaily);
            topFilterPanel.add(controlPanel, BorderLayout.SOUTH);
            dialog.add(topFilterPanel, BorderLayout.NORTH);

            // --- CÁC THÀNH PHẦN CHỨA DỮ LIỆU ĐỘNG (SẼ THAY ĐỔI KHI CHỌN NGÀY) ---
            Map<String, Double> revenueByStaff = new LinkedHashMap<>();

            // Model bảng món bán chạy (Bên Trái - Tab 2)
            String[] topProdCols = {"Món ăn", "Số lượng bán"};
            DefaultTableModel topProdModel = new DefaultTableModel(topProdCols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable topProdTable = new JTable(topProdModel);
            styleTable(topProdTable);

            // Model bảng danh sách hóa đơn (Bên Phải)
            String[] orderCols = {"Hóa đơn", "Nhân viên", "Doanh thu"};
            DefaultTableModel tblModel = new DefaultTableModel(orderCols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable tbl = new JTable(tblModel);
            styleTable(tbl);

            JLabel sumLabel = new JLabel("💰 Tổng doanh thu ngày: — ");
            sumLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            sumLabel.setForeground(CLR_BROWN);

            // --- TẠO BIỂU ĐỒ BẢNG LƯƠNG (Bên Trái - Tab 1) ---
            JPanel chartPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int padL = 70, padR = 20, padT = 35, padB = 60;
                    int W = getWidth() - padL - padR;
                    int H = getHeight() - padT - padB;

                    g2.setColor(CLR_BG);
                    g2.fillRect(0, 0, getWidth(), getHeight());

                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g2.setColor(CLR_DARK);
                    g2.drawString("Doanh thu theo nhân viên (VNĐ)", padL, 20);

                    if (revenueByStaff.isEmpty()) {
                        g2.setColor(CLR_MUTED);
                        g2.drawString("Không có dữ liệu", padL + W/2 - 40, padT + H/2);
                        g2.dispose(); return;
                    }

                    double maxVal = revenueByStaff.values().stream().mapToDouble(v->v).max().orElse(1);
                    int n = revenueByStaff.size();
                    int barW = Math.min(50, (W - 10*(n+1)) / n);
                    int gap  = (W - n*barW) / (n+1);

                    // Vẽ lưới trục Y
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                    for (int i = 0; i <= 4; i++) {
                        int y = padT + H - (int)(H * i / 4.0);
                        g2.setColor(new Color(225,215,207));
                        g2.drawLine(padL, y, padL + W, y);

                        double val = maxVal * i / 4.0;
                        g2.setColor(CLR_MUTED);
                        String lbl = formatVND(val).replace(" VNĐ","");
                        g2.drawString(lbl, 2, y + 4);
                    }

                    // Vẽ cột doanh thu
                    Color[] barColors = {CLR_BROWN, CLR_ACCENT, new Color(76, 139, 122), new Color(113, 94, 142)};
                    int idx = 0;
                    for (Map.Entry<String, Double> e : revenueByStaff.entrySet()) {
                        int x = padL + gap + idx*(barW+gap);
                        int barH = (int)(H * e.getValue() / maxVal);
                        int y = padT + H - barH;
                        Color c = barColors[idx % barColors.length];

                        g2.setColor(new Color(0,0,0,15));
                        g2.fillRoundRect(x+2, y+2, barW, barH, 6, 6);

                        GradientPaint gp = new GradientPaint(x, y, c.brighter(), x, y+barH, c);
                        g2.setPaint(gp);
                        g2.fillRoundRect(x, y, barW, barH, 6, 6);

                        g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                        g2.setColor(CLR_DARK);
                        String valStr = formatVND(e.getValue()).replace(" VNĐ","");
                        int vw = g2.getFontMetrics().stringWidth(valStr);
                        g2.drawString(valStr, x + (barW-vw)/2, y - 4);

                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                        String name = e.getKey().length() > 8 ? e.getKey().substring(0,7)+"…" : e.getKey();
                        int nw = g2.getFontMetrics().stringWidth(name);
                        g2.drawString(name, x + (barW-nw)/2, padT + H + 18);
                        idx++;
                    }

                    g2.setColor(CLR_BROWN);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawLine(padL, padT+H, padL+W, padT+H);
                    g2.dispose();
                }
            };

            // --- GIAO DIỆN BÊN TRÁI: DÙNG TABBED PANE ĐỂ CHỨA CẢ BIỂU ĐỒ VÀ TOP MÓN ---
            JTabbedPane leftTabbedPane = new JTabbedPane();
            leftTabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
            leftTabbedPane.addTab("📊 Biểu đồ nhân viên", chartPanel);

            JPanel topProdPanel = new JPanel(new BorderLayout());
            topProdPanel.setBackground(CLR_BG);
            topProdPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
            JLabel lblTopTitle = new JLabel("🔥 Danh sách món ăn bán chạy nhất trong ngày");
            lblTopTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblTopTitle.setBorder(new EmptyBorder(0, 0, 8, 0));
            topProdPanel.add(lblTopTitle, BorderLayout.NORTH);
            topProdPanel.add(new JScrollPane(topProdTable), BorderLayout.CENTER);
            leftTabbedPane.addTab("🔥 Top Món Bán Chạy", topProdPanel);

            // --- GIAO DIỆN BÊN PHẢI: CHI TIẾT HÓA ĐƠN ---
            JPanel rightPanel = new JPanel(new BorderLayout());
            rightPanel.setBackground(CLR_BG);
            rightPanel.setBorder(new EmptyBorder(12, 0, 12, 12));
            rightPanel.add(new JScrollPane(tbl), BorderLayout.CENTER);

            JPanel sumPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            sumPanel.setBackground(CLR_BG);
            sumPanel.add(sumLabel);
            rightPanel.add(sumPanel, BorderLayout.SOUTH);

            // Chia đôi màn hình Trái/Phải
            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
            split.setDividerLocation(430);
            split.setBackground(CLR_BG);
            split.setBorder(null);
            split.setLeftComponent(leftTabbedPane);
            split.setRightComponent(rightPanel);
            dialog.add(split, BorderLayout.CENTER);

            // =======================================================
            // LOGIC LỌC DỮ LIỆU KHI CHỌN NGÀY KHÁC NHAU TRÊN DROPDOWN
            // =======================================================
            cbDates.addActionListener(evt -> {
                String selectedDateStr = (String) cbDates.getSelectedItem();
                if (selectedDateStr == null) return;

                // Tìm lại đối tượng LocalDate chuẩn từ chuỗi String đã chọn
                LocalDate selectedDate = sortedDates.stream()
                        .filter(d -> d.format(dateFormater).equals(selectedDateStr))
                        .findFirst().orElse(null);

                if (selectedDate != null) {
                    List<Order> dayOrders = ordersByDateMap.get(selectedDate);

                    // 1. Cập nhật Doanh thu theo Nhân viên để vẽ biểu đồ
                    revenueByStaff.clear();
                    double dayTotalVal = 0;
                    for (Order o : dayOrders) {
                        String seller = (o.getUser() != null) ? o.getUser().getUsername() : "N/A";
                        revenueByStaff.merge(seller, o.getTotalAmount(), Double::sum);
                        dayTotalVal += o.getTotalAmount();
                    }

                    // 2. Cập nhật Thống kê Top Món Bán Chạy Nhất trong ngày
                    Map<String, Integer> productQtyMap = new HashMap<>();
                    for (Order o : dayOrders) {
                        // Đảm bảo đơn hàng có chứa danh sách chi tiết mặt hàng
                        if (o.getOrderDetails() != null) {
                            for (OrderDetail detail : o.getOrderDetails()) {
                                String prodName = detail.getProduct().getName();
                                productQtyMap.merge(prodName, detail.getQuantity(), Integer::sum);
                            }
                        }
                    }
                    // Sắp xếp món ăn theo số lượng giảm dần
                    List<Map.Entry<String, Integer>> sortedProds = new ArrayList<>(productQtyMap.entrySet());
                    sortedProds.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

                    topProdModel.setRowCount(0);
                    for (Map.Entry<String, Integer> entry : sortedProds) {
                        topProdModel.addRow(new Object[]{entry.getKey(), entry.getValue() + " ly/phần"});
                    }

                    // 3. Cập nhật bảng Danh sách Hóa đơn bên phải
                    tblModel.setRowCount(0);
                    for (Order o : dayOrders) {
                        String seller = (o.getUser() != null) ? o.getUser().getUsername() : "N/A";
                        tblModel.addRow(new Object[]{"#" + o.getId(), seller, formatVND(o.getTotalAmount())});
                    }

                    // 4. Cập nhật text tổng tiền ngày
                    sumLabel.setText("💰 Tổng doanh thu ngày: " + formatVND(dayTotalVal));

                    // 5. Vẽ lại biểu đồ cột nhân viên
                    chartPanel.repaint();
                }
            });

            // Kích hoạt nạp dữ liệu cho ngày đầu tiên mặc định
            if (cbDates.getItemCount() > 0) {
                cbDates.setSelectedIndex(0);
            }

            // =======================================================
            // ACTION: XUẤT BÁO CÁO DOANH THU NGÀY RA FILE .TXT
            // =======================================================
            btnExportDaily.addActionListener(e -> {
                String currentDateStr = (String) cbDates.getSelectedItem();
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new File("BaoCao_DoanhThu_Ngay_" + currentDateStr.replace("/", "-") + ".txt"));

                if (chooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                    try (FileWriter writer = new FileWriter(chooser.getSelectedFile())) {
                        writer.write("==============================================\n");
                        writer.write("       BÁO CÁO DOANH THU CAFE - NGÀY " + currentDateStr + "\n");
                        writer.write("==============================================\n\n");

                        writer.write(sumLabel.getText() + "\n\n");

                        writer.write("1. DOANH THU CHI TIẾT THEO NHÂN VIÊN:\n");
                        for (Map.Entry<String, Double> entry : revenueByStaff.entrySet()) {
                            writer.write("   - Nhân viên " + entry.getKey() + ": " + formatVND(entry.getValue()) + "\n");
                        }

                        writer.write("\n2. TOP MÓN ĂN BÁN CHẠY NHẤT TRONG NGÀY:\n");
                        for (int i = 0; i < topProdModel.getRowCount(); i++) {
                            writer.write("   Top " + (i + 1) + ". " + topProdModel.getValueAt(i, 0) + " - Đã bán: " + topProdModel.getValueAt(i, 1) + "\n");
                        }

                        writer.write("\n3. DANH SÁCH CHI TIẾT CÁC MÃ HÓA ĐƠN:\n");
                        writer.write(String.format("   %-12s %-18s %-15s\n", "Mã HĐ", "Nhân viên bán", "Số tiền"));
                        for (int i = 0; i < tblModel.getRowCount(); i++) {
                            writer.write(String.format("   %-12s %-18s %-15s\n",
                                    tblModel.getValueAt(i, 0),
                                    tblModel.getValueAt(i, 1),
                                    tblModel.getValueAt(i, 2)));
                        }

                        writer.write("\n================ BÁO CÁO KẾT THÚC ================");
                        JOptionPane.showMessageDialog(dialog, "Xuất file báo cáo ngày thành công!");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Lỗi ghi file: " + ex.getMessage());
                    }
                }
            });

            dialog.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi hiển thị báo cáo: " + e.getMessage());
        }
    }

    // ===== TÍNH LƯƠNG NHÂN VIÊN =====
    private void showSalaryDialog() {
        JDialog dialog = makeStyledDialog("Tính lương Nhân viên", 800, 550); // Tăng width một chút cho rộng rãi
        dialog.setLayout(new BorderLayout());

        // Gộp Header và Config vào 1 Panel chứa ở phía Bắc (để không bị ghi đè layout)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(makeDialogHeader("💰", "Tính lương Nhân viên", "Tính lương theo doanh thu & ca làm việc"), BorderLayout.NORTH);

        // Config panel
        JPanel config = new JPanel(new GridLayout(3, 4, 10, 10));
        config.setBackground(CLR_BG);
        config.setBorder(new EmptyBorder(16, 20, 8, 20));

        // Mức lương cơ bản/giờ
        JLabel lblBase = new JLabel("Lương cơ bản/giờ (VNĐ):");
        lblBase.setFont(new Font("Segoe UI", Font.BOLD, 12)); lblBase.setForeground(CLR_DARK);
        JTextField txtBase = new JTextField("25000");
        txtBase.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Số giờ làm
        JLabel lblHours = new JLabel("Số giờ làm trong tháng:");
        lblHours.setFont(new Font("Segoe UI", Font.BOLD, 12)); lblHours.setForeground(CLR_DARK);
        JTextField txtHours = new JTextField("160");
        txtHours.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Hoa hồng % doanh thu
        JLabel lblComm = new JLabel("Hoa hồng doanh thu (%):");
        lblComm.setFont(new Font("Segoe UI", Font.BOLD, 12)); lblComm.setForeground(CLR_DARK);
        JTextField txtComm = new JTextField("2");
        txtComm.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton btnCalc = makeActionBtn("⚙ Tính lương cá nhân", CLR_BROWN);

        // Mặc định khóa (disable) các ô nhập liệu khi chưa chọn nhân viên
        txtBase.setEnabled(false);
        txtHours.setEnabled(false);
        txtComm.setEnabled(false);
        btnCalc.setEnabled(false);

        config.add(lblBase);    config.add(txtBase);
        config.add(lblHours);   config.add(txtHours);
        config.add(lblComm);    config.add(txtComm);
        config.add(new JLabel()); config.add(new JLabel());
        config.add(new JLabel()); config.add(new JLabel());
        config.add(new JLabel()); config.add(btnCalc);

        topPanel.add(config, BorderLayout.CENTER);
        dialog.add(topPanel, BorderLayout.NORTH);

        // Result table
        String[] cols = {"Nhân viên", "Chức vụ", "Doanh thu cá nhân", "Lương cơ bản", "Hoa hồng", "Tổng lương"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(CLR_BROWN);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setGridColor(new Color(230,220,212));
        table.setSelectionBackground(new Color(255,240,225));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Chỉ cho phép chọn 1 dòng

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(CLR_BG);
        tablePanel.setBorder(new EmptyBorder(0, 12, 0, 12));
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(tablePanel, BorderLayout.CENTER);

        // Bottom bar
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(CLR_BG);
        bottomBar.setBorder(new EmptyBorder(8, 20, 16, 20));
        JLabel grandTotal = new JLabel("Tổng quỹ lương: " + formatVND(0.0));
        grandTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        grandTotal.setForeground(CLR_BROWN);
        JButton btnExport = makeActionBtn("📄 Xuất bảng lương (.txt)", CLR_DARK);
        bottomBar.add(grandTotal, BorderLayout.WEST);
        bottomBar.add(btnExport, BorderLayout.EAST);
        dialog.add(bottomBar, BorderLayout.SOUTH);

        // ==========================================
        // 1. TẢI DỮ LIỆU LÊN BẢNG NGAY KHI MỞ DIALOG
        // ==========================================
        try {
            List<Order> allOrders = orderService.getRevenue(currentUser);
            List<User> allUsers = authService.getAllUsers();

            Map<String, Double> revenueMap = new LinkedHashMap<>();
            for (User u : allUsers) revenueMap.put(u.getUsername(), 0.0);

            for (Order o : allOrders) {
                if (o.getUser() != null) {
                    revenueMap.merge(o.getUser().getUsername(), o.getTotalAmount(), Double::sum);
                }
            }

            model.setRowCount(0); // Xóa trắng bảng
            for (User u : allUsers) {
                double rev = revenueMap.getOrDefault(u.getUsername(), 0.0);
                model.addRow(new Object[]{
                        u.getUsername(),
                        u.getRole().name(),
                        formatVND(rev),
                        formatVND(0.0), // Mặc định Lương cơ bản = 0
                        formatVND(0.0), // Mặc định Hoa hồng = 0
                        formatVND(0.0)  // Mặc định Tổng lương = 0
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog, "Lỗi tải dữ liệu nhân viên: " + ex.getMessage());
        }

        // ==========================================
        // 2. SỰ KIỆN CHỌN NHÂN VIÊN TRÊN BẢNG
        // ==========================================
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                // Mở khóa các ô cấu hình khi đã chọn 1 nhân viên
                txtBase.setEnabled(true);
                txtHours.setEnabled(true);
                txtComm.setEnabled(true);
                btnCalc.setEnabled(true);
            }
        });

        // ==========================================
        // 3. ACTION: TÍNH LƯƠNG CHO NHÂN VIÊN ĐANG CHỌN
        // ==========================================
        btnCalc.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) return; // Nếu chưa chọn ai thì thoát

            try {
                double basePerHour  = Double.parseDouble(txtBase.getText().replace(",","").trim());
                int    hours        = Integer.parseInt(txtHours.getText().trim());
                double commPct      = Double.parseDouble(txtComm.getText().trim()) / 100.0;
                double baseSalary   = basePerHour * hours;

                // Lấy doanh thu từ cột số 2 của dòng đang chọn (Loại bỏ các ký tự không phải số)
                String revStr = table.getValueAt(selectedRow, 2).toString().replaceAll("[^0-9]", "");
                double rev = Double.parseDouble(revStr);

                double comm = rev * commPct;
                double total = baseSalary + comm;

                // Cập nhật lại dữ liệu vào đúng dòng đang chọn
                model.setValueAt(formatVND(baseSalary), selectedRow, 3); // Cột Lương cơ bản
                model.setValueAt(formatVND(comm), selectedRow, 4);       // Cột Hoa hồng
                model.setValueAt(formatVND(total), selectedRow, 5);      // Cột Tổng lương

                // Cộng dồn lại Tổng quỹ lương của tất cả các dòng
                double grandTotalVal = 0;
                for (int i = 0; i < model.getRowCount(); i++) {
                    String totalStr = model.getValueAt(i, 5).toString().replaceAll("[^0-9]", "");
                    if (!totalStr.isEmpty()) {
                        grandTotalVal += Double.parseDouble(totalStr);
                    }
                }
                grandTotal.setText("Tổng quỹ lương tháng: " + formatVND(grandTotalVal));

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập đúng định dạng số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Lỗi: " + ex.getMessage());
            }
        });

        // Nút Export (Chú ý: Đã đưa ra ngoài vòng lặp btnCalc để tránh dán đè sự kiện)
        btnExport.addActionListener(ev -> {
            // Lấy lại tổng quỹ lương hiện tại từ Label
            String currentGrandStr = grandTotal.getText().replaceAll("[^0-9]", "");
            double currentGrand = currentGrandStr.isEmpty() ? 0 : Double.parseDouble(currentGrandStr);

            exportSalaryReport(model,
                    Double.parseDouble(txtBase.getText().replace(",","").trim()),
                    Integer.parseInt(txtHours.getText().trim()),
                    Double.parseDouble(txtComm.getText().trim()) / 100.0,
                    currentGrand);
        });

        dialog.setVisible(true);
    }

    private void exportSalaryReport(DefaultTableModel model, double basePerHour, int hours, double commPct, double grandTotal) {
        try {
            String fileName = "BangLuong_" + java.time.LocalDate.now() + ".txt";
            java.io.PrintWriter w = new java.io.PrintWriter(fileName, "UTF-8");
            w.println("========== BẢNG LƯƠNG NHÂN VIÊN ==========");
            w.println("Ngày xuất: " + LocalDateTime.now());
            w.println("Lương cơ bản/giờ: " + formatVND(basePerHour));
            w.println("Số giờ làm: " + hours + " giờ");
            w.println("Hoa hồng doanh thu: " + (int)(commPct*100) + "%");
            w.println("-------------------------------------------");
            w.println(String.format("%-14s %-10s %-16s %-14s %-12s %-14s",
                    "Nhân viên","Chức vụ","DT cá nhân","Lương CB","Hoa hồng","Tổng lương"));
            w.println("-------------------------------------------");
            for (int i = 0; i < model.getRowCount(); i++) {
                w.println(String.format("%-14s %-10s %-16s %-14s %-12s %-14s",
                        model.getValueAt(i,0), model.getValueAt(i,1),
                        model.getValueAt(i,2), model.getValueAt(i,3),
                        model.getValueAt(i,4), model.getValueAt(i,5)));
            }
            w.println("-------------------------------------------");
            w.println("TỔNG QUỸ LƯƠNG: " + formatVND(grandTotal));
            w.println("=========================================");
            w.close();
            Desktop.getDesktop().open(new java.io.File(fileName));
            JOptionPane.showMessageDialog(this, "Đã xuất: " + fileName);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + ex.getMessage());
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
    private void styleTable(JTable table) {
        // Tùy chỉnh Font và chiều cao dòng
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(111, 78, 55)); // Đổi màu nền khi chọn dòng thành Sữa đậm
        table.setSelectionForeground(Color.WHITE); // Chữ màu trắng khi được chọn
        table.setShowGrid(false); // Bỏ đường kẻ lưới mặc định nhìn cho mượt
        table.setIntercellSpacing(new Dimension(0, 0));

        // Tùy chỉnh Header (Tiêu đề bảng)
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(62, 39, 35)); // Nền Cà phê đen
        table.getTableHeader().setForeground(Color.WHITE); // Chữ trắng
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder()); // Bỏ viền
        ((DefaultTableCellRenderer)table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
    }
}