package edu.campusfind.ui;

import edu.campusfind.model.FoundItem;
import edu.campusfind.store.ItemRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.time.LocalDate;

/** Styled replacements for the plain JOptionPane dialogs. */
final class Dialogs {
    private Dialogs() {}

    // ---------------------------------------------------------------- post a found item

    static FoundItem post(Frame owner, Theme t) {
        FoundItem[] result = {null};
        JDialog d = postDialog(owner, t, result);
        d.setVisible(true);
        return result[0];
    }

    static JDialog postDialog(Frame owner, Theme t, FoundItem[] result) {
        JDialog d = new JDialog(owner, "Post a found item", true);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(t.surface);

        root.add(header(t, "plus", "Share a found item", "Help it find its way back to the owner."), BorderLayout.NORTH);

        // ----- form
        Ui.InputField name = new Ui.InputField(t, "e.g. Blue water bottle", null, t.accent);
        Ui.ComboField place = new Ui.ComboField(t, ItemRepository.NSUT_LOCATIONS);
        Ui.InputField area = new Ui.InputField(t, "Floor, room or landmark", null, t.accent);
        Ui.InputField date = new Ui.InputField(t, "YYYY-MM-DD", null, t.accent);
        date.setText(LocalDate.now().toString());
        Ui.InputField contact = new Ui.InputField(t, "you@nsut.ac.in or office", null, t.accent);
        Ui.AreaBox details = new Ui.AreaBox(t, 3);

        String[] cats = {"Accessories", "Electronics", "Books & notes", "Other"};
        String[] chosen = {cats[0]};
        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipRow.setOpaque(false);
        java.util.List<Ui.Chip> chips = new java.util.ArrayList<>();
        for (String c : cats) {
            Ui.Chip chip = new Ui.Chip(t, c);
            chip.setActive(c.equals(chosen[0]));
            chip.addActionListener(e -> {
                chosen[0] = c;
                for (Ui.Chip other : chips) other.setActive(other.getText().equals(c));
            });
            chips.add(chip);
            chipRow.add(chip);
        }

        JLabel error = new JLabel(" ");
        error.setFont(Theme.font(Font.BOLD, 13f));
        error.setForeground(t.dark ? new Color(251, 113, 133) : Theme.ROSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(22, 28, 4, 28));
        put(form, label(t, "What did you find? *"), 0, 0, 2, true);
        put(form, name, 0, 1, 2, false);
        put(form, label(t, "Category"), 0, 2, 2, true);
        put(form, chipRow, 0, 3, 2, false);
        put(form, label(t, "Campus location *"), 0, 4, 1, true);
        put(form, label(t, "Specific area (optional)"), 1, 4, 1, true);
        put(form, place, 0, 5, 1, false);
        put(form, area, 1, 5, 1, false);
        put(form, label(t, "Date found *"), 0, 6, 1, true);
        put(form, label(t, "Your contact (email or office) *"), 1, 6, 1, true);
        put(form, date, 0, 7, 1, false);
        put(form, contact, 1, 7, 1, false);
        put(form, label(t, "Helpful identifying details"), 0, 8, 2, true);
        put(form, details, 0, 9, 2, false);
        put(form, error, 0, 10, 2, true);
        root.add(form, BorderLayout.CENTER);

        // ----- footer
        Ui.PillButton cancel = new Ui.PillButton(t, "Cancel", null, Ui.PillButton.Kind.OUTLINE);
        Ui.PillButton post = new Ui.PillButton(t, "Post item", "plus", Ui.PillButton.Kind.PRIMARY);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, t.border), new EmptyBorder(0, 0, 0, 18)));
        footer.add(cancel);
        footer.add(post);
        root.add(footer, BorderLayout.SOUTH);

        cancel.addActionListener(e -> d.dispose());
        post.addActionListener(e -> {
            try {
                if (name.getText().isBlank() || contact.getText().isBlank())
                    throw new IllegalArgumentException("Item name and contact are required.");
                LocalDate when;
                try {
                    when = LocalDate.parse(date.getText().trim());
                } catch (Exception ex) {
                    throw new IllegalArgumentException("Date must look like 2026-11-14 (YYYY-MM-DD).");
                }
                String loc = place.text();
                if (loc.isBlank()) throw new IllegalArgumentException("Please add where you found it.");
                if (!area.getText().isBlank()) loc += " · " + area.getText().trim();
                result[0] = new FoundItem(name.getText().trim(), chosen[0], loc, when,
                        details.area.getText().trim(), contact.getText().trim(), "Unclaimed");
                d.dispose();
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        });

        finish(d, root, owner, post, 600);
        return d;
    }

    // ---------------------------------------------------------------- contact the finder

    /** @return true if the person chose "Mark as claimed". */
    static boolean contact(Frame owner, Theme t, FoundItem item) {
        boolean[] mark = {false};
        JDialog d = contactDialog(owner, t, item, mark);
        d.setVisible(true);
        return mark[0];
    }

    static JDialog contactDialog(Frame owner, Theme t, FoundItem item, boolean[] mark) {
        JDialog d = new JDialog(owner, "Contact the finder", true);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(t.surface);
        root.add(header(t, "mail", "Contact the finder", item.getName()), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(24, 28, 10, 28));

        JLabel cap = label(t, "FINDER'S CONTACT");
        cap.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(cap);
        body.add(Box.createVerticalStrut(8));

        Ui.Round box = new Ui.Round(Theme.alpha(t.accent, t.dark ? 40 : 18), Theme.alpha(t.accent, 90), 18);
        box.setLayout(new BorderLayout(12, 0));
        box.setBorder(new EmptyBorder(14, 18, 14, 14));
        JLabel who = new JLabel(item.getContact());
        who.setFont(Theme.font(Font.BOLD, 17f));
        who.setForeground(t.ink);
        Ui.PillButton copy = new Ui.PillButton(t, "Copy", "copy", Ui.PillButton.Kind.OUTLINE);
        Dimension cp = new Dimension(copy.getPreferredSize().width + 24, 42);
        copy.setPreferredSize(cp);
        copy.addActionListener(e -> {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(item.getContact()), null);
                copy.setText("Copied!");
            } catch (Exception ignored) {
                copy.setText("Select & copy");
            }
        });
        box.add(who, BorderLayout.CENTER);
        box.add(copy, BorderLayout.EAST);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        body.add(box);
        body.add(Box.createVerticalStrut(16));

        JLabel hint = new JLabel("<html><body style='width:400px'>When you reach out, mention an identifying detail "
                + "(colour, marks, what's inside) so the finder can verify that the item is yours.</body></html>");
        hint.setFont(Theme.font(Font.PLAIN, 14f));
        hint.setForeground(t.body);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(hint);
        body.add(Box.createVerticalStrut(10));
        root.add(body, BorderLayout.CENTER);

        boolean open = item.getStatus().equals("Unclaimed");
        Ui.PillButton close = new Ui.PillButton(t, open ? "Not yet" : "Close", null, Ui.PillButton.Kind.OUTLINE);
        close.addActionListener(e -> d.dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, t.border), new EmptyBorder(0, 0, 0, 18)));
        footer.add(close);
        Ui.PillButton claim = null;
        if (open) {
            claim = new Ui.PillButton(t, "Mark as claimed", "check", Ui.PillButton.Kind.PRIMARY);
            claim.addActionListener(e -> {
                mark[0] = true;
                d.dispose();
            });
            footer.add(claim);
        }
        root.add(footer, BorderLayout.SOUTH);
        finish(d, root, owner, claim != null ? claim : close, 520);
        return d;
    }

    // ---------------------------------------------------------------- shared bits

    private static JPanel header(Theme t, String icon, String title, String sub) {
        Ui.HeroPanel band = new Ui.HeroPanel(t, 0, false);
        band.setLayout(new BorderLayout(16, 0));
        band.setBorder(new EmptyBorder(22, 28, 22, 28));
        JComponent tile = new JComponent() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = Ui.aa(g0);
                g.setColor(new Color(255, 255, 255, 46));
                g.fillRoundRect(0, 0, 52, 52, 18, 18);
                Icons.draw(g, icon, 13, 13, 26, Color.WHITE, 2.1f);
                g.dispose();
            }
        };
        tile.setPreferredSize(new Dimension(52, 52));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel h = new JLabel(title);
        h.setFont(Theme.font(Font.BOLD, 22f));
        h.setForeground(Color.WHITE);
        JLabel s = new JLabel(sub);
        s.setFont(Theme.font(Font.PLAIN, 14f));
        s.setForeground(new Color(232, 230, 255));
        s.setBorder(new EmptyBorder(3, 0, 0, 0));
        text.add(Box.createVerticalGlue());
        text.add(h);
        text.add(s);
        text.add(Box.createVerticalGlue());
        band.add(tile, BorderLayout.WEST);
        band.add(text, BorderLayout.CENTER);
        return band;
    }

    private static JLabel label(Theme t, String s) {
        JLabel l = new JLabel(s);
        l.setFont(Theme.font(Font.BOLD, 12.5f));
        l.setForeground(t.body);
        return l;
    }

    private static void put(JPanel form, JComponent c, int x, int y, int w, boolean isLabel) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = x;
        gc.gridy = y;
        gc.gridwidth = w;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
        int left = (w == 1 && x == 1) ? 7 : 0, right = (w == 1 && x == 0) ? 7 : 0;
        gc.insets = new Insets(0, left, isLabel ? 6 : 14, right);
        form.add(c, gc);
    }

    private static void finish(JDialog d, JPanel root, Frame owner, JButton defaultBtn, int width) {
        d.setContentPane(root);
        root.setPreferredSize(new Dimension(width, root.getPreferredSize().height));
        d.getRootPane().setDefaultButton(defaultBtn);
        d.setResizable(false);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        root.getActionMap().put("close", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { d.dispose(); }
        });
        d.pack();
        d.setLocationRelativeTo(owner);
    }
}
