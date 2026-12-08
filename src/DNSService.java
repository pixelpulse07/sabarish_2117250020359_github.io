import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lookup order:  1) Cache (MySQL, with TTL)  ->  2) Domain Tree (loaded from MySQL)  ->  3) Not found
 * Every lookup is written to query_log.
 */
public class DNSService {

    private static final int CACHE_TTL_SECONDS = 60;
    private final DomainTree tree = new DomainTree();

    /** Load all authoritative records from MySQL into the tree. */
    public void loadTree() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT domain, ip_address FROM domain_records")) {
            while (rs.next()) {
                tree.insert(rs.getString("domain"), rs.getString("ip_address"));
            }
        }
    }

    public String lookup(String domain) throws SQLException {
        domain = domain.trim().toLowerCase();

        // 1) Cache
        String ip = getFromCache(domain);
        if (ip != null) {
            log(domain, ip, "CACHE_HIT");
            System.out.println("[CACHE HIT]  " + domain + " -> " + ip);
            return ip;
        }

        // 2) Tree
        ip = tree.search(domain);
        if (ip != null) {
            putInCache(domain, ip);
            log(domain, ip, "TREE_HIT");
            System.out.println("[TREE HIT]   " + domain + " -> " + ip + "  (cached for " + CACHE_TTL_SECONDS + "s)");
            return ip;
        }

        // 3) Not found
        log(domain, null, "NOT_FOUND");
        System.out.println("[NOT FOUND]  " + domain);
        return null;
    }

    private String getFromCache(String domain) throws SQLException {
        String sql = "SELECT ip_address FROM dns_cache WHERE domain = ? AND expires_at > NOW()";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, domain);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private void putInCache(String domain, String ip) throws SQLException {
        String sql = "REPLACE INTO dns_cache (domain, ip_address, cached_at, expires_at) "
                   + "VALUES (?, ?, NOW(), DATE_ADD(NOW(), INTERVAL ? SECOND))";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, domain);
            ps.setString(2, ip);
            ps.setInt(3, CACHE_TTL_SECONDS);
            ps.executeUpdate();
        }
    }

    private void log(String domain, String ip, String result) throws SQLException {
        String sql = "INSERT INTO query_log (domain, ip_address, result) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, domain);
            ps.setString(2, ip);
            ps.setString(3, result);
            ps.executeUpdate();
        }
    }

    public void addRecord(String domain, String ip) throws SQLException {
        domain = domain.trim().toLowerCase();
        String sql = "INSERT INTO domain_records (domain, ip_address) VALUES (?, ?) "
                   + "ON DUPLICATE KEY UPDATE ip_address = VALUES(ip_address)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, domain);
            ps.setString(2, ip);
            ps.executeUpdate();
        }
        tree.insert(domain, ip);
        System.out.println("Record saved: " + domain + " -> " + ip);
    }

    public void showCache() throws SQLException {
        String sql = "SELECT domain, ip_address, expires_at FROM dns_cache WHERE expires_at > NOW()";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("%-28s %-16s %s%n", "DOMAIN", "IP ADDRESS", "EXPIRES AT");
            System.out.println("-".repeat(70));
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-28s %-16s %s%n", rs.getString(1), rs.getString(2), rs.getTimestamp(3));
            }
            if (!any) System.out.println("(cache is empty)");
        }
    }

    public void clearCache() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM dns_cache");
        }
        System.out.println("Cache cleared.");
    }

    public void showLog(int limit) throws SQLException {
        String sql = "SELECT domain, ip_address, result, queried_at FROM query_log ORDER BY id DESC LIMIT ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.printf("%-28s %-16s %-11s %s%n", "DOMAIN", "IP ADDRESS", "RESULT", "TIME");
                System.out.println("-".repeat(80));
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    String ip = rs.getString(2) == null ? "-" : rs.getString(2);
                    System.out.printf("%-28s %-16s %-11s %s%n",
                            rs.getString(1), ip, rs.getString(3), rs.getTimestamp(4));
                }
                if (!any) System.out.println("(no queries yet)");
            }
        }
    }

    public void showTree() {
        tree.print();
    }

    // ================= Helpers used by the website (WebServer.java) =================

    /** Same logic as lookup() but silent. Returns {result, ip}. */
    public String[] resolve(String domain) throws SQLException {
        domain = domain.trim().toLowerCase();
        String ip = getFromCache(domain);
        if (ip != null) {
            log(domain, ip, "CACHE_HIT");
            return new String[]{"CACHE_HIT", ip};
        }
        ip = tree.search(domain);
        if (ip != null) {
            putInCache(domain, ip);
            log(domain, ip, "TREE_HIT");
            return new String[]{"TREE_HIT", ip};
        }
        log(domain, null, "NOT_FOUND");
        return new String[]{"NOT_FOUND", null};
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public String treeJson() {
        return tree.toJson();
    }

    // ================= Helpers used by the Swing GUI (DNSGui.java) =================

    public DomainTree.View treeView() {
        return tree.toView();
    }

    /** Rows: {domain, ip, secondsLeft} for entries that have not expired. */
    public List<String[]> cacheRows() throws SQLException {
        String sql = "SELECT domain, ip_address, TIMESTAMPDIFF(SECOND, NOW(), expires_at) "
                   + "FROM dns_cache WHERE expires_at > NOW() ORDER BY expires_at DESC";
        List<String[]> rows = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[]{rs.getString(1), rs.getString(2), String.valueOf(rs.getInt(3))});
            }
        }
        return rows;
    }

    /** Rows: {time, domain, ip, result}, newest first. */
    public List<String[]> logRows(int limit) throws SQLException {
        String sql = "SELECT DATE_FORMAT(queried_at, '%d-%m-%Y %H:%i:%s'), domain, ip_address, result "
                   + "FROM query_log ORDER BY id DESC LIMIT ?";
        List<String[]> rows = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ip = rs.getString(3);
                    rows.add(new String[]{rs.getString(1), rs.getString(2), ip == null ? "-" : ip, rs.getString(4)});
                }
            }
        }
        return rows;
    }

    public String cacheJson() throws SQLException {
        String sql = "SELECT domain, ip_address, TIMESTAMPDIFF(SECOND, NOW(), expires_at) AS ttl "
                   + "FROM dns_cache WHERE expires_at > NOW() ORDER BY expires_at DESC";
        StringBuilder sb = new StringBuilder("[");
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(",");
                first = false;
                sb.append("{\"domain\":\"").append(esc(rs.getString(1)))
                  .append("\",\"ip\":\"").append(esc(rs.getString(2)))
                  .append("\",\"ttl\":").append(rs.getInt(3)).append("}");
            }
        }
        return sb.append("]").toString();
    }

    public String logJson(int limit) throws SQLException {
        String sql = "SELECT domain, ip_address, result, DATE_FORMAT(queried_at, '%d-%m-%Y %H:%i:%s'), id "
                   + "FROM query_log ORDER BY id DESC LIMIT ?";
        StringBuilder sb = new StringBuilder("[");
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) sb.append(",");
                    first = false;
                    String ip = rs.getString(2);
                    sb.append("{\"domain\":\"").append(esc(rs.getString(1)))
                      .append("\",\"ip\":").append(ip == null ? "null" : "\"" + esc(ip) + "\"")
                      .append(",\"result\":\"").append(rs.getString(3))
                      .append("\",\"time\":\"").append(rs.getString(4))
                      .append("\",\"id\":").append(rs.getInt(5)).append("}");
                }
            }
        }
        return sb.append("]").toString();
    }

    public String statsJson() throws SQLException {
        int hit = 0, tree = 0, miss = 0, records = 0;
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT result, COUNT(*) FROM query_log GROUP BY result")) {
                while (rs.next()) {
                    switch (rs.getString(1)) {
                        case "CACHE_HIT" -> hit = rs.getInt(2);
                        case "TREE_HIT" -> tree = rs.getInt(2);
                        default -> miss = rs.getInt(2);
                    }
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM domain_records")) {
                if (rs.next()) records = rs.getInt(1);
            }
        }
        return "{\"CACHE_HIT\":" + hit + ",\"TREE_HIT\":" + tree + ",\"NOT_FOUND\":" + miss
             + ",\"records\":" + records + "}";
    }
}
