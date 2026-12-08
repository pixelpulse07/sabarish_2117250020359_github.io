import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tree data structure for DNS names.
 * "www.google.com" is stored as: root -> com -> google -> www
 * (labels are inserted from right to left, like real DNS hierarchy).
 */
public class DomainTree {

    private static class Node {
        Map<String, Node> children = new TreeMap<>();
        String ip; // non-null if a record ends at this node
    }

    private final Node root = new Node();

    public void insert(String domain, String ip) {
        String[] labels = domain.toLowerCase().split("\\.");
        Node cur = root;
        for (int i = labels.length - 1; i >= 0; i--) {
            cur = cur.children.computeIfAbsent(labels[i], k -> new Node());
        }
        cur.ip = ip;
    }

    /** Returns the IP address, or null if the domain is not in the tree. */
    public String search(String domain) {
        String[] labels = domain.toLowerCase().split("\\.");
        Node cur = root;
        for (int i = labels.length - 1; i >= 0; i--) {
            cur = cur.children.get(labels[i]);
            if (cur == null) return null;
        }
        return cur.ip;
    }

    /** Read-only snapshot of the tree, used by the Swing GUI to draw it. */
    public static class View {
        public final String name;
        public final String ip;
        public final List<View> children = new ArrayList<>();

        View(String name, String ip) {
            this.name = name;
            this.ip = ip;
        }
    }

    public View toView() {
        return buildView(".", root);
    }

    private View buildView(String name, Node node) {
        View v = new View(name, node.ip);
        for (Map.Entry<String, Node> e : node.children.entrySet()) {
            v.children.add(buildView(e.getKey(), e.getValue()));
        }
        return v;
    }

    /** Tree as JSON for the website: {"name":".","ip":null,"children":[...]} */
    public String toJson() {
        StringBuilder sb = new StringBuilder("{\"name\":\".\",\"ip\":null,\"children\":");
        childrenJson(root, sb);
        return sb.append("}").toString();
    }

    private void childrenJson(Node node, StringBuilder sb) {
        sb.append("[");
        boolean first = true;
        for (Map.Entry<String, Node> e : node.children.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            Node ch = e.getValue();
            sb.append("{\"name\":\"").append(e.getKey()).append("\",\"ip\":")
              .append(ch.ip == null ? "null" : "\"" + ch.ip + "\"").append(",\"children\":");
            childrenJson(ch, sb);
            sb.append("}");
        }
        sb.append("]");
    }

    public void print() {
        System.out.println(". (root)");
        print(root, "");
    }

    private void print(Node node, String prefix) {
        int count = 0, size = node.children.size();
        for (Map.Entry<String, Node> e : node.children.entrySet()) {
            boolean last = (++count == size);
            String ip = e.getValue().ip != null ? "  -> " + e.getValue().ip : "";
            System.out.println(prefix + (last ? "└── " : "├── ") + e.getKey() + ip);
            print(e.getValue(), prefix + (last ? "    " : "│   "));
        }
    }
}
