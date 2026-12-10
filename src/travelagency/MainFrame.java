// ============================================================================
// FILE : MainFrame.java
// ROLE : The main window. It stays the same all the time; only the page in the middle is replaced.
// KEY POINTS:
//   - Top (fixed): menu bar, blue banner, 3-step bar
//   - Middle (scrolls): the current page (Dashboard, Book Travel, View Booking ...)
//   - Bottom: the footer with the copyright text and the Database Settings link
//   - showDashboard() / showBook() / showView() / showBye() change the page
// ============================================================================
package travelagency;

// Imports: swing = window and components, borders = empty space and lines around components,
// awt = layouts, colors and screen size, Year = the current year for the footer.
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Year;

// JFrame = a normal window with a title bar.
public class MainFrame extends JFrame {
    // Title and subtitle shown in the blue banner (the "hero").
    private final JLabel heroTitle = UI.heading("", 27, Color.WHITE);
    private final JLabel heroSub = UI.label("", Font.PLAIN, 15, new Color(0xD6E8F2));
    // The 3-step bar and the holder that can hide it.
    private final JPanel stepBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
    private final JPanel stepHolder = new JPanel(new BorderLayout());
    // pageHolder = the middle area where the current page is placed.
    private final JPanel pageHolder = new JPanel(new GridBagLayout());
    // The page scrolls inside this scroll pane when the window is too small.
    private final JScrollPane scroll;
    // currentWrap = the wrapper around the page shown now, currentStepper = the step bar shown now.
    private JComponent currentWrap;
    private Stepper currentStepper;
    // The width (in pixels) the current page wants.
    private int pageWidth = 860;
    // The three menu buttons at the top ("pills").
    private final NavPill dashPill = new NavPill("Dashboard", "home");
    private final NavPill bookPill = new NavPill("Book Travel", "plane");
    private final NavPill viewPill = new NavPill("View Booking", "search");

    public MainFrame() {
        // The window title.
        super("Travel Agency");
        // Closing the window ends the program.
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Choose a window size that fits this monitor.
        fitToScreen();
        setLayout(new BorderLayout());

        // The holder of the 3-step bar. It is hidden until the Book Travel page needs it.
        stepHolder.setBackground(UI.BG);
        stepHolder.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, UI.BORDER), new EmptyBorder(12, 16, 12, 16)));
        stepBar.setOpaque(false);
        stepHolder.add(stepBar, BorderLayout.CENTER);
        stepHolder.setVisible(false);
        // TOP of the window: menu bar, blue banner, then the step bar.
        // These stay in place while the page below scrolls.
        JPanel top = new JPanel(new BorderLayout());
        top.add(buildNavBar(), BorderLayout.NORTH);
        JPanel below = new JPanel(new BorderLayout());
        below.add(buildHero(), BorderLayout.NORTH);
        below.add(stepHolder, BorderLayout.CENTER);
        top.add(below, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // CENTER of the window: the page area and the footer, inside a scroll pane.
        JPanel center = new JPanel();
        center.setLayout(new BorderLayout());
        center.setBackground(UI.BG);
        pageHolder.setOpaque(false);
        pageHolder.setBorder(new EmptyBorder(24, 16, 24, 16));
        center.add(pageHolder, BorderLayout.CENTER);
        center.add(buildFooter(), BorderLayout.SOUTH);

        // Scroll pane: a vertical scroll bar only when needed, never a horizontal one.
        scroll = new JScrollPane(center, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        add(scroll, BorderLayout.CENTER);
        // When the window is resized, adjust the page and the step bar to the new width.
        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { onResized(); }
        });

        // The program starts on the Dashboard.
        showDashboard();
    }

    // ============================================================
    // DESIGN: Window size fits ANY monitor
    //   Uses the usable screen area (taskbar excluded). The window is never bigger than the screen,
    //   so the bottom buttons are always on screen; if the page is taller it scrolls inside.
    // ============================================================
    private void fitToScreen() {
        // Find out the usable screen area (the taskbar is excluded).
        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration();
        Rectangle area = gc.getBounds();
        Insets in = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        int availW = area.width - in.left - in.right;
        int availH = area.height - in.top - in.bottom;
        // Preferred size 1100 x 780, but never bigger than the screen.
        int w = Math.min(1100, availW);
        int h = Math.min(780, availH);
        setMinimumSize(new Dimension(Math.min(720, availW), Math.min(520, availH)));
        setSize(w, h);
        // Put the window in the middle of the screen.
        setLocation(area.x + in.left + (availW - w) / 2, area.y + in.top + (availH - h) / 2);
    }

    // Page switching: each method creates a page and shows it in the middle area.
    public void showDashboard() { show(new DashboardPage(this, null), 1000, false); }
    public void showDashboard(String errMsg) { show(new DashboardPage(this, errMsg), 1000, false); }
    public void showBook()      { show(new BookingWizard(this), 860, true); }
    public void showView()      { show(new ViewPage(this)); }

    // The goodbye page (Exit button): a thank-you text with "Start again" and "Close application".
    public void showBye() {
        setHeader("dash", "Goodbye", "We hope to see you again");
        Card card = new Card(null, null);
        card.setBorder(new EmptyBorder(28, 26, 28, 26));

        JLabel title = UI.heading("Thank you for using Travel Agency.", 24, UI.DARK);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = UI.label("Goodbye! Have a safe and happy journey.", Font.PLAIN, 16, UI.MUTED);
        sub.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        RoundButton again = UI.primaryButton("Start again", null);
        again.addActionListener(e -> showDashboard());
        RoundButton close = UI.lightButton("Close application");
        close.addActionListener(e -> System.exit(0));
        buttons.add(again);
        buttons.add(close);

        card.body.put(title, 8);
        card.body.put(sub, 18);
        card.body.put(buttons, 0);
        show(card);
    }

    // show(...) puts a page into the middle area.
    // width = how wide the page wants to be, topAligned = stick to the top (true) or centre vertically (false).
    private void show(JComponent page) {
        show(page, 860, false);
    }

    private void show(JComponent page, int width, boolean topAligned) {
        pageWidth = width;
        // A wrapper that keeps the page width inside the window width (see availableWidth()).
        JPanel wrap = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                int want = Math.max(pageWidth, page.getPreferredSize().width);
                return new Dimension(Math.min(want, availableWidth()), super.getPreferredSize().height);
            }
        };
        wrap.setOpaque(false);
        wrap.add(page, BorderLayout.CENTER);

        currentWrap = wrap;
        // Remove the old page, add the new one and scroll to the top.
        pageHolder.removeAll();
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = topAligned ? GridBagConstraints.NORTH
                : GridBagConstraints.CENTER;
        g.weightx = 1;
        g.weighty = 1;
        pageHolder.add(wrap, g);
        pageHolder.revalidate();
        pageHolder.repaint();
        scrollTop();
    }

    // Lets a page (for example Book Travel) change the alignment after it was shown.
    public void setTopAligned(boolean top) {
        if (currentWrap == null) return;
        GridBagLayout lay = (GridBagLayout) pageHolder.getLayout();
        GridBagConstraints g = lay.getConstraints(currentWrap);
        g.anchor = top ? GridBagConstraints.NORTH : GridBagConstraints.CENTER;
        lay.setConstraints(currentWrap, g);
        pageHolder.revalidate();
        pageHolder.repaint();
    }

    // Lets a page change its own width (the receipt is wider than the forms).
    public void setPageWidth(int w) {
        pageWidth = w;
        pageHolder.revalidate();
    }

    // ============================================================
    // LOGIC: 3-step bar always visible
    //   The Stepper is placed OUTSIDE the scroll area, so it stays on screen when the page scrolls.
    // ============================================================
    public void setStepper(Stepper s) {
        stepBar.removeAll();
        if (s != null) {
            s.setPreferredSize(new Dimension(Math.min(860, availableWidth()), 72));
            stepBar.add(s);
        }
        currentStepper = s;
        stepHolder.setVisible(s != null);
        stepBar.revalidate();
        stepBar.repaint();
        pageHolder.revalidate();
    }

    // ============================================================
    // DESIGN: Responsive width
    //   Pages and the 3-step bar never get wider than the window, so nothing is cut off on a narrow screen.
    // ============================================================
    private int availableWidth() {
        int w = scroll == null ? 0 : scroll.getViewport().getWidth();
        if (w <= 0) w = getWidth();
        return Math.max(300, w - 32);
    }

    private void onResized() {
        if (currentStepper != null && stepHolder.isVisible()) {
            currentStepper.setPreferredSize(new Dimension(Math.min(860, availableWidth()), 72));
            stepBar.revalidate();
        }
        pageHolder.revalidate();
    }

    // Scrolls the page back to the top. invokeLater = after the page has been laid out.
    public void scrollTop() {
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    // Sets the text of the blue banner and highlights the active menu button.
    // The step bar is hidden here; the Book Travel page shows it again with setStepper().
    public void setHeader(String nav, String title, String sub) {
        heroTitle.setText(title);
        heroSub.setText(sub);
        stepHolder.setVisible(false);
        dashPill.setActive(nav.equals("dash"));
        bookPill.setActive(nav.equals("book"));
        viewPill.setActive(nav.equals("view"));
    }

    // ============================================================
    // LOGIC: Top menu bar
    //   Dashboard / Book Travel / View Booking buttons.
    // ============================================================
    private JComponent buildNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, UI.BORDER), new EmptyBorder(12, 24, 12, 24)));

        // Left side: the round "T" logo and the name. Clicking it opens the Dashboard.
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logo.setOpaque(false);
        GradientPanel mark = new GradientPanel(
                new Color[]{UI.PRIMARY, new Color(0x3A9CC0)}, new float[]{0f, 1f}, 10, 0);
        mark.setLayout(new GridBagLayout());
        mark.setPreferredSize(new Dimension(36, 36));
        mark.add(UI.heading("T", 19, Color.WHITE));
        logo.add(mark);
        logo.add(UI.brand(21, UI.DARK, UI.ACCENT2));
        logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showDashboard(); }
        });
        bar.add(logo, BorderLayout.WEST);

        // Right side: the three menu buttons.
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        nav.setOpaque(false);
        dashPill.addActionListener(e -> showDashboard());
        bookPill.addActionListener(e -> showBook());
        viewPill.addActionListener(e -> showView());
        nav.add(dashPill);
        nav.add(bookPill);
        nav.add(viewPill);
        bar.add(nav, BorderLayout.EAST);
        return bar;
    }

    // NavPill = one rounded menu button with an icon. It is blue when active and light blue when the mouse is over it.
    private static class NavPill extends JButton {
        private final String iconName;
        private boolean active;

        NavPill(String text, String icon) {
            super(text);
            this.iconName = icon;
            setFont(UI.buttonFont(15));
            UI.flat(this);
            setBorder(new EmptyBorder(9, 16, 9, 16));
            setIconTextGap(7);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setActive(false);
        }

        // Active page = white text on blue. The other buttons have dark text.
        void setActive(boolean a) {
            active = a;
            setForeground(a ? Color.WHITE : UI.DARK);
            setIcon(Icons.icon(iconName, 17, a ? Color.WHITE : UI.DARK));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = UI.g2(g);
            if (active) {
                g2.setColor(UI.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            } else if (getModel().isRollover()) {
                g2.setColor(UI.LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            }
            g2.dispose();
            Graphics2D tg = UI.g2(g);
            super.paintComponent(tg);
            tg.dispose();
        }
    }

    // The blue banner under the menu: page title and subtitle (changed by setHeader()).
    private JComponent buildHero() {
        GradientPanel hero = new GradientPanel(
                new Color[]{UI.DARK, UI.PRIMARY, new Color(0x1A7FA6)}, new float[]{0f, 0.55f, 1f}, 0, 1);
        hero.setLayout(new GridBagLayout());
        hero.setBorder(new EmptyBorder(16, 20, 16, 20));
        Column c = new Column();
        heroTitle.setHorizontalAlignment(SwingConstants.CENTER);
        heroSub.setHorizontalAlignment(SwingConstants.CENTER);
        c.put(heroTitle, 7);
        c.put(heroSub, 0);
        GridBagConstraints g = new GridBagConstraints();
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        hero.add(c, g);
        return hero;
    }

    // one dark line at the bottom: copyright + a link to the database settings
    // ============================================================
    // LOGIC: Footer
    //   Copyright line (year is read from the computer) + 'Database Settings' link.
    // ============================================================
    private JComponent buildFooter() {
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.CENTER, 32, 22));
        foot.setBackground(UI.DARK);
        Color soft = new Color(0xBBD3E0);
        foot.add(UI.label("\u00a9 " + Year.now() + " Travel Agency. All rights reserved.", Font.PLAIN, 15, soft));
        // The "Database Settings" link opens the settings window. If new settings were saved, go to the Dashboard.
        foot.add(footLink("Database Settings", () -> {
            if (DbSettingsDialog.show(this, null)) showDashboard();
        }));
        return foot;
    }

    // A clickable text label. It turns white when the mouse is over it.
    private JLabel footLink(String text, Runnable action) {
        JLabel l = UI.label(text, Font.PLAIN, 15, new Color(0xBBD3E0));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { action.run(); }
            public void mouseEntered(MouseEvent e) { l.setForeground(Color.WHITE); }
            public void mouseExited(MouseEvent e)  { l.setForeground(new Color(0xBBD3E0)); }
        });
        return l;
    }

}
