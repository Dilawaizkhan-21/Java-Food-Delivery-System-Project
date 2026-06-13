package fooddelivery;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class FoodDeliveryGUI extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────
    private static final Color BG         = new Color(13,  15,  23);
    private static final Color SURFACE    = new Color(20,  23,  36);
    private static final Color CARD       = new Color(28,  32,  48);
    private static final Color CARD_HVR   = new Color(35,  40,  58);
    private static final Color ACCENT     = new Color(230, 100,  40);
    private static final Color ACCENT_DIM = new Color(180,  75,  25);
    private static final Color GREEN      = new Color( 40, 190, 110);
    private static final Color RED        = new Color(220,  60,  60);
    private static final Color PURPLE     = new Color(110,  70, 200);
    private static final Color TEXT       = new Color(230, 232, 245);
    private static final Color TEXT_DIM   = new Color(120, 128, 158);
    private static final Color BORDER     = new Color( 38,  44,  64);
    private static final Color DIVIDER    = new Color( 44,  50,  72);

    // ── Emoji font — tries best available on the OS ──────────────────
    private static final Font EMOJI_FONT = resolveEmojiFont(28);

    private static Font resolveEmojiFont(float size) {
        String[] candidates = {
            "Segoe UI Emoji",   // Windows
            "Apple Color Emoji",// macOS
            "Noto Color Emoji", // Linux
            "Twemoji Mozilla",  // Firefox / some Linux
            "EmojiOne Mozilla",
            "Symbola",          // fallback unicode font
            "Dialog"            // absolute last resort
        };
        for (String name : candidates) {
            Font f = new Font(name, Font.PLAIN, (int) size);
            if (!f.getFamily().equals("Dialog") || name.equals("Dialog"))
                return f.deriveFont(size);
        }
        return new Font("Dialog", Font.PLAIN, (int) size);
    }

    private JPanel      mainPanel;
    private Customer    currentCustomer;
    private Restaurant[] restaurants;

    // ────────────────────────────────────────────────────────────────
    public FoodDeliveryGUI() {
        setTitle("QuickBite  |  Food Delivery");
        setSize(980, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        initializeData();
        showLoginScreen();
        setVisible(true);
    }

    // ── Sample data ──────────────────────────────────────────────────
    private void initializeData() {
        Food[] biryaniMenu = {
            new Food("F001", "Chicken Biryani",       450, "Biryani"),
            new Food("F002", "Mutton Biryani",         600, "Biryani"),
            new Food("F003", "Vegetable Pulao",        320, "Rice"),
            new Food("F004", "Seekh Kabab (6 pcs)",   380, "BBQ")
        };
        Food[] pizzaMenu = {
            new Food("F005", "Cheese Pizza (Large)",   680, "Pizza"),
            new Food("F006", "Pepperoni Pizza",        820, "Pizza"),
            new Food("F007", "Garlic Bread",           200, "Sides"),
            new Food("F008", "Coke 1.5L",              140, "Beverage")
        };
        Food[] burgerMenu = {
            new Food("F009", "Classic Beef Burger",    420, "Burger"),
            new Food("F010", "Double Smash Burger",    580, "Burger"),
            new Food("F011", "Crispy Fries (Large)",   200, "Sides"),
            new Food("F012", "Chocolate Milkshake",    280, "Beverage")
        };
        restaurants = new Restaurant[]{
            new Restaurant("R01", "Biryani House",  "Gulshan-e-Iqbal, Karachi", 4.5, biryaniMenu),
            new Restaurant("R02", "Pizza Paradise", "Clifton, Karachi",          4.8, pizzaMenu),
            new Restaurant("R03", "Burger Bros",    "DHA Phase 5, Lahore",       4.6, burgerMenu)
        };
    }

    // ════════════════════════════════════════════════════════════════
    //  EMOJI LABEL  — renders emoji in a font that actually shows them
    // ════════════════════════════════════════════════════════════════
    /**
     * A JPanel that draws an emoji at a given font size, then a plain-text
     * label beside it. Works on Windows (Segoe UI Emoji), macOS (Apple Color
     * Emoji) and most Linux distros that have Noto Color Emoji installed.
     */
    private static JPanel emojiLabel(String emoji, String text,
                                     Font textFont, Color textColor,
                                     float emojiSize) {
        JPanel p = new JPanel(null) {
            @Override public Dimension getPreferredSize() { return new Dimension(400, 34); }
            @Override protected void paintComponent(Graphics g) {
                // panel is transparent — do NOT call super (avoids flicker)
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                // draw emoji
                g2.setFont(EMOJI_FONT.deriveFont(emojiSize));
                g2.setColor(textColor);
                FontMetrics efm = g2.getFontMetrics();
                int ey = (getHeight() + efm.getAscent() - efm.getDescent()) / 2;
                g2.drawString(emoji, 0, ey);
                int ew = efm.stringWidth(emoji) + 6;
                // draw text
                g2.setFont(textFont);
                g2.setColor(textColor);
                FontMetrics tfm = g2.getFontMetrics();
                int ty = (getHeight() + tfm.getAscent() - tfm.getDescent()) / 2;
                g2.drawString(text, ew, ty);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    /** Simpler version: emoji + text as a plain positioned panel */
    private JPanel emojiPanel(String emoji, String label, float emojiSz,
                               Font txtFont, Color col, int x, int y, int w, int h) {
        JPanel p = emojiLabel(emoji, label, txtFont, col, emojiSz);
        p.setBounds(x, y, w, h);
        return p;
    }

    // ════════════════════════════════════════════════════════════════
    //  LOGIN SCREEN
    // ════════════════════════════════════════════════════════════════
    private void showLoginScreen() {
        mainPanel = basePanel();

        // ── Left brand panel ─────────────────────────────────────
        JPanel left = gradientPanel(ACCENT, ACCENT_DIM, 0, 0, 400, 740);
        mainPanel.add(left);

        // Big emoji — drawn via Graphics so it uses emoji font
        JPanel bigEmoji = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(EMOJI_FONT.deriveFont(72f));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String s = "\uD83C\uDF54"; // hamburger
                int x = (getWidth()  - fm.stringWidth(s)) / 2;
                int y = (getHeight() + fm.getAscent()  - fm.getDescent()) / 2;
                g2.drawString(s, x, y);
                g2.dispose();
            }
        };
        bigEmoji.setOpaque(false);
        bigEmoji.setBounds(100, 160, 200, 100);
        left.add(bigEmoji);

        JLabel brand = centeredLabel("QuickBite",
                new Font("Georgia", Font.BOLD, 38), Color.WHITE, 50, 272, 300, 50);
        left.add(brand);

        JLabel tag = centeredHtml("<div style='text-align:center'>Fast. Fresh.<br>Delivered to your door.</div>",
                new Font("Segoe UI", Font.PLAIN, 15), new Color(255,220,200), 30, 330, 340, 55);
        left.add(tag);

        // Feature rows with emojis
        addFeatureRow(left, "\u23F1", "30-45 Min Delivery", 90, 420); // stopwatch
        addFeatureRow(left, "\uD83C\uDFE6", "100+ Restaurants",   90, 462); // convenience store
        addFeatureRow(left, "\uD83D\uDD12", "Safe Payments",       90, 504); // lock

        // Divider
        JPanel div = solidPanel(DIVIDER, 400, 0, 1, 740);
        mainPanel.add(div);

        // ── Right form ───────────────────────────────────────────
        int fx = 450, fw = 460;

        JLabel title = label("Sign In", new Font("Georgia", Font.BOLD, 28),
                TEXT, fx, 130, fw, 40);
        mainPanel.add(title);

        JLabel sub = label("Enter your credentials to continue",
                new Font("Segoe UI", Font.PLAIN, 13), TEXT_DIM, fx, 175, fw, 22);
        mainPanel.add(sub);

        mainPanel.add(solidPanel(ACCENT, fx, 205, 55, 2));

        // Email
        mainPanel.add(fieldLabel("Email Address", fx, 228));
        JTextField emailFld = inputField(fx, 248, fw);
        mainPanel.add(emailFld);

        // Password
        mainPanel.add(fieldLabel("Password", fx, 308));
        JPasswordField passFld = passwordField(fx, 328, fw);
        mainPanel.add(passFld);

        // Demo hint box
        JPanel hint = new JPanel(null);
        hint.setBounds(fx, 384, fw, 36);
        hint.setBackground(new Color(230,100,40,22));
        hint.setBorder(BorderFactory.createLineBorder(new Color(230,100,40,70), 1));
        JLabel hintTxt = label("Demo:  ahmed@email.com   /   pass123",
                new Font("Segoe UI", Font.PLAIN, 11), new Color(230,165,110), 12, 10, 430, 18);
        hint.add(hintTxt);
        mainPanel.add(hint);

        JButton loginBtn = primaryBtn("Sign In", ACCENT, fx, 436, fw, 46);
        JButton regBtn   = outlineBtn("Create New Account", fx, 492, fw, 42);
        mainPanel.add(loginBtn);
        mainPanel.add(regBtn);

        loginBtn.addActionListener(e -> {
            String em = emailFld.getText().trim();
            String pw = new String(passFld.getPassword()).trim();
            if (em.isEmpty() || pw.isEmpty()) { err("Please fill in all fields."); return; }
            if (em.equals("ahmed@email.com") && pw.equals("pass123")) {
                currentCustomer = new Customer("C001","Ahmed Ali","ahmed@email.com","03001234567","pass123","Karachi",5000);
                showDashboard();
            } else if (em.equals("fatima@email.com") && pw.equals("pass456")) {
                currentCustomer = new Customer("C002","Fatima Khan","fatima@email.com","03009876543","pass456","Lahore",3500);
                showDashboard();
            } else {
                err("Invalid email or password. Please try again.");
            }
        });
        regBtn.addActionListener(e -> showRegisterScreen());
        refresh();
    }

    /** Small helper: add a feature row (emoji + text) to the left panel */
    private void addFeatureRow(JPanel parent, String emoji, String text, int x, int y) {
        JPanel row = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                // background pill
                g2.setColor(new Color(255,255,255,28));
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                // emoji
                g2.setFont(EMOJI_FONT.deriveFont(15f));
                FontMetrics efm = g2.getFontMetrics();
                int ey = (getHeight() + efm.getAscent() - efm.getDescent()) / 2;
                g2.setColor(Color.WHITE);
                g2.drawString(emoji, 10, ey);
                int ew = efm.stringWidth(emoji) + 16;
                // label
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                FontMetrics tfm = g2.getFontMetrics();
                int ty = (getHeight() + tfm.getAscent() - tfm.getDescent()) / 2;
                g2.drawString(text, ew, ty);
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setBounds(x, y, 220, 32);
        parent.add(row);
    }

    // ════════════════════════════════════════════════════════════════
    //  REGISTER SCREEN
    // ════════════════════════════════════════════════════════════════
    private void showRegisterScreen() {
        mainPanel = basePanel();

        JPanel left = gradientPanel(GREEN.darker(), new Color(20,130,70), 0, 0, 400, 740);
        mainPanel.add(left);

        JLabel stepLbl = centeredLabel("New Account",
                new Font("Segoe UI", Font.PLAIN, 13), new Color(200,255,220), 40, 210, 320, 24);
        left.add(stepLbl);

        JLabel headLbl = centeredHtml("<div style='text-align:center'>Create Your<br>Account</div>",
                new Font("Georgia", Font.BOLD, 32), Color.WHITE, 30, 240, 340, 90);
        left.add(headLbl);

        // Pencil emoji
        JPanel pencil = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setFont(EMOJI_FONT.deriveFont(48f));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String s = "\u270F\uFE0F"; // pencil
                g2.drawString(s, (getWidth()-fm.stringWidth(s))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        pencil.setOpaque(false);
        pencil.setBounds(140, 150, 120, 70);
        left.add(pencil);

        JLabel subLbl = centeredHtml("<div style='text-align:center'>Fill in the form on the right<br>to get started.</div>",
                new Font("Segoe UI", Font.PLAIN, 13), new Color(210,245,225), 40, 345, 320, 55);
        left.add(subLbl);

        mainPanel.add(solidPanel(DIVIDER, 400, 0, 1, 740));

        // ── Right form ───────────────────────────────────────────
        int fx = 440, fw = 480, sy = 44, rh = 70;

        mainPanel.add(label("Register", new Font("Georgia", Font.BOLD, 28), TEXT, fx, sy, fw, 38));
        mainPanel.add(label("Fill in all fields to create your account.",
                new Font("Segoe UI", Font.PLAIN, 13), TEXT_DIM, fx, sy+42, fw, 20));
        mainPanel.add(solidPanel(GREEN, fx, sy+68, 55, 2));

        int base = sy + 82;

        // Full Name
        mainPanel.add(fieldLabel("Full Name", fx, base));
        JTextField nameFld  = inputField(fx, base+20, fw);  mainPanel.add(nameFld);

        // Email
        mainPanel.add(fieldLabel("Email Address", fx, base+rh));
        JTextField emailFld = inputField(fx, base+rh+20, fw); mainPanel.add(emailFld);

        // Phone
        mainPanel.add(fieldLabel("Phone Number", fx, base+rh*2));
        JTextField phoneFld = inputField(fx, base+rh*2+20, fw); mainPanel.add(phoneFld);

        // Password  |  Confirm Password  (side by side)
        int hw = (fw-10)/2;
        mainPanel.add(fieldLabel("Password", fx, base+rh*3));
        JPasswordField passFld = passwordField(fx, base+rh*3+20, hw); mainPanel.add(passFld);

        mainPanel.add(fieldLabel("Confirm Password", fx+hw+10, base+rh*3));
        JPasswordField confFld = passwordField(fx+hw+10, base+rh*3+20, hw); mainPanel.add(confFld);

        // Address
        mainPanel.add(fieldLabel("Delivery Address", fx, base+rh*4));
        JTextField addrFld  = inputField(fx, base+rh*4+20, fw); mainPanel.add(addrFld);

        int btnY = base + rh*5 + 10;
        JButton regBtn  = primaryBtn("Create Account", GREEN, fx, btnY,    fw, 46);
        JButton backBtn = outlineBtn("Back to Sign In",       fx, btnY+54, fw, 38);
        mainPanel.add(regBtn);
        mainPanel.add(backBtn);

        regBtn.addActionListener(e -> {
            String name  = nameFld.getText().trim();
            String email = emailFld.getText().trim();
            String phone = phoneFld.getText().trim();
            String pass  = new String(passFld.getPassword()).trim();
            String conf  = new String(confFld.getPassword()).trim();
            String addr  = addrFld.getText().trim();
            if (name.isEmpty()||email.isEmpty()||phone.isEmpty()||pass.isEmpty()||addr.isEmpty()) {
                err("All fields are required."); return; }
            if (!email.contains("@")||!email.contains(".")) { err("Invalid email address."); return; }
            if (phone.length() < 10) { err("Phone number must be at least 10 digits."); return; }
            if (pass.length()  < 6)  { err("Password must be at least 6 characters."); return; }
            if (!pass.equals(conf))  { err("Passwords do not match."); return; }
            JOptionPane.showMessageDialog(this,
                "Account created successfully!\n\nName:   "+name+"\nEmail:  "+email+
                "\n\nYou can now sign in.", "Registration Complete", JOptionPane.INFORMATION_MESSAGE);
            showLoginScreen();
        });
        backBtn.addActionListener(e -> showLoginScreen());
        refresh();
    }

    // ════════════════════════════════════════════════════════════════
    //  DASHBOARD
    // ════════════════════════════════════════════════════════════════
    private void showDashboard() {
        mainPanel = basePanel();

        // ── Nav bar ──────────────────────────────────────────────
        JPanel nav = solidPanel(SURFACE, 0, 0, 980, 58);
        nav.setBorder(BorderFactory.createMatteBorder(0,0,1,0,DIVIDER));
        mainPanel.add(nav);

        // Logo with emoji
        JPanel logoPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                // emoji
                g2.setFont(EMOJI_FONT.deriveFont(20f));
                g2.setColor(ACCENT);
                g2.drawString("\uD83C\uDF54", 0, 22); // hamburger
                // text
                g2.setFont(new Font("Georgia", Font.BOLD, 19));
                g2.drawString("QuickBite", 28, 22);
                g2.dispose();
            }
        };
        logoPanel.setOpaque(false);
        logoPanel.setBounds(18, 14, 200, 30);
        nav.add(logoPanel);

        JLabel userLbl = label("Signed in as:  "+currentCustomer.getName(),
                new Font("Segoe UI", Font.PLAIN, 12), TEXT_DIM, 230, 20, 280, 20);
        nav.add(userLbl);

        // Balance box
        JPanel balBox = new JPanel(null);
        balBox.setBounds(555, 11, 220, 36);
        balBox.setBackground(new Color(40,190,110,28));
        balBox.setBorder(BorderFactory.createLineBorder(new Color(40,190,110,80),1));
        nav.add(balBox);

        // wallet emoji + balance text inside balBox via custom paint
        JPanel balInner = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(EMOJI_FONT.deriveFont(14f));
                g2.setColor(GREEN);
                g2.drawString("\uD83D\uDCB0", 8, 22); // money bag
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString("Balance:  Rs. "+(int)currentCustomer.getBalance(), 28, 22);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize(){ return new Dimension(210,36); }
        };
        balInner.setOpaque(false);
        balInner.setBounds(0, 0, 220, 36);
        balBox.add(balInner);

        // keep reference so we can update it
        final JPanel[] balRef = { balInner };

        JButton logoutBtn = primaryBtn("Logout", RED, 888, 13, 78, 32);
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        nav.add(logoutBtn);
        logoutBtn.addActionListener(e -> { currentCustomer = null; showLoginScreen(); });

        // ── Welcome banner ───────────────────────────────────────
        JPanel banner = new JPanel(null);
        banner.setBounds(16, 68, 948, 52);
        banner.setBackground(CARD);
        banner.setBorder(BorderFactory.createLineBorder(DIVIDER,1));
        mainPanel.add(banner);

        JPanel bnrTxt = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(EMOJI_FONT.deriveFont(18f));
                g2.setColor(TEXT);
                g2.drawString("\uD83D\uDC4B", 14, 32); // waving hand
                g2.setFont(new Font("Georgia", Font.BOLD, 16));
                g2.drawString("Welcome back, "+currentCustomer.getName()
                        +"!   What would you like to order today?", 42, 32);
                g2.dispose();
            }
        };
        bnrTxt.setOpaque(false);
        bnrTxt.setBounds(0, 0, 900, 52);
        banner.add(bnrTxt);

        // ── Restaurants ──────────────────────────────────────────
        mainPanel.add(emojiSectionHeader("\uD83C\uDFE6", "Restaurants", 16, 136)); // convenience store
        DefaultListModel<String> restMdl = new DefaultListModel<>();
        for (Restaurant r : restaurants)
            restMdl.addElement("  "+r.getName()+"   ("+r.getLocation()+")");
        JList<String> restList = styledList(restMdl);
        mainPanel.add(scrollPane(restList, 16, 160, 290, 168));

        // ── Menu ─────────────────────────────────────────────────
        mainPanel.add(emojiSectionHeader("\uD83C\uDF7D", "Menu Items", 320, 136)); // fork & knife
        DefaultListModel<String> menuMdl = new DefaultListModel<>();
        JList<String> menuList = styledList(menuMdl);
        mainPanel.add(scrollPane(menuList, 320, 160, 360, 168));

        // ── Restaurant info ──────────────────────────────────────
        mainPanel.add(emojiSectionHeader("\uD83D\uDCCD", "Restaurant Info", 694, 136)); // pin
        JTextArea infoArea = outputArea();
        infoArea.setText("  Select a restaurant\n  to view details.");
        mainPanel.add(scrollPane(infoArea, 694, 160, 270, 168));

        // ── Action buttons ───────────────────────────────────────
        JPanel btnRow = solidPanel(SURFACE, 16, 344, 948, 52);
        btnRow.setBorder(BorderFactory.createLineBorder(DIVIDER,1));
        mainPanel.add(btnRow);

        JButton placeBtn   = emojiBtn("\uD83D\uDED2", "Place Order",  ACCENT,  12,  8, 198, 36); // shopping cart
        JButton viewBtn    = emojiBtn("\uD83D\uDCCB", "My Order",     PURPLE, 220,  8, 168, 36); // clipboard
        JButton fundsBtn   = emojiBtn("\uD83D\uDCB3", "Add Funds",    GREEN,  398,  8, 158, 36); // credit card
        JButton profileBtn = emojiBtn("\uD83D\uDC64", "My Profile",   CARD,   566,  8, 148, 36); // person
        profileBtn.setForeground(TEXT_DIM);
        profileBtn.setBorder(BorderFactory.createLineBorder(BORDER,1));
        btnRow.add(placeBtn); btnRow.add(viewBtn);
        btnRow.add(fundsBtn); btnRow.add(profileBtn);

        // ── Activity area ────────────────────────────────────────
        mainPanel.add(emojiSectionHeader("\uD83D\uDCCA", "Order Activity", 16, 410)); // bar chart
        JTextArea outArea = outputArea();
        outArea.setText("  Select a restaurant, choose a menu item, then click  [ Place Order ].");
        mainPanel.add(scrollPane(outArea, 16, 432, 948, 272));

        // ── Listeners ───────────────────────────────────────────
        restList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int idx = restList.getSelectedIndex();
            if (idx < 0) return;
            Restaurant r = restaurants[idx];
            DefaultListModel<String> m = new DefaultListModel<>();
            for (Food f : r.getMenu())
                m.addElement("  "+f.getName()+"   |   Rs. "+(int)f.getPrice()+"   ["+f.getCategory()+"]");
            menuList.setModel(m);
            infoArea.setText(
                "  Name     :  "+r.getName()+"\n"+
                "  Location :  "+r.getLocation()+"\n"+
                "  Rating   :  "+r.getRating()+" / 5.0"
            );
        });

        placeBtn.addActionListener(e -> {
            int ri = restList.getSelectedIndex();
            int fi = menuList.getSelectedIndex();
            if (ri < 0) { err("Please select a restaurant first."); return; }
            if (fi < 0) { err("Please select a menu item."); return; }
            Food food = restaurants[ri].getMenu()[fi];
            if (currentCustomer.getBalance() < food.getPrice()) {
                err("Insufficient balance.\nRequired: Rs. "+(int)food.getPrice()+
                    "\nAvailable: Rs. "+(int)currentCustomer.getBalance()+
                    "\n\nPlease add funds to continue."); return;
            }
            String[] opts = { "Credit Card", "Cash on Delivery" };
            int ch = JOptionPane.showOptionDialog(this,
                "Item:     "+food.getName()+"\nAmount:  Rs. "+(int)food.getPrice()+
                "\n\nSelect payment method:",
                "Confirm Order", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
            if (ch < 0) return;
            Payment pay = (ch == 0)
                ? new CreditCardPayment("1234567890123456", currentCustomer.getName(), "12/27")
                : new CashPayment();
            currentCustomer.orderFood(restaurants[ri], new Food[]{ food });
            currentCustomer.pay(pay);
            Order ord = currentCustomer.getCurrentOrder();
            if (ord != null && ord.getStatus().equals("Confirmed")) {
                // refresh balance display
                balInner.repaint();
                outArea.setText(
                    "  ORDER PLACED SUCCESSFULLY\n"+
                    "  "+"=".repeat(52)+"\n"+
                    "  Order ID      :  "+ord.getOrderId()+"\n"+
                    "  Restaurant    :  "+ord.getRestaurant().getName()+"\n"+
                    "  Item Ordered  :  "+food.getName()+"\n"+
                    "  Price         :  Rs. "+(int)food.getPrice()+"\n"+
                    "  Payment       :  "+(ch==0?"Credit Card":"Cash on Delivery")+"\n"+
                    "  Status        :  "+ord.getStatus()+"\n"+
                    "  Remaining Bal :  Rs. "+(int)currentCustomer.getBalance()+"\n\n"+
                    "  Estimated Delivery Time:  30 - 45 minutes"
                );
            }
        });

        viewBtn.addActionListener(e -> {
            Order ord = currentCustomer.getCurrentOrder();
            if (ord == null) { outArea.setText("  No active orders found."); return; }
            outArea.setText(
                "  MY ORDER DETAILS\n"+
                "  "+"=".repeat(40)+"\n"+
                "  Order ID    :  "+ord.getOrderId()+"\n"+
                "  Restaurant  :  "+ord.getRestaurant().getName()+"\n"+
                "  Total Items :  "+ord.getItemCount()+"\n"+
                "  Total Price :  Rs. "+(int)ord.getTotalPrice()+"\n"+
                "  Status      :  "+ord.getStatus()
            );
        });

        fundsBtn.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(this,
                "Current Balance:  Rs. "+(int)currentCustomer.getBalance()+
                "\n\nEnter amount to add (Rs.):", "Add Funds", JOptionPane.PLAIN_MESSAGE);
            if (input == null || input.trim().isEmpty()) return;
            try {
                double val = Double.parseDouble(input.trim());
                if (val <= 0) { err("Amount must be greater than zero."); return; }
                currentCustomer.addFunds(val);
                balInner.repaint();
                outArea.setText(
                    "  FUNDS ADDED\n"+
                    "  "+"=".repeat(30)+"\n"+
                    "  Amount Added  :  Rs. "+(int)val+"\n"+
                    "  New Balance   :  Rs. "+(int)currentCustomer.getBalance()
                );
            } catch (NumberFormatException ex) { err("Please enter a valid numeric amount."); }
        });

        profileBtn.addActionListener(e -> outArea.setText(
            "  MY PROFILE\n"+
            "  "+"=".repeat(40)+"\n"+
            "  Name      :  "+currentCustomer.getName()+"\n"+
            "  Email     :  "+currentCustomer.getEmail()+"\n"+
            "  Phone     :  "+currentCustomer.getPhone()+"\n"+
            "  Address   :  "+currentCustomer.getAddress()+"\n"+
            "  Balance   :  Rs. "+(int)currentCustomer.getBalance()
        ));

        refresh();
    }

    // ════════════════════════════════════════════════════════════════
    //  COMPONENT FACTORY
    // ════════════════════════════════════════════════════════════════

    /** Section header with emoji drawn via Graphics, no JLabel emoji issues */
    private JPanel emojiSectionHeader(String emoji, String text, int x, int y) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(EMOJI_FONT.deriveFont(12f));
                g2.setColor(ACCENT);
                FontMetrics ef = g2.getFontMetrics();
                g2.drawString(emoji, 0, ef.getAscent());
                int ew = ef.stringWidth(emoji)+5;
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.drawString(text.toUpperCase(), ew, ef.getAscent());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBounds(x, y, 300, 18);
        return p;
    }

    /** Button whose label has an emoji drawn alongside text */
    private JButton emojiBtn(String emoji, String text, Color bg,
                              int x, int y, int w, int h) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? bg.darker()
                        : getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                // emoji
                g2.setFont(EMOJI_FONT.deriveFont(13f));
                g2.setColor(Color.WHITE);
                FontMetrics ef = g2.getFontMetrics();
                int totalW = ef.stringWidth(emoji);
                Font tf = new Font("Segoe UI", Font.BOLD, 12);
                g2.setFont(tf);
                FontMetrics mf = g2.getFontMetrics();
                totalW += 5 + mf.stringWidth(text);
                int startX = (getWidth() - totalW) / 2;
                int baseY  = (getHeight() + ef.getAscent() - ef.getDescent()) / 2;
                g2.setFont(EMOJI_FONT.deriveFont(13f));
                g2.drawString(emoji, startX, baseY);
                startX += ef.stringWidth(emoji) + 5;
                g2.setFont(tf);
                baseY = (getHeight() + mf.getAscent() - mf.getDescent()) / 2;
                g2.drawString(text, startX, baseY);
                g2.dispose();
            }
        };
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBounds(x, y, w, h);
        return btn;
    }

    private void refresh() {
        setContentPane(mainPanel);
        mainPanel.revalidate(); mainPanel.repaint();
        revalidate(); repaint();
    }

    private JPanel basePanel() {
        JPanel p = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(BG); g.fillRect(0,0,getWidth(),getHeight());
            }
        };
        p.setPreferredSize(new Dimension(980,740));
        return p;
    }

    private JPanel gradientPanel(Color top, Color bot, int x, int y, int w, int h) {
        JPanel p = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0,0,top,0,getHeight(),bot));
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(new Color(255,255,255,14));
                g2.fillOval(-80,-80,300,300);
                g2.fillOval(getWidth()-160,getHeight()-200,280,280);
                g2.dispose();
            }
        };
        p.setBounds(x,y,w,h); p.setOpaque(false); return p;
    }

    private JPanel solidPanel(Color c, int x, int y, int w, int h) {
        JPanel p = new JPanel(null); p.setBackground(c); p.setBounds(x,y,w,h); return p;
    }

    private JLabel label(String t, Font f, Color c, int x, int y, int w, int h) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); l.setBounds(x,y,w,h); return l;
    }
    private JLabel centeredLabel(String t, Font f, Color c, int x, int y, int w, int h) {
        JLabel l = label(t,f,c,x,y,w,h); l.setHorizontalAlignment(SwingConstants.CENTER); return l;
    }
    private JLabel centeredHtml(String html, Font f, Color c, int x, int y, int w, int h) {
        JLabel l = new JLabel("<html>"+html+"</html>", SwingConstants.CENTER);
        l.setFont(f); l.setForeground(c); l.setBounds(x,y,w,h);
        l.setVerticalAlignment(SwingConstants.TOP); return l;
    }

    private JLabel fieldLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(TEXT_DIM); l.setBounds(x, y, 320, 16); return l;
    }

    private JTextField inputField(int x, int y, int w) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.setColor(isFocusOwner() ? ACCENT : BORDER);
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        tf.setOpaque(false); tf.setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
        tf.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tf.setForeground(TEXT); tf.setCaretColor(ACCENT);
        tf.setBounds(x,y,w,40); return tf;
    }

    private JPasswordField passwordField(int x, int y, int w) {
        JPasswordField pf = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.setColor(isFocusOwner() ? ACCENT : BORDER);
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        pf.setOpaque(false); pf.setBorder(BorderFactory.createEmptyBorder(0,12,0,12));
        pf.setFont(new Font("Segoe UI",Font.PLAIN,13));
        pf.setForeground(TEXT); pf.setCaretColor(ACCENT); pf.setEchoChar('*');
        pf.setBounds(x,y,w,40); return pf;
    }

    private JButton primaryBtn(String t, Color bg, int x, int y, int w, int h) {
        JButton b = new JButton(t) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color c=getModel().isPressed()?bg.darker():getModel().isRollover()?bg.brighter():bg;
                g2.setColor(c); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI",Font.BOLD,13)); b.setForeground(Color.WHITE);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBounds(x,y,w,h); return b;
    }

    private JButton outlineBtn(String t, int x, int y, int w, int h) {
        JButton b = new JButton(t) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()?CARD_HVR:CARD);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.setColor(ACCENT); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI",Font.BOLD,13)); b.setForeground(ACCENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBounds(x,y,w,h); return b;
    }

    private <T> JList<T> styledList(DefaultListModel<T> model) {
        JList<T> list = new JList<>(model);
        list.setBackground(CARD); list.setForeground(TEXT);
        list.setFont(new Font("Segoe UI",Font.PLAIN,13));
        list.setSelectionBackground(ACCENT); list.setSelectionForeground(Color.WHITE);
        list.setFixedCellHeight(38);
        list.setBorder(BorderFactory.createEmptyBorder(2,4,2,4)); return list;
    }

    private JScrollPane scrollPane(Component c, int x, int y, int w, int h) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBounds(x,y,w,h); sp.setBorder(BorderFactory.createLineBorder(BORDER,1));
        sp.getViewport().setBackground(CARD); sp.setBackground(CARD); return sp;
    }

    private JTextArea outputArea() {
        JTextArea ta = new JTextArea();
        ta.setEditable(false); ta.setBackground(CARD);
        ta.setForeground(new Color(195,205,228));
        ta.setFont(new Font("Consolas",Font.PLAIN,13));
        ta.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        ta.setLineWrap(false); return ta;
    }

    private void err(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(FoodDeliveryGUI::new);
    }
}