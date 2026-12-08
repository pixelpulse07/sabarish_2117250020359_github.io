import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Swing GUI for the DNS Lookup Simulator.
 * - Draws the domain TREE graphically
 * - Animates every lookup through the tree (root -> com -> google -> www)
 * - Shows the Cache and the Query Log in tables
 *
 * Run this class (Run As -> Java Application) instead of Main.
 */
public class DNSGui extends JFrame {

    private static final Color CACHE_COLOR = new Color(0, 150, 136);   // teal
    private static final Color TREE_COLOR  = new Color(67, 160, 71);   // green
    private static final Color MISS_COLOR  = new Color(251, 140, 0);   // orange
    private static final Color FAIL_COLOR  = new Color(211, 47, 47);   // red

    private final DNSService dns = new DNSService();
    private final TreePanel treePanel = new TreePanel();

    private final JTextField domainField = new JTextField(22);
    private final JLabel resultLabel = new JLabel("Type a domain and press Resolve");
    private final DefaultTableModel cacheModel =
            new DefaultTableModel(new String[]{"Domain", "IP address", "Expires in (s)"}, 0);
    private final DefaultTableModel logModel =
            new DefaultTableModel(new String[]{"Time", "Domain", "IP address", "Result"}, 0);

    public DNSGui() {
        super("DNS Lookup Simulator  -  SABARISH.N (2117250020359)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 740);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // ---------- top: controls ----------
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("Domain:"));
        top.add(domainField);
        JButton resolve = new JButton("Resolve");
        JButton add = new JButton("Add record");
        JButton clear = new JButton("Clear cache");
        top.add(resolve);
        top.add(add);
        top.add(clear);
        add(top, BorderLayout.NORTH);

        resolve.addActionListener(this::onResolve);
        domainField.addActionListener(this::onResolve);
        add.addActionListener(e -> onAdd());
        clear.addActionListener(e -> {
            try {
                dns.clearCache();
                refreshTables();
                setResult("Cache cleared", Color.DARK_GRAY);
            } catch (Exception ex) {
                showError(ex);
            }
        });

        // ---------- center: tree + tables ----------
        JScrollPane treeScroll = new JScrollPane(treePanel);
        treeScroll.setBorder(BorderFactory.createTitledBorder("Domain Tree  (right to left: com -> google -> www)"));

        JTable cacheTable = new JTable(cacheModel);
        JTable logTable = new JTable(logModel);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Cache (60 s TTL)", new JScrollPane(cacheTable));
        tabs.addTab("Query Log", new JScrollPane(logTable));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, treeScroll, tabs);
        split.setResizeWeight(0.62);
        add(split, BorderLayout.CENTER);

        // ---------- bottom: result + legend ----------
        JPanel bottom = new JPanel(new BorderLayout());
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 16f));
        resultLabel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        bottom.add(resultLabel, BorderLayout.NORTH);
        JLabel legend = new JLabel("  Legend:   teal = served from CACHE     green = found in TREE     "
                + "orange = path followed     red = domain not found     light green box = has an IP address");
        legend.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        bottom.add(legend, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        // refresh the tables every 3 seconds so the cache countdown stays live
        new Timer(3000, e -> {
            try {
                refreshTables();
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void loadData() throws Exception {
        dns.loadTree();
        treePanel.setRoot(dns.treeView());
        refreshTables();
    }

    private void onResolve(ActionEvent e) {
        String d = domainField.getText().trim().toLowerCase();
        if (d.isEmpty()) return;
        try {
            String[] r = dns.resolve(d);
            String result = r[0];
            String ip = r[1];
            treePanel.animate(d, result);
            switch (result) {
                case "CACHE_HIT" -> setResult("CACHE HIT   " + d + "  ->  " + ip + "   (answered from cache, tree not needed)", CACHE_COLOR);
                case "TREE_HIT"  -> setResult("TREE HIT   " + d + "  ->  " + ip + "   (found in tree, now cached for 60 s)", TREE_COLOR);
                default          -> setResult("NOT FOUND   " + d + "   (not in cache, not in tree)", FAIL_COLOR);
            }
            refreshTables();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void onAdd() {
        JTextField d = new JTextField();
        JTextField ip = new JTextField();
        Object[] form = {"Domain (e.g. sabarish.in):", d, "IP address (e.g. 10.0.0.5):", ip};
        if (JOptionPane.showConfirmDialog(this, form, "Add / update record",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String dom = d.getText().trim().toLowerCase();
        String addr = ip.getText().trim();
        if (!dom.matches("[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+")) {
            JOptionPane.showMessageDialog(this, "Invalid domain name.");
            return;
        }
        if (!addr.matches("(\\d{1,3}\\.){3}\\d{1,3}") || !validOctets(addr)) {
            JOptionPane.showMessageDialog(this, "Invalid IPv4 address.");
            return;
        }
        try {
            dns.addRecord(dom, addr);
            treePanel.setRoot(dns.treeView());
            domainField.setText(dom);
            setResult("Record saved: " + dom + " -> " + addr + "   (now resolve it)", Color.DARK_GRAY);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private static boolean validOctets(String ip) {
        for (String p : ip.split("\\.")) {
            if (Integer.parseInt(p) > 255) return false;
        }
        return true;
    }

    private void refreshTables() throws Exception {
        cacheModel.setRowCount(0);
        for (String[] r : dns.cacheRows()) cacheModel.addRow(r);
        logModel.setRowCount(0);
        for (String[] r : dns.logRows(50)) logModel.addRow(r);
    }

    private void setResult(String text, Color c) {
        resultLabel.setText(text);
        resultLabel.setForeground(c);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    // =====================================================================
    //  Panel that draws the tree
    // =====================================================================
    private static class TreePanel extends JPanel {

        private static final int H_GAP = 110;   // horizontal space per leaf
        private static final int V_GAP = 85;    // vertical space per level
        private static final int MARGIN = 40;
        private static final int BOX_H = 30;

        private DomainTree.View root;
        private final Map<DomainTree.View, Point> pos = new HashMap<>();
        private int leafX;
        private int maxDepth;

        private List<DomainTree.View> path = new ArrayList<>();
        private int shown = 0;
        private String result = "";
        private boolean fullMatch = false;
        private Timer timer;

        TreePanel() {
            setBackground(Color.WHITE);
        }

        void setRoot(DomainTree.View r) {
            this.root = r;
            path = new ArrayList<>();
            shown = 0;
            layoutTree();
            revalidate();
            repaint();
        }

        private void layoutTree() {
            pos.clear();
            leafX = MARGIN + 40;
            maxDepth = 0;
            if (root != null) place(root, 0);
        }

        private int place(DomainTree.View n, int depth) {
            maxDepth = Math.max(maxDepth, depth);
            int x;
            if (n.children.isEmpty()) {
                x = leafX;
                leafX += H_GAP;
            } else {
                int first = 0, last = 0;
                for (int i = 0; i < n.children.size(); i++) {
                    int cx = place(n.children.get(i), depth + 1);
                    if (i == 0) first = cx;
                    last = cx;
                }
                x = (first + last) / 2;
            }
            pos.put(n, new Point(x, MARGIN + depth * V_GAP));
            return x;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(leafX + MARGIN, MARGIN * 2 + (maxDepth + 1) * V_GAP);
        }

        /** Walk the tree label by label (right to left) and light the nodes up one at a time. */
        void animate(String domain, String res) {
            if (timer != null) timer.stop();
            result = res;
            path = new ArrayList<>();
            shown = 0;

            String[] labels = domain.split("\\.");
            DomainTree.View cur = root;
            path.add(cur);
            boolean ok = true;
            for (int i = labels.length - 1; i >= 0 && ok; i--) {
                DomainTree.View next = null;
                for (DomainTree.View c : cur.children) {
                    if (c.name.equals(labels[i])) {
                        next = c;
                        break;
                    }
                }
                if (next == null) {
                    ok = false;
                } else {
                    path.add(next);
                    cur = next;
                }
            }
            fullMatch = ok && cur.ip != null;

            timer = new Timer(450, e -> {
                shown++;
                repaint();
                if (shown >= path.size()) ((Timer) e.getSource()).stop();
            });
            timer.setInitialDelay(100);
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (root == null) return;
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color pathColor = result.equals("CACHE_HIT") ? CACHE_COLOR
                            : result.equals("TREE_HIT") ? TREE_COLOR : MISS_COLOR;

            // edges first
            drawEdges(g, root, pathColor);
            // then nodes
            drawNodes(g, root, pathColor);
        }

        private int indexInShownPath(DomainTree.View n) {
            int lim = Math.min(shown, path.size());
            for (int i = 0; i < lim; i++) {
                if (path.get(i) == n) return i;
            }
            return -1;
        }

        private void drawEdges(Graphics2D g, DomainTree.View n, Color pathColor) {
            Point p = pos.get(n);
            for (DomainTree.View c : n.children) {
                Point q = pos.get(c);
                boolean hot = indexInShownPath(n) >= 0 && indexInShownPath(c) >= 0;
                g.setColor(hot ? pathColor : new Color(170, 180, 190));
                g.setStroke(new BasicStroke(hot ? 3f : 1.5f));
                g.drawLine(p.x, p.y + BOX_H / 2, q.x, q.y - BOX_H / 2);
                drawEdges(g, c, pathColor);
            }
        }

        private void drawNodes(Graphics2D g, DomainTree.View n, Color pathColor) {
            Point p = pos.get(n);
            FontMetrics fm = g.getFontMetrics(g.getFont().deriveFont(Font.BOLD, 13f));
            g.setFont(g.getFont().deriveFont(Font.BOLD, 13f));

            int w = Math.max(54, fm.stringWidth(n.name) + 24);
            int x = p.x - w / 2, y = p.y - BOX_H / 2;

            int idx = indexInShownPath(n);
            boolean onPath = idx >= 0;
            boolean isLast = onPath && idx == path.size() - 1 && shown >= path.size();

            Color fill, border, text = Color.BLACK;
            if (onPath) {
                fill = new Color(pathColor.getRed(), pathColor.getGreen(), pathColor.getBlue(), 60);
                border = pathColor;
                if (isLast && fullMatch) {
                    fill = pathColor;
                    text = Color.WHITE;
                } else if (isLast && !fullMatch) {
                    fill = new Color(255, 205, 210);
                    border = FAIL_COLOR;
                }
            } else if (n.ip != null) {
                fill = new Color(225, 245, 230);
                border = new Color(102, 160, 120);
            } else {
                fill = new Color(232, 240, 250);
                border = new Color(91, 141, 184);
            }

            g.setColor(fill);
            g.fillRoundRect(x, y, w, BOX_H, 14, 14);
            g.setColor(border);
            g.setStroke(new BasicStroke(onPath ? 3f : 1.5f));
            g.drawRoundRect(x, y, w, BOX_H, 14, 14);

            g.setColor(text);
            g.drawString(n.name, p.x - fm.stringWidth(n.name) / 2, p.y + 5);

            if (n.ip != null) {
                Font small = g.getFont().deriveFont(Font.PLAIN, 11f);
                g.setFont(small);
                g.setColor(new Color(60, 90, 140));
                String ip = n.ip;
                g.drawString(ip, p.x - g.getFontMetrics().stringWidth(ip) / 2, y + BOX_H + 14);
                g.setFont(g.getFont().deriveFont(Font.BOLD, 13f));
            }

            for (DomainTree.View c : n.children) drawNodes(g, c, pathColor);
        }
    }

    // =====================================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DNSGui gui = new DNSGui();
            try {
                gui.loadData();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Could not connect to MySQL / load records:\n" + e.getMessage()
                        + "\n\nCheck that schema.sql was run and DBConnection.java has the right user and password.",
                        "Database error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            gui.setVisible(true);
        });
    }
}
