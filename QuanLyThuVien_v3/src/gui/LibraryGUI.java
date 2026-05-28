package gui;

import manager.BookManager;
import manager.LoanManager;
import manager.ReaderManager;
import model.Book;
import model.LoanStatus;
import model.LoanTicket;
import model.Reader;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class LibraryGUI extends JFrame {

    // ===== MANAGERS =====
    private BookManager bookManager;
    private ReaderManager readerManager;
    private LoanManager loanManager;

    // ===== LAYOUT =====
    private JPanel cardPanel;
    private CardLayout cardLayout;

    // ===== BỘ MÀU SÁNG =====
    private static final Color BG_MAIN       = new Color(245, 247, 250);
    private static final Color BG_WHITE      = new Color(255, 255, 255);
    private static final Color BG_HOVER      = new Color(235, 240, 248);
    private static final Color BG_INPUT      = new Color(250, 251, 253);
    private static final Color ACCENT_TEAL   = new Color(14, 160, 133);
    private static final Color ACCENT_AMBER  = new Color(217, 119, 6);
    private static final Color ACCENT_RED    = new Color(220, 38, 38);
    private static final Color ACCENT_BLUE   = new Color(37, 99, 235);
    private static final Color TEXT_PRIMARY  = new Color(17, 24, 39);
    private static final Color TEXT_MUTED    = new Color(107, 114, 128);
    private static final Color TEXT_LIGHT    = new Color(156, 163, 175);
    private static final Color BORDER_COLOR  = new Color(209, 213, 219);
    private static final Color TABLE_ALT_ROW = new Color(249, 250, 251);
    private static final Color SIDEBAR_BG    = new Color(30, 41, 59);
    private static final Color SIDEBAR_HOVER = new Color(51, 65, 85);
    private static final Color SIDEBAR_ACTIVE_BG = new Color(14, 160, 133);

    private static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_LABEL    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_INPUT    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TABLE    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BTN      = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_SIDEBAR  = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_LOGO     = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_STAT_NUM = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font FONT_STAT_LBL = new Font("Segoe UI", Font.PLAIN, 12);

    private JButton activeMenuBtn = null;

    public LibraryGUI() {
        bookManager = new BookManager();
        readerManager = new ReaderManager();
        loanManager = new LoanManager(bookManager, readerManager);

        setTitle("Thư Viện Số — Quản Lý Toàn Diện");
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BG_MAIN);

        createSidebar();

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(BG_MAIN);

        cardPanel.add(createDashboardPanel(), "DASHBOARD");
        cardPanel.add(createBookPanel(),      "BOOK");
        cardPanel.add(createReaderPanel(),    "READER");
        cardPanel.add(createLoanPanel(),      "LOAN");
        cardPanel.add(createStatsPanel(),     "STATS");

        add(cardPanel, BorderLayout.CENTER);
    }

    // =====================================================================
    // SIDEBAR (nền tối, chữ sáng — tương phản cao)
    // =====================================================================
    private void createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(51, 65, 85)));

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        logoPanel.setBackground(SIDEBAR_BG);
        logoPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        JLabel lblLogo = new JLabel("\uD83D\uDCDA THƯ VIỆN SỐ");
        lblLogo.setFont(FONT_LOGO);
        lblLogo.setForeground(ACCENT_TEAL);
        logoPanel.add(lblLogo);

        // Menu
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        JButton btnDash   = createSidebarButton("  Tổng Quan",        "DASHBOARD", "\uD83C\uDFE0");
        JButton btnBook   = createSidebarButton("  Quản Lý Sách",     "BOOK",      "\uD83D\uDCDA");
        JButton btnReader = createSidebarButton("  Quản Lý Độc Giả",  "READER",    "\uD83D\uDC65");
        JButton btnLoan   = createSidebarButton("  Mượn / Trả Sách",  "LOAN",      "\uD83D\uDD04");
        JButton btnStats  = createSidebarButton("  Báo Cáo Thống Kê", "STATS",     "\uD83D\uDCCA");

        menuPanel.add(btnDash);
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(btnBook);
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(btnReader);
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(btnLoan);
        menuPanel.add(Box.createVerticalStrut(4));
        menuPanel.add(btnStats);

        // Nút thoát
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        bottomPanel.setBackground(SIDEBAR_BG);
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(51, 65, 85)));
        JButton btnExit = new JButton("\u23FB  Thoát Hệ Thống");
        styleSidebarExitButton(btnExit);
        btnExit.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn thoát?", "Xác nhận thoát", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) System.exit(0);
        });
        bottomPanel.add(btnExit);

        sidebar.add(logoPanel,   BorderLayout.NORTH);
        sidebar.add(menuPanel,   BorderLayout.CENTER);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);

        setActiveButton(btnDash);
    }

    private JButton createSidebarButton(String text, String cardName, String icon) {
        JButton btn = new JButton(icon + text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getClientProperty("active") != null) {
                    g2.setColor(SIDEBAR_ACTIVE_BG);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                } else if (getModel().isRollover()) {
                    g2.setColor(SIDEBAR_HOVER);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SIDEBAR);
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(new Color(0,0,0,0));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 12));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            cardLayout.show(cardPanel, cardName);
            setActiveButton(btn);
        });
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (btn.getClientProperty("active") == null) btn.setForeground(Color.WHITE); btn.repaint(); }
            public void mouseExited(MouseEvent e)  { if (btn.getClientProperty("active") == null) btn.setForeground(new Color(203, 213, 225)); btn.repaint(); }
        });
        return btn;
    }

    private void setActiveButton(JButton btn) {
        if (activeMenuBtn != null) {
            activeMenuBtn.putClientProperty("active", null);
            activeMenuBtn.setForeground(new Color(203, 213, 225));
            activeMenuBtn.repaint();
        }
        activeMenuBtn = btn;
        btn.putClientProperty("active", true);
        btn.setForeground(Color.WHITE);
        btn.repaint();
    }

    private void styleSidebarExitButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(new Color(252, 165, 165));
        btn.setBackground(new Color(0,0,0,0));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 36));
    }

    // =====================================================================
    // DASHBOARD
    // =====================================================================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_MAIN);
        JLabel lblWelcome = new JLabel("Chào Mừng Đến Thư Viện Số");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblWelcome.setForeground(TEXT_PRIMARY);
        JLabel lblDate = new JLabel("Ngày: " + LocalDate.now().toString());
        lblDate.setFont(FONT_LABEL);
        lblDate.setForeground(TEXT_MUTED);
        header.add(lblWelcome, BorderLayout.WEST);
        header.add(lblDate, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsRow.setBackground(BG_MAIN);

        int totalBooks   = bookManager.getAll().size();
        int totalReaders = readerManager.getAll().size();
        List<LoanTicket> allLoans = loanManager.getAll();
        long activeLoans  = allLoans.stream().filter(t -> t.getStatus() == LoanStatus.DANG_MUON).count();
        long overdueLoans = allLoans.stream().filter(t -> t.getStatus() == LoanStatus.QUA_HAN).count();

        cardsRow.add(createDashCard("Đầu Sách",   String.valueOf(totalBooks),   "\uD83D\uDCDA", ACCENT_TEAL));
        cardsRow.add(createDashCard("Độc Giả",    String.valueOf(totalReaders), "\uD83D\uDC65", ACCENT_BLUE));
        cardsRow.add(createDashCard("Đang Mượn",  String.valueOf(activeLoans),  "\uD83D\uDD04", ACCENT_AMBER));
        cardsRow.add(createDashCard("Quá Hạn",    String.valueOf(overdueLoans), "\u26A0\uFE0F",  ACCENT_RED));
        panel.add(cardsRow, BorderLayout.CENTER);

        JPanel quickPanel = new JPanel(new BorderLayout(0, 12));
        quickPanel.setBackground(BG_MAIN);
        JLabel lblQuick = makeLabel("Thao Tác Nhanh", TEXT_MUTED, FONT_SUBTITLE);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btnRow.setBackground(BG_MAIN);
        JButton q1 = makePillButton("+ Thêm Sách Mới",  ACCENT_TEAL);
        JButton q2 = makePillButton("+ Thêm Độc Giả",   ACCENT_BLUE);
        JButton q3 = makePillButton("Lập Phiếu Mượn",   ACCENT_AMBER);
        q1.addActionListener(e -> cardLayout.show(cardPanel, "BOOK"));
        q2.addActionListener(e -> cardLayout.show(cardPanel, "READER"));
        q3.addActionListener(e -> cardLayout.show(cardPanel, "LOAN"));
        btnRow.add(q1); btnRow.add(q2); btnRow.add(q3);
        quickPanel.add(lblQuick, BorderLayout.NORTH);
        quickPanel.add(btnRow, BorderLayout.CENTER);
        panel.add(quickPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createDashCard(String label, String value, String icon, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
                // Shadow effect via border
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout(0, 8));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel lIcon = new JLabel(icon + "  " + label);
        lIcon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lIcon.setForeground(accent);

        JLabel lValue = new JLabel(value);
        lValue.setFont(FONT_STAT_NUM);
        lValue.setForeground(TEXT_PRIMARY);

        card.add(lIcon,  BorderLayout.NORTH);
        card.add(lValue, BorderLayout.CENTER);
        return card;
    }

    // =====================================================================
    // QUẢN LÝ SÁCH
    // =====================================================================
    private JPanel createBookPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panel.add(makePanelHeader("Quản Lý Danh Mục Sách", "\uD83D\uDCDA"), BorderLayout.NORTH);

        JTextField txtId       = makeInput();
        JTextField txtTitle    = makeInput();
        JTextField txtAuthor   = makeInput();
        JTextField txtCategory = makeInput();
        JTextField txtTotal    = makeInput();
        JTextField txtAvail    = makeInput();

        String[][] bookFields = {
            {"Mã Sách *", null}, {"Tiêu Đề *", null},
            {"Tác Giả", null},   {"Thể Loại", null},
            {"Tổng Số Lượng", null}, {"Số Lượng Sẵn Có", null}
        };
        JTextField[] bookInputs = {txtId, txtTitle, txtAuthor, txtCategory, txtTotal, txtAvail};
        JPanel formCard = makeFormCard("Thông Tin Sách", bookFields, bookInputs);

        JTextField txtSearch = makeInput();
        txtSearch.setPreferredSize(new Dimension(220, 34));
        JComboBox<String> cbSearch = makeCombo(new String[]{"Tiêu Đề", "Tác Giả", "Thể Loại"});
        JButton btnSearch = makeSmallButton("Tìm", ACCENT_TEAL);
        JButton btnReset  = makeSmallButton("Xóa Lọc", BORDER_COLOR);
        JPanel searchBar  = makeSearchBar(txtSearch, cbSearch, btnSearch, btnReset);

        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.setBackground(BG_MAIN);
        topPanel.add(formCard, BorderLayout.CENTER);
        topPanel.add(searchBar, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = {"Mã Sách", "Tiêu Đề", "Tác Giả", "Thể Loại", "Tổng Số", "Sẵn Có"};
        DefaultTableModel tableModel = makeTableModel(cols);
        JTable table = makeTable(tableModel);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(row % 2 == 0 ? BG_WHITE : TABLE_ALT_ROW);
                setForeground(TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) { setBackground(new Color(14, 160, 133, 40)); setForeground(TEXT_PRIMARY); }
                if (!sel && col == 5) {
                    try {
                        int v = Integer.parseInt(val.toString());
                        if (v == 0) setForeground(ACCENT_RED);
                        else if (v <= 2) setForeground(ACCENT_AMBER);
                        else setForeground(ACCENT_TEAL);
                    } catch (Exception ignored) {}
                }
                return this;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(tableModel.getValueAt(row, 0).toString()); txtId.setEditable(false);
                txtTitle.setText(tableModel.getValueAt(row, 1).toString());
                txtAuthor.setText(tableModel.getValueAt(row, 2).toString());
                txtCategory.setText(tableModel.getValueAt(row, 3).toString());
                txtTotal.setText(tableModel.getValueAt(row, 4).toString());
                txtAvail.setText(tableModel.getValueAt(row, 5).toString());
            }
        });

        panel.add(new JScrollPane(table) {{
            setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            getViewport().setBackground(BG_WHITE);
            styleScrollBar(getVerticalScrollBar());
        }}, BorderLayout.CENTER);

        Runnable loadAll = () -> {
            tableModel.setRowCount(0);
            for (Book b : bookManager.getAll())
                tableModel.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getTotalQuantity(), b.getAvailableQuantity()});
        };
        loadAll.run();

        btnSearch.addActionListener(e -> {
            String kw = txtSearch.getText().trim();
            if (kw.isEmpty()) { loadAll.run(); return; }
            String type = cbSearch.getSelectedItem().toString();
            List<Book> result = type.equals("Tiêu Đề") ? bookManager.searchByTitle(kw)
                    : type.equals("Tác Giả") ? bookManager.searchByAuthor(kw)
                    : bookManager.filterByCategory(kw);
            tableModel.setRowCount(0);
            result.forEach(b -> tableModel.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getTotalQuantity(), b.getAvailableQuantity()}));
        });
        btnReset.addActionListener(e -> { txtSearch.setText(""); loadAll.run(); });

        JButton btnAdd    = makeActionBtn("+ Thêm Mới",  ACCENT_TEAL);
        JButton btnEdit   = makeActionBtn("\u270E Cập Nhật",  ACCENT_BLUE);
        JButton btnDelete = makeActionBtn("\u2715 Xóa Sách",  ACCENT_RED);
        JButton btnClear  = makeActionBtn("\u21BA Làm Mới",  new Color(99, 102, 241));

        btnAdd.addActionListener(e -> {
            try {
                String id = txtId.getText().trim(); String title = txtTitle.getText().trim();
                if (id.isEmpty() || title.isEmpty()) { showErr("Mã Sách và Tiêu Đề không được để trống!"); return; }
                int total = Integer.parseInt(txtTotal.getText().trim());
                int avail = Integer.parseInt(txtAvail.getText().trim());
                if (avail > total) { showErr("Số lượng sẵn có không thể lớn hơn tổng số lượng!"); return; }
                if (total < 0 || avail < 0) { showErr("Số lượng phải là số không âm!"); return; }
                Book b = new Book(id, title, txtAuthor.getText().trim(), txtCategory.getText().trim(), total, avail);
                if (bookManager.add(b)) { showOk("Thêm sách mới thành công!"); loadAll.run(); btnClear.doClick(); }
                else showErr("Mã sách đã tồn tại hoặc dữ liệu không hợp lệ!");
            } catch (NumberFormatException ex) { showErr("Số lượng phải là số nguyên!"); }
        });

        btnEdit.addActionListener(e -> {
            try {
                String id = txtId.getText().trim();
                if (id.isEmpty()) { showErr("Vui lòng chọn một cuốn sách trong bảng!"); return; }
                int total = Integer.parseInt(txtTotal.getText().trim());
                int avail = Integer.parseInt(txtAvail.getText().trim());
                if (avail > total) { showErr("Số lượng sẵn có không thể lớn hơn tổng số lượng!"); return; }
                if (total < 0 || avail < 0) { showErr("Số lượng phải là số không âm!"); return; }
                Book b = new Book(id, txtTitle.getText().trim(), txtAuthor.getText().trim(), txtCategory.getText().trim(), total, avail);
                if (bookManager.edit(b)) { showOk("Cập nhật thông tin sách thành công!"); loadAll.run(); }
                else showErr("Không tìm thấy sách hoặc dữ liệu không hợp lệ!");
            } catch (NumberFormatException ex) { showErr("Số lượng phải là số nguyên!"); }
        });

        btnDelete.addActionListener(e -> {
            String id = txtId.getText().trim();
            if (id.isEmpty()) { showErr("Vui lòng chọn một cuốn sách trong bảng!"); return; }
            if (bookManager.hasActiveLoans(id, loanManager)) { showErr("Không thể xóa! Sách này đang có phiếu mượn chưa trả."); return; }
            if (confirm("Xóa sách \"" + txtTitle.getText().trim() + "\"?\nHành động này không thể hoàn tác.")) {
                if (bookManager.delete(id)) { showOk("Đã xóa sách thành công!"); loadAll.run(); btnClear.doClick(); }
                else showErr("Không tìm thấy mã sách!");
            }
        });

        btnClear.addActionListener(e -> {
            clearFields(new JTextField[]{txtId, txtTitle, txtAuthor, txtCategory, txtTotal, txtAvail});
            txtId.setEditable(true); table.clearSelection();
        });

        panel.add(makeActionBar(new JButton[]{btnAdd, btnEdit, btnDelete, btnClear}), BorderLayout.SOUTH);
        return panel;
    }

    // =====================================================================
    // QUẢN LÝ ĐỘC GIẢ
    // =====================================================================
    private JPanel createReaderPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panel.add(makePanelHeader("Quản Lý Độc Giả", "\uD83D\uDC65"), BorderLayout.NORTH);

        JTextField txtId    = makeInput();
        JTextField txtName  = makeInput();
        JTextField txtPhone = makeInput();
        JTextField txtEmail = makeInput();

        String[][] fields = {{"Mã Độc Giả *", null}, {"Họ và Tên *", null}, {"Số Điện Thoại", null}, {"Email", null}};
        JTextField[] inputs = {txtId, txtName, txtPhone, txtEmail};
        JPanel formCard = makeFormCard("Thông Tin Độc Giả", fields, inputs);

        JTextField txtSearch = makeInput(); txtSearch.setPreferredSize(new Dimension(220, 34));
        JComboBox<String> cbSearch = makeCombo(new String[]{"Họ Tên", "Số Điện Thoại"});
        JButton btnSearch = makeSmallButton("Tìm", ACCENT_TEAL);
        JButton btnReset  = makeSmallButton("Xóa Lọc", BORDER_COLOR);
        JPanel searchBar  = makeSearchBar(txtSearch, cbSearch, btnSearch, btnReset);

        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.setBackground(BG_MAIN);
        topPanel.add(formCard, BorderLayout.CENTER);
        topPanel.add(searchBar, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = {"Mã Độc Giả", "Họ Tên", "Số Điện Thoại", "Email"};
        DefaultTableModel tableModel = makeTableModel(cols);
        JTable table = makeTable(tableModel);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtId.setText(tableModel.getValueAt(row, 0).toString()); txtId.setEditable(false);
                txtName.setText(tableModel.getValueAt(row, 1).toString());
                txtPhone.setText(tableModel.getValueAt(row, 2).toString());
                txtEmail.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        panel.add(new JScrollPane(table) {{
            setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            getViewport().setBackground(BG_WHITE);
            styleScrollBar(getVerticalScrollBar());
        }}, BorderLayout.CENTER);

        Runnable loadAll = () -> {
            tableModel.setRowCount(0);
            readerManager.getAll().forEach(r -> tableModel.addRow(new Object[]{r.getReaderId(), r.getFullName(), r.getPhone(), r.getEmail()}));
        };
        loadAll.run();

        btnSearch.addActionListener(e -> {
            String kw = txtSearch.getText().trim();
            if (kw.isEmpty()) { loadAll.run(); return; }
            List<Reader> res = cbSearch.getSelectedItem().toString().equals("Họ Tên")
                    ? readerManager.searchByName(kw) : readerManager.searchByPhone(kw);
            tableModel.setRowCount(0);
            res.forEach(r -> tableModel.addRow(new Object[]{r.getReaderId(), r.getFullName(), r.getPhone(), r.getEmail()}));
        });
        btnReset.addActionListener(e -> { txtSearch.setText(""); loadAll.run(); });

        JButton btnAdd    = makeActionBtn("+ Thêm Mới",  ACCENT_TEAL);
        JButton btnEdit   = makeActionBtn("\u270E Cập Nhật",  ACCENT_BLUE);
        JButton btnDelete = makeActionBtn("\u2715 Xóa",       ACCENT_RED);
        JButton btnClear  = makeActionBtn("\u21BA Làm Mới", new Color(99, 102, 241));

        btnAdd.addActionListener(e -> {
            Reader r = new Reader(txtId.getText().trim(), txtName.getText().trim(), txtPhone.getText().trim(), txtEmail.getText().trim());
            String err = readerManager.validate(r);
            if (err != null) { showErr(err); return; }
            if (readerManager.add(r)) { showOk("Thêm độc giả thành công!"); loadAll.run(); btnClear.doClick(); }
            else showErr("Mã độc giả hoặc số điện thoại đã tồn tại!");
        });

        btnEdit.addActionListener(e -> {
            if (txtId.getText().trim().isEmpty()) { showErr("Vui lòng chọn một độc giả trong bảng!"); return; }
            Reader r = new Reader(txtId.getText().trim(), txtName.getText().trim(), txtPhone.getText().trim(), txtEmail.getText().trim());
            String err = readerManager.validate(r);
            if (err != null) { showErr(err); return; }
            if (readerManager.edit(r)) { showOk("Cập nhật thông tin thành công!"); loadAll.run(); }
            else showErr("Không tìm thấy độc giả hoặc số điện thoại đã được dùng!");
        });

        btnDelete.addActionListener(e -> {
            String id = txtId.getText().trim();
            if (id.isEmpty()) { showErr("Vui lòng chọn một độc giả trong bảng!"); return; }
            if (readerManager.hasActiveLoans(id, loanManager)) { showErr("Không thể xóa! Độc giả này đang có sách chưa trả."); return; }
            if (confirm("Xóa độc giả \"" + txtName.getText().trim() + "\"?\nHành động này không thể hoàn tác.")) {
                if (readerManager.delete(id)) { showOk("Xóa độc giả thành công!"); loadAll.run(); btnClear.doClick(); }
                else showErr("Không tìm thấy mã độc giả!");
            }
        });

        btnClear.addActionListener(e -> { clearFields(inputs); txtId.setEditable(true); table.clearSelection(); });

        panel.add(makeActionBar(new JButton[]{btnAdd, btnEdit, btnDelete, btnClear}), BorderLayout.SOUTH);
        return panel;
    }

    // =====================================================================
    // MƯỢN / TRẢ SÁCH
    // =====================================================================
    private JPanel createLoanPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panel.add(makePanelHeader("Nghiệp Vụ Mượn / Trả Sách", "\uD83D\uDD04"), BorderLayout.NORTH);

        JTextField txtTicketId   = makeInput();
        JTextField txtReaderId   = makeInput();
        JTextField txtBookId     = makeInput();
        JTextField txtBorrowDate = makeInput();
        txtBorrowDate.setText(LocalDate.now().toString());
        JTextField txtDueDate    = makeInput();
        txtDueDate.setText(LocalDate.now().plusDays(14).toString());

        String[][] fields = {
            {"Mã Phiếu *", null}, {"Mã Độc Giả *", null},
            {"Mã Sách *", null},  {"Ngày Mượn (YYYY-MM-DD)", null},
            {"Hạn Trả (YYYY-MM-DD)", null}, {"", null}
        };
        JTextField[] inputs = {txtTicketId, txtReaderId, txtBookId, txtBorrowDate, txtDueDate, null};
        JPanel formCard = makeFormCard("Lập Phiếu Mượn Sách", fields, inputs);

        JLabel lblReaderInfo = makeLabel("", TEXT_MUTED, FONT_LABEL);
        JLabel lblBookInfo   = makeLabel("", TEXT_MUTED, FONT_LABEL);
        txtReaderId.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                Reader r = readerManager.getReaderById(txtReaderId.getText().trim());
                lblReaderInfo.setText(r != null ? "\u2714 " + r.getFullName() + " — " + r.getPhone() : "\u2718 Không tìm thấy độc giả");
                lblReaderInfo.setForeground(r != null ? ACCENT_TEAL : ACCENT_RED);
            }
        });
        txtBookId.addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                Book b = bookManager.getBookById(txtBookId.getText().trim());
                lblBookInfo.setText(b != null ? "\u2714 " + b.getTitle() + " — Còn: " + b.getAvailableQuantity() : "\u2718 Không tìm thấy sách");
                lblBookInfo.setForeground(b != null && b.getAvailableQuantity() > 0 ? ACCENT_TEAL : ACCENT_RED);
            }
        });

        JPanel infoRow = new JPanel(new GridLayout(1, 2, 16, 0));
        infoRow.setBackground(BG_MAIN);
        infoRow.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
        infoRow.add(lblReaderInfo);
        infoRow.add(lblBookInfo);

        JPanel topPanel = new JPanel(new BorderLayout(0, 4));
        topPanel.setBackground(BG_MAIN);
        topPanel.add(formCard, BorderLayout.CENTER);
        topPanel.add(infoRow, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = {"Mã Phiếu", "Mã Độc Giả", "Mã Sách", "Ngày Mượn", "Hạn Trả", "Ngày Trả", "Trạng Thái"};
        DefaultTableModel tableModel = makeTableModel(cols);
        JTable table = makeTable(tableModel);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(row % 2 == 0 ? BG_WHITE : TABLE_ALT_ROW);
                setForeground(TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!sel && col == 6) {
                    String s = val != null ? val.toString() : "";
                    if (s.equals("DANG_MUON"))  setForeground(ACCENT_AMBER);
                    else if (s.equals("DA_TRA")) setForeground(ACCENT_TEAL);
                    else if (s.equals("QUA_HAN")) setForeground(ACCENT_RED);
                }
                if (sel) { setBackground(new Color(37, 99, 235, 30)); setForeground(TEXT_PRIMARY); }
                return this;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtTicketId.setText(tableModel.getValueAt(row, 0).toString()); txtTicketId.setEditable(false);
                txtReaderId.setText(tableModel.getValueAt(row, 1).toString());
                txtBookId.setText(tableModel.getValueAt(row, 2).toString());
                txtBorrowDate.setText(tableModel.getValueAt(row, 3).toString());
                txtDueDate.setText(tableModel.getValueAt(row, 4).toString());
            }
        });

        panel.add(new JScrollPane(table) {{
            setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
            getViewport().setBackground(BG_WHITE);
            styleScrollBar(getVerticalScrollBar());
        }}, BorderLayout.CENTER);

        Runnable loadAll = () -> {
            tableModel.setRowCount(0);
            loanManager.getAll().forEach(t -> tableModel.addRow(new Object[]{
                t.getTicketId(), t.getReaderId(), t.getBookId(),
                t.getBorrowDate(), t.getDueDate(),
                t.getReturnDate() != null ? t.getReturnDate() : "—",
                t.getStatus()
            }));
        };
        loadAll.run();

        JButton btnBorrow = makeActionBtn("\u25CE Cho Mượn Sách", ACCENT_TEAL);
        JButton btnReturn = makeActionBtn("\u21A9 Nhận Trả Sách", ACCENT_BLUE);
        JButton btnDelete = makeActionBtn("\u2715 Xóa Phiếu",     ACCENT_RED);
        JButton btnClear  = makeActionBtn("\u21BA Làm Mới",       new Color(99, 102, 241));

        btnBorrow.addActionListener(e -> {
            try {
                String tid = txtTicketId.getText().trim(), rid = txtReaderId.getText().trim(), bid = txtBookId.getText().trim();
                if (tid.isEmpty() || rid.isEmpty() || bid.isEmpty()) { showErr("Vui lòng nhập đủ Mã Phiếu, Mã Độc Giả và Mã Sách!"); return; }
                LocalDate borrow = LocalDate.parse(txtBorrowDate.getText().trim());
                LocalDate due    = LocalDate.parse(txtDueDate.getText().trim());
                LoanTicket ticket = new LoanTicket(tid, rid, bid, borrow, due, null);
                LoanManager.BorrowResult result = loanManager.borrowBook(ticket);
                switch (result) {
                    case SUCCESS:               showOk("Lập phiếu mượn thành công! Số lượng sách đã được cập nhật."); loadAll.run(); btnClear.doClick(); break;
                    case DUPLICATE_TICKET_ID:   showErr("Mã phiếu đã tồn tại trong hệ thống!"); break;
                    case READER_NOT_FOUND:      showErr("Không tìm thấy mã độc giả: " + rid); break;
                    case BOOK_NOT_FOUND:        showErr("Không tìm thấy mã sách: " + bid); break;
                    case BOOK_UNAVAILABLE:      showErr("Sách đã hết trên kệ, không thể cho mượn!"); break;
                    case INVALID_DATE:          showErr("Hạn trả phải sau ngày mượn!"); break;
                    case READER_ALREADY_HAS_BOOK: showErr("Độc giả này đang mượn cuốn sách đó và chưa trả!"); break;
                }
            } catch (DateTimeParseException ex) { showErr("Định dạng ngày không đúng. Vui lòng nhập theo chuẩn YYYY-MM-DD."); }
        });

        btnReturn.addActionListener(e -> {
            String id = txtTicketId.getText().trim();
            if (id.isEmpty()) { showErr("Vui lòng chọn phiếu mượn trong bảng!"); return; }
            if (loanManager.returnBook(id)) { showOk("Nhận trả sách thành công! Số lượng sách đã được hoàn lại."); loadAll.run(); }
            else showErr("Phiếu không tồn tại hoặc sách này đã được trả từ trước!");
        });

        btnDelete.addActionListener(e -> {
            String id = txtTicketId.getText().trim();
            if (id.isEmpty()) { showErr("Vui lòng chọn phiếu mượn trong bảng!"); return; }
            LoanTicket t = loanManager.getAll().stream().filter(x -> x.getTicketId().equalsIgnoreCase(id)).findFirst().orElse(null);
            if (t == null) { showErr("Không tìm thấy phiếu!"); return; }
            if (t.getStatus() != LoanStatus.DA_TRA) {
                if (!confirm("\u26A0 Phiếu này đang ở trạng thái " + t.getStatus() + "!\nXóa sẽ tự động hoàn lại số lượng sách.\nBạn có chắc không?")) return;
                if (loanManager.forceDelete(id)) { showOk("Đã xóa phiếu và hoàn lại số lượng sách!"); loadAll.run(); btnClear.doClick(); }
            } else {
                if (confirm("Xóa phiếu đã trả mã [" + id + "]?")) {
                    if (loanManager.delete(id)) { showOk("Xóa phiếu thành công!"); loadAll.run(); btnClear.doClick(); }
                }
            }
        });

        btnClear.addActionListener(e -> {
            clearFields(new JTextField[]{txtTicketId, txtReaderId, txtBookId, txtDueDate});
            txtTicketId.setEditable(true);
            txtBorrowDate.setText(LocalDate.now().toString());
            txtDueDate.setText(LocalDate.now().plusDays(14).toString());
            lblReaderInfo.setText(""); lblBookInfo.setText("");
            table.clearSelection();
        });

        panel.add(makeActionBar(new JButton[]{btnBorrow, btnReturn, btnDelete, btnClear}), BorderLayout.SOUTH);
        return panel;
    }

    // =====================================================================
    // BÁO CÁO THỐNG KÊ
    // =====================================================================
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        panel.add(makePanelHeader("Báo Cáo & Thống Kê", "\uD83D\uDCCA"), BorderLayout.NORTH);

        JLabel lblBooks   = makeStatNumLabel("0");
        JLabel lblReaders = makeStatNumLabel("0");
        JLabel lblActive  = makeStatNumLabel("0");
        JLabel lblOverdue = makeStatNumLabel("0");
        lblOverdue.setForeground(ACCENT_RED);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setBackground(BG_MAIN);
        statsRow.add(wrapStatCard(lblBooks,   "Tổng Đầu Sách",  ACCENT_TEAL));
        statsRow.add(wrapStatCard(lblReaders, "Tổng Độc Giả",   ACCENT_BLUE));
        statsRow.add(wrapStatCard(lblActive,  "Đang Cho Mượn",  ACCENT_AMBER));
        statsRow.add(wrapStatCard(lblOverdue, "Phiếu Quá Hạn", ACCENT_RED));

        String[] cols = {"Mã Phiếu", "Mã Độc Giả", "Tên Độc Giả", "Mã Sách", "Ngày Mượn", "Hạn Trả", "Ngày Quá Hạn"};
        DefaultTableModel tableModel = makeTableModel(cols);
        JTable table = makeTable(tableModel);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(row % 2 == 0 ? BG_WHITE : TABLE_ALT_ROW);
                setForeground(col == 6 ? ACCENT_RED : TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) setBackground(new Color(220, 38, 38, 30));
                return this;
            }
        });

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(BG_WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 38, 38, 100)),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        JLabel lblOverdueTitle = makeLabel("  \u26A0  Danh Sách Phiếu Mượn Quá Hạn", ACCENT_RED, new Font("Segoe UI", Font.BOLD, 13));
        lblOverdueTitle.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        tableCard.add(lblOverdueTitle, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG_WHITE);
        styleScrollBar(sp.getVerticalScrollBar());
        tableCard.add(sp, BorderLayout.CENTER);

        Runnable refresh = () -> {
            int totalBooks   = bookManager.getAll().size();
            int totalReaders = readerManager.getAll().size();
            List<LoanTicket> all = loanManager.getAll();
            long active  = all.stream().filter(t -> t.getStatus() == LoanStatus.DANG_MUON).count();
            long overdue = all.stream().filter(t -> t.getStatus() == LoanStatus.QUA_HAN).count();

            lblBooks.setText(String.valueOf(totalBooks));
            lblReaders.setText(String.valueOf(totalReaders));
            lblActive.setText(String.valueOf(active));
            lblOverdue.setText(String.valueOf(overdue));

            tableModel.setRowCount(0);
            all.stream().filter(t -> t.getStatus() == LoanStatus.QUA_HAN).forEach(t -> {
                Reader r = readerManager.getReaderById(t.getReaderId());
                long days = java.time.temporal.ChronoUnit.DAYS.between(t.getDueDate(), LocalDate.now());
                tableModel.addRow(new Object[]{
                    t.getTicketId(), t.getReaderId(),
                    r != null ? r.getFullName() : "—",
                    t.getBookId(), t.getBorrowDate(), t.getDueDate(),
                    "Trễ " + days + " ngày"
                });
            });
        };
        refresh.run();

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(BG_MAIN);
        center.add(statsRow,  BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(BG_MAIN);
        JButton btnRefresh = makeActionBtn("\u21BB Cập Nhật Thống Kê", ACCENT_TEAL);
        btnRefresh.addActionListener(e -> refresh.run());
        actionPanel.add(btnRefresh);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    // =====================================================================
    // HELPER METHODS — UI Components
    // =====================================================================

    private JPanel makePanelHeader(String title, String icon) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_MAIN);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_TEAL));
        JLabel lbl = new JLabel(icon + "  " + title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        p.add(lbl, BorderLayout.WEST);
        return p;
    }

    private JPanel makeFormCard(String title, String[][] fields, JTextField[] inputs) {
        JPanel form = new JPanel(new GridLayout(0, 4, 14, 10));
        form.setBackground(BG_WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleLbl = makeLabel("  " + title, TEXT_MUTED, FONT_SUBTITLE);
        titleLbl.setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT_TEAL));
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(BG_MAIN);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        for (int i = 0; i < fields.length; i++) {
            JLabel lbl = makeLabel(fields[i][0], TEXT_PRIMARY, FONT_LABEL);
            form.add(lbl);
            if (inputs[i] != null) {
                styleInput(inputs[i]);
                form.add(inputs[i]);
            } else {
                form.add(new JLabel(""));
            }
        }

        wrapper.add(titleLbl, BorderLayout.NORTH);
        wrapper.add(form, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel makeSearchBar(JTextField txt, JComboBox<String> combo, JButton btnSearch, JButton btnReset) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        p.setBackground(BG_MAIN);
        p.add(makeLabel("Tìm kiếm:", TEXT_PRIMARY, FONT_LABEL));
        p.add(combo);
        p.add(txt);
        p.add(btnSearch);
        p.add(btnReset);
        return p;
    }

    private JPanel makeActionBar(JButton[] buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        p.setBackground(BG_MAIN);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        for (JButton b : buttons) p.add(b);
        return p;
    }

    private JTextField makeInput() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    private void styleInput(JTextField f) {
        f.setFont(FONT_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setBackground(BG_INPUT);
        f.setCaretColor(ACCENT_TEAL);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ACCENT_TEAL, 2), BorderFactory.createEmptyBorder(5, 7, 5, 7))); }
            public void focusLost(FocusEvent e)   { f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR), BorderFactory.createEmptyBorder(6, 8, 6, 8))); }
        });
    }

    private JComboBox<String> makeCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(FONT_INPUT);
        cb.setBackground(BG_WHITE);
        cb.setForeground(TEXT_PRIMARY);
        cb.setPreferredSize(new Dimension(130, 34));
        return cb;
    }

    private JLabel makeLabel(String text, Color color, Font font) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(font);
        return l;
    }

    private JButton makeActionBtn(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isRollover() ? bg.darker() : bg;
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BTN);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 10, 38));
        return btn;
    }

    private JButton makeSmallButton(String text, Color bg) {
        JButton btn = makeActionBtn(text, bg);
        // Nếu bg là màu border (xám), dùng màu chữ tối
        if (bg.equals(BORDER_COLOR)) btn.setForeground(TEXT_PRIMARY);
        btn.setPreferredSize(new Dimension(80, 30));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        return btn;
    }

    private JButton makePillButton(String text, Color color) {
        JButton btn = makeActionBtn(text, color);
        btn.setPreferredSize(new Dimension(160, 36));
        return btn;
    }

    private DefaultTableModel makeTableModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTable makeTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT_TABLE);
        table.setRowHeight(32);
        table.setBackground(BG_WHITE);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBackground(new Color(241, 245, 249));
        h.setForeground(TEXT_MUTED);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR));
        h.setPreferredSize(new Dimension(0, 36));

        return table;
    }

    private JLabel makeStatNumLabel(String val) {
        JLabel l = new JLabel(val, SwingConstants.CENTER);
        l.setFont(FONT_STAT_NUM);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    private JPanel wrapStatCard(JLabel numLabel, String label, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout(0, 6));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        JLabel lLbl = makeLabel(label, accent, FONT_STAT_LBL);
        lLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(numLabel, BorderLayout.CENTER);
        card.add(lLbl, BorderLayout.SOUTH);
        return card;
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setBackground(BG_MAIN);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { this.thumbColor = new Color(203, 213, 225); this.trackColor = BG_MAIN; }
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            private JButton zeroButton() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });
    }

    // =====================================================================
    // HELPER — Dialogs (sáng, dễ đọc)
    // =====================================================================
    private void showOk(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thành Công", JOptionPane.INFORMATION_MESSAGE);
    }
    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.WARNING_MESSAGE);
    }
    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Xác Nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    private void clearFields(JTextField[] fields) {
        for (JTextField f : fields) if (f != null) f.setText("");
    }

    // =====================================================================
    // MAIN — UIManager sáng, nút dialog rõ ràng
    // =====================================================================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Ghi đè màu dialog về SÁNG, chữ ĐEN, nút rõ ràng
        Color dialogBg    = new Color(255, 255, 255);
        Color dialogFg    = new Color(17, 24, 39);
        Color btnBg       = new Color(241, 245, 249);
        Color btnFg       = new Color(17, 24, 39);

        UIManager.put("OptionPane.background",        dialogBg);
        UIManager.put("Panel.background",             dialogBg);
        UIManager.put("OptionPane.messageForeground", dialogFg);
        UIManager.put("Button.background",            btnBg);
        UIManager.put("Button.foreground",            btnFg);
        UIManager.put("Button.font",                  new Font("Segoe UI", Font.BOLD, 12));
        UIManager.put("Label.foreground",             dialogFg);
        UIManager.put("Label.font",                   new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont",        new Font("Segoe UI", Font.BOLD, 12));
        UIManager.put("TextField.background",         new Color(249, 250, 251));
        UIManager.put("TextField.foreground",         dialogFg);
        UIManager.put("ComboBox.background",          new Color(249, 250, 251));
        UIManager.put("ComboBox.foreground",          dialogFg);

        SwingUtilities.invokeLater(() -> new LibraryGUI().setVisible(true));
    }
}
