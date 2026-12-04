package edu.campusfind.ui;

import edu.campusfind.model.FoundItem;
import edu.campusfind.store.ItemRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MainFrame extends JFrame {
    private static final String[] CATEGORIES = {"All categories", "Accessories", "Electronics", "Books & notes", "Other"};

    private final ItemRepository repo;
    private final Toast toast = new Toast();
    private final Map<String, Ui.NavItem> navs = new LinkedHashMap<>();
    private final Map<String, Ui.Chip> chips = new LinkedHashMap<>();

    private Theme t = Theme.LIGHT;
    private String status = "All items";
    private String category = CATEGORIES[0];
    private String query = "";

    private Ui.StatCard openCard, weekCard, claimedCard;
    private JLabel sectionTitle, sectionCount;
    private JPanel grid;
    private Ui.InputField search;

    public MainFrame(ItemRepository repo) {
        super("CampusFind | NSUT Lost & Found");
        this.repo = repo;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 880);
        setMinimumSize(new Dimension(1020, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setGlassPane(toast);
        build();
    }

    // ------------------------------------------------------------------ construction

    private void build() {
        Container cp = getContentPane();
        cp.removeAll();
        cp.setBackground(t.page);
        navs.clear();
        chips.clear();
        cp.add(sidebar(), BorderLayout.WEST);
        cp.add(main(), BorderLayout.CENTER);
        refresh();
        cp.revalidate();
        cp.repaint();
    }

    private JPanel sidebar() {
        Ui.SidebarPanel s = new Ui.SidebarPanel(t);
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setPreferredSize(new Dimension(256, 0));
        s.setBorder(new EmptyBorder(30, 20, 22, 20));

        JPanel brand = new JPanel(new BorderLayout(13, 0));
        brand.setOpaque(false);
        brand.add(new Ui.Logo(), BorderLayout.WEST);
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel name = text("CampusFind", Font.BOLD, 22f, Color.WHITE);
        JLabel sub = text("NSUT  ·  DWARKA", Font.BOLD, 10.5f, new Color(255, 196, 120));
        sub.setBorder(new EmptyBorder(2, 1, 0, 0));
        names.add(Box.createVerticalGlue());
        names.add(name);
        names.add(sub);
        names.add(Box.createVerticalGlue());
        brand.add(names, BorderLayout.CENTER);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        s.add(brand);
        s.add(Box.createVerticalStrut(34));

        JLabel cap = text("BROWSE", Font.BOLD, 11f, new Color(140, 150, 200));
        cap.setBorder(new EmptyBorder(0, 14, 10, 0));
        cap.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.add(cap);
        addNav(s, "grid", "All campus finds", "All items");
        s.add(Box.createVerticalStrut(6));
        addNav(s, "clock", "To be claimed", "Unclaimed");
        s.add(Box.createVerticalStrut(6));
        addNav(s, "check", "Reunited", "Claimed");
        s.add(Box.createVerticalGlue());

        Ui.ThemeSwitch toggle = new Ui.ThemeSwitch(t);
        toggle.addActionListener(e -> {
            t = t.dark ? Theme.LIGHT : Theme.DARK;
            build();
        });
        s.add(toggle);
        s.add(Box.createVerticalStrut(16));

        Ui.Round note = new Ui.Round(new Color(255, 255, 255, 18), new Color(255, 255, 255, 34), 20);
        note.setLayout(new BoxLayout(note, BoxLayout.Y_AXIS));
        note.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel campus = text("CAMPUS COMMUNITY", Font.BOLD, 11f, new Color(255, 196, 120));
        JLabel quote = text("<html><body style='width:128px'>Good things find their way back. "
                + "Thanks for looking out for each other.</body></html>", Font.PLAIN, 13.5f, new Color(208, 215, 238));
        quote.setBorder(new EmptyBorder(8, 0, 0, 0));
        note.add(campus);
        note.add(quote);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        note.setMaximumSize(new Dimension(Integer.MAX_VALUE, note.getPreferredSize().height));
        s.add(note);
        return s;
    }

    private void addNav(JPanel side, String icon, String label, String key) {
        Ui.NavItem n = new Ui.NavItem(t, icon, label);
        n.addActionListener(e -> {
            status = key;
            refresh();
        });
        navs.put(key, n);
        side.add(n);
    }

    private JComponent main() {
        Ui.ScrollColumn col = new Ui.ScrollColumn();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(t.page);
        col.setBorder(new EmptyBorder(26, 22, 34, 22));
        col.add(left(pad(hero(), 0, 10, 0, 10)));
        col.add(Box.createVerticalStrut(18));
        col.add(left(pad(stats(), 0, 4, 0, 4)));
        col.add(Box.createVerticalStrut(14));
        col.add(left(pad(header(), 0, 10, 0, 10)));
        col.add(Box.createVerticalStrut(10));
        grid = new JPanel();
        grid.setOpaque(false);
        col.add(left(grid));

        JScrollPane sp = new JScrollPane(col, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.setBackground(t.page);
        sp.getViewport().setBackground(t.page);
        sp.getVerticalScrollBar().setUI(new Ui.ThinScrollBarUI(t));
        sp.getVerticalScrollBar().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(24);
        return sp;
    }

    private JPanel hero() {
        Ui.HeroPanel hero = new Ui.HeroPanel(t, 30, true);
        hero.setLayout(new BorderLayout(0, 22));
        hero.setBorder(new EmptyBorder(26, 32, 28, 32));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        copy.setBorder(new EmptyBorder(0, 0, 0, 190));
        JLabel title = text("Lost something on campus?", Font.BOLD, 29f, Color.WHITE);
        title.setBorder(new EmptyBorder(14, 0, 6, 0));
        JLabel sub = text("Search the board, or post something you found.", Font.PLAIN, 16f, new Color(232, 230, 255));
        copy.add(new Ui.Tag("NSUT  ·  DWARKA CAMPUS"));
        copy.add(title);
        copy.add(sub);
        hero.add(copy, BorderLayout.NORTH);

        search = new Ui.InputField(t, "Search by item, details or campus place…", "search", Theme.SAFFRON_A);
        search.setText(query);
        search.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                query = search.getText().trim();
                refresh();
            }
            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }
        });
        Ui.PillButton post = new Ui.PillButton(t, "Post a found item", "plus", Ui.PillButton.Kind.SAFFRON);
        post.addActionListener(e -> addItem());
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.add(search, BorderLayout.CENTER);
        row.add(post, BorderLayout.EAST);
        hero.add(row, BorderLayout.SOUTH);
        return hero;
    }

    private JPanel stats() {
        JPanel row = new JPanel(new GridLayout(1, 3, 2, 0));
        row.setOpaque(false);
        openCard = new Ui.StatCard(t, "OPEN LISTINGS", "Waiting for their people", "clock", new Color(99, 102, 241));
        weekCard = new Ui.StatCard(t, "FOUND THIS WEEK", "Fresh finds around NSUT", "pin", new Color(16, 185, 129));
        claimedCard = new Ui.StatCard(t, "REUNITED", "Little campus wins", "check", new Color(249, 115, 22));
        row.add(openCard);
        row.add(weekCard);
        row.add(claimedCard);
        return row;
    }

    private JPanel header() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        sectionTitle = text("All campus finds", Font.BOLD, 25f, t.ink);
        sectionCount = text("", Font.BOLD, 13f, t.muted);
        titleRow.add(sectionTitle, BorderLayout.WEST);
        titleRow.add(sectionCount, BorderLayout.EAST);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipRow.setOpaque(false);
        for (String c : CATEGORIES) {
            Ui.Chip chip = new Ui.Chip(t, c);
            chip.addActionListener(e -> {
                category = c;
                refresh();
            });
            chips.put(c, chip);
            chipRow.add(chip);
        }
        chipRow.setBorder(new EmptyBorder(0, -0, 0, 0));
        chipRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(titleRow);
        p.add(Box.createVerticalStrut(12));
        p.add(chipRow);
        return p;
    }

    // ------------------------------------------------------------------ behaviour

    private void refresh() {
        if (grid == null) return;
        List<FoundItem> all = repo.all();
        LocalDate weekAgo = LocalDate.now().minusDays(7);
        int open = (int) all.stream().filter(i -> i.getStatus().equals("Unclaimed")).count();
        int claimed = (int) all.stream().filter(i -> i.getStatus().equals("Claimed")).count();
        int week = (int) all.stream().filter(i -> !i.getDateFound().isBefore(weekAgo)).count();
        openCard.setValue(open);
        weekCard.setValue(week);
        claimedCard.setValue(claimed);
        navs.get("All items").setCount(all.size());
        navs.get("Unclaimed").setCount(open);
        navs.get("Claimed").setCount(claimed);
        navs.forEach((k, n) -> n.setActive(k.equals(status)));
        chips.forEach((k, c) -> c.setActive(k.equals(category)));
        sectionTitle.setText(switch (status) {
            case "Unclaimed" -> "Waiting to be claimed";
            case "Claimed" -> "Reunited on campus";
            default -> "All campus finds";
        });

        String q = query.toLowerCase(Locale.ROOT);
        grid.removeAll();
        int shown = 0;
        Ui.WrapLayout layout = new Ui.WrapLayout(320);
        grid.setLayout(layout);
        for (FoundItem i : all) {
            if (!status.equals("All items") && !i.getStatus().equals(status)) continue;
            if (!category.equals("All categories") && !i.getCategory().equals(category)) continue;
            if (!(i.getName() + " " + i.getLocation() + " " + i.getDescription()).toLowerCase(Locale.ROOT).contains(q))
                continue;
            grid.add(new Ui.ItemCard(t, i, () -> claim(i)));
            shown++;
        }
        sectionCount.setText(shown + (shown == 1 ? " item" : " items"));
        if (shown == 0) {
            grid.setLayout(new BorderLayout());
            grid.add(emptyState(), BorderLayout.CENTER);
        }
        grid.revalidate();
        grid.repaint();
    }

    private JPanel emptyState() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(30, 0, 40, 0));
        JComponent bubble = new JComponent() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = Ui.aa(g0);
                g.setPaint(new GradientPaint(0, 0, Theme.alpha(t.accent, t.dark ? 80 : 40), 0, 96, Theme.alpha(t.accent2, t.dark ? 50 : 22)));
                g.fill(new Ellipse2D.Double(0, 0, 96, 96));
                Icons.draw(g, "search", 28, 28, 40, t.accentText, 2f);
                g.dispose();
            }
        };
        bubble.setPreferredSize(new Dimension(96, 96));
        bubble.setMaximumSize(new Dimension(96, 96));
        bubble.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel h = text("Nothing here yet", Font.BOLD, 20f, t.ink);
        h.setAlignmentX(Component.CENTER_ALIGNMENT);
        h.setBorder(new EmptyBorder(18, 0, 4, 0));
        JLabel s = text("Try a different search, or be the first to post a find.", Font.PLAIN, 14.5f, t.body);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        Ui.PillButton post = new Ui.PillButton(t, "Post a found item", "plus", Ui.PillButton.Kind.PRIMARY);
        post.setAlignmentX(Component.CENTER_ALIGNMENT);
        post.addActionListener(e -> addItem());
        p.add(bubble);
        p.add(h);
        p.add(s);
        p.add(Box.createVerticalStrut(18));
        p.add(post);
        return p;
    }

    private void addItem() {
        FoundItem item = Dialogs.post(this, t);
        if (item == null) return;
        repo.add(item);
        status = "All items";
        category = CATEGORIES[0];
        query = "";
        search.setText("");
        refresh();
        toast.show("Posted “" + item.getName() + "” — thank you!");
    }

    private void claim(FoundItem item) {
        if (Dialogs.contact(this, t, item)) {
            repo.update(item.withStatus("Claimed"));
            refresh();
            toast.show("Marked as claimed — another happy reunion!");
        }
    }

    // ------------------------------------------------------------------ small helpers

    private static JLabel text(String s, int style, float size, Color color) {
        JLabel l = new JLabel(s);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    private static JPanel pad(JComponent c, int top, int left, int bottom, int right) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(top, left, bottom, right));
        p.add(c);
        return p;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    /** Bottom-centre confirmation message that fades in and out; lets clicks pass through. */
    private final class Toast extends JComponent {
        private String message = "";
        private float alpha;
        private long start;
        private Timer timer;

        Toast() {
            setOpaque(false);
            setVisible(false);
        }

        @Override public boolean contains(int x, int y) { return false; }

        void show(String text) {
            message = text;
            start = System.currentTimeMillis();
            setVisible(true);
            if (timer != null) timer.stop();
            timer = new Timer(16, e -> {
                long el = System.currentTimeMillis() - start;
                if (el < 220) alpha = el / 220f;
                else if (el < 2800) alpha = 1f;
                else if (el < 3100) alpha = 1f - (el - 2800) / 300f;
                else {
                    alpha = 0;
                    ((Timer) e.getSource()).stop();
                    setVisible(false);
                }
                repaint();
            });
            timer.start();
        }

        @Override protected void paintComponent(Graphics g0) {
            if (alpha <= 0) return;
            Graphics2D g = Ui.aa(g0);
            g.setComposite(AlphaComposite.SrcOver.derive(alpha));
            g.setFont(Theme.font(Font.BOLD, 14.5f));
            FontMetrics fm = g.getFontMetrics();
            int w = fm.stringWidth(message) + 84, h = 52;
            int x = (getWidth() - w) / 2, y = getHeight() - 96 + Math.round((1 - alpha) * 12);
            g.setColor(new Color(0, 0, 0, 50));
            g.fillRoundRect(x + 2, y + 6, w, h, h, h);
            g.setColor(new Color(24, 27, 58));
            g.fillRoundRect(x, y, w, h, h, h);
            g.setColor(Theme.MINT);
            g.fillOval(x + 14, y + 13, 26, 26);
            Icons.draw(g, "tick", x + 19, y + 18, 16, Color.WHITE, 2.8f);
            g.setColor(Color.WHITE);
            g.drawString(message, x + 52, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
