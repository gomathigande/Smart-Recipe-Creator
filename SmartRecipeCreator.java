import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SmartRecipeCreator.java
 *
 * A beautiful Java Swing GUI application that suggests recipes
 * based on user-provided available ingredients.
 *
 * Single-file runnable program. Java 8+.
 *
 * Author: ChatGPT (Tailored for you)
 */
public class SmartRecipeCreator extends JFrame {

    // Colors & fonts to make it look nice
    private static final Color BG = new Color(245, 241, 236);          // light warm background
    private static final Color PANEL = Color.WHITE;
    private static final Color ACCENT = new Color(72, 133, 237);       // blue accent
    private static final Color MUTED = new Color(113, 113, 113);
    private static final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 20);
    private static final Font SUB_HEADER_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font TEXT_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private JTextField ingredientField;
    private JButton findButton;
    private JLabel resultCountLabel;
    private JPanel resultsPanel;
    private JScrollPane resultsScroll;

    // The in-memory recipe database
    private List<Recipe> recipes;

    public SmartRecipeCreator() {
        setTitle("🍲 Smart Recipe Creator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 650);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(760, 520));

        // Load recipes
        recipes = RecipeDatabase.getPreloadedRecipes();

        // Build UI
        initComponents();
    }

    private void initComponents() {
        // Main container
        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(BG);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setContentPane(content);

        // Top panel: title + input
        JPanel topPanel = new JPanel(new BorderLayout(12, 12));
        topPanel.setOpaque(false);

        // Title area
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("🍽  Smart Recipe Creator");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(ACCENT);
        titlePanel.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("<html><i>Type what you have and we'll suggest quick recipes!</i></html>");
        subtitle.setFont(TEXT_FONT);
        subtitle.setForeground(MUTED);
        titlePanel.add(subtitle, BorderLayout.SOUTH);

        topPanel.add(titlePanel, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = new JPanel(new BorderLayout(8, 8));
        inputPanel.setOpaque(false);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        ingredientField = new JTextField();
        ingredientField.setFont(TEXT_FONT);
        ingredientField.setBorder(new RoundedBorder(8, new Color(210,210,210)));
        ingredientField.setToolTipText("Enter comma separated ingredients (e.g. rice, tomato, onion)");

        findButton = new JButton("Find Recipes");
        findButton.setFont(SUB_HEADER_FONT);
        findButton.setForeground(Color.WHITE);
        findButton.setBackground(ACCENT);
        findButton.setFocusPainted(false);
        findButton.setBorder(new EmptyBorder(10, 12, 10, 12));
        findButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // handle enter key in text field
        ingredientField.addActionListener(e -> findButton.doClick());

        findButton.addActionListener(e -> onFindRecipes());

        // small hint panel to the left
        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hintPanel.setOpaque(false);
        JLabel hint = new JLabel("\uD83D\uDCDD Enter ingredients:");
        hint.setFont(TEXT_FONT);
        hint.setForeground(MUTED);
        hintPanel.add(hint);

        inputPanel.add(ingredientField, BorderLayout.CENTER);
        inputPanel.add(findButton, BorderLayout.EAST);
        topPanel.add(inputPanel, BorderLayout.SOUTH);

        content.add(topPanel, BorderLayout.NORTH);

        // Center: results area (scrollable)
        resultsPanel = new JPanel();
        resultsPanel.setOpaque(false);
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        resultsScroll = new JScrollPane(resultsPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        resultsScroll.getVerticalScrollBar().setUnitIncrement(12);
        resultsScroll.setBorder(null);
        resultsScroll.setOpaque(false);
        resultsScroll.getViewport().setOpaque(false);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);

        // result count label
        resultCountLabel = new JLabel("Enter ingredients and click \"Find Recipes\" to begin");
        resultCountLabel.setFont(TEXT_FONT);
        resultCountLabel.setForeground(MUTED);
        centerWrapper.add(resultCountLabel, BorderLayout.NORTH);
        centerWrapper.add(resultsScroll, BorderLayout.CENTER);

        content.add(centerWrapper, BorderLayout.CENTER);

        // Footer: small tips
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.setOpaque(false);
        JLabel tip = new JLabel("\uD83D\uDCA1 Tip: Use commas to separate ingredients. Try: rice, tomato, onion");
        tip.setFont(new Font("SansSerif", Font.ITALIC, 12));
        tip.setForeground(MUTED);
        footer.add(tip);

        content.add(footer, BorderLayout.SOUTH);

        // Pre-populate with a friendly example search
        ingredientField.setText("rice, tomato, onion, salt, oil");
        onFindRecipes(); // show initial suggestions
    }

    private void onFindRecipes() {
        String input = ingredientField.getText().trim().toLowerCase();
        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter at least one ingredient.", "No ingredients", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // parse ingredients
        Set<String> available = Arrays.stream(input.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        // compute matches
        List<MatchResult> matches = new ArrayList<>();
        for (Recipe r : recipes) {
            Set<String> ri = r.getIngredients().stream().map(String::toLowerCase).collect(Collectors.toSet());
            Set<String> intersection = new HashSet<>(available);
            intersection.retainAll(ri);
            int matchCount = intersection.size();
            if (matchCount > 0) {
                double matchPercent = ((double) matchCount) / ri.size(); // fraction of recipe ingredients matched
                matches.add(new MatchResult(r, matchCount, matchPercent));
            }
        }

        // sort by matchPercent desc, then by fewer missing ingredients (i.e. larger matchCount)
        matches.sort((a, b) -> {
            int cmp = Double.compare(b.matchPercent, a.matchPercent);
            if (cmp != 0) return cmp;
            cmp = Integer.compare(b.matchCount, a.matchCount);
            if (cmp != 0) return cmp;
            // as tie-breaker, shorter cook time (if known)
            return Integer.compare(a.recipe.getTimeMinutes(), b.recipe.getTimeMinutes());
        });

        // update UI
        resultsPanel.removeAll();
        if (matches.isEmpty()) {
            resultCountLabel.setText("No matching recipes found. Try adding more ingredients.");
            JLabel none = new JLabel("😕 No recipes match your ingredients. Try: onion, tomato, potato, rice, pasta ...");
            none.setFont(TEXT_FONT);
            none.setForeground(MUTED);
            none.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
            resultsPanel.add(none);
        } else {
            resultCountLabel.setText("Found " + matches.size() + " possible recipe" + (matches.size() > 1 ? "s" : ""));
            for (MatchResult m : matches) {
                resultsPanel.add(createRecipeCard(m));
                resultsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        resultsPanel.revalidate();
        resultsPanel.repaint();

        // scroll to top
        SwingUtilities.invokeLater(() -> resultsScroll.getViewport().setViewPosition(new Point(0, 0)));
    }

    // Create a nicely styled "card" for each recipe result
    private JPanel createRecipeCard(MatchResult match) {
        Recipe r = match.recipe;

        JPanel card = new RoundedPanel(16, PANEL);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        // Header: name + quick meta
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        // Name + emoji
        JLabel nameLabel = new JLabel(" " + r.getName());
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        nameLabel.setForeground(new Color(34, 34, 34));

        // small emoji based on difficulty / type
        String emoji = "🍲";
        if (r.getName().toLowerCase().contains("pasta")) emoji = "🍝";
        if (r.getName().toLowerCase().contains("potato")) emoji = "🥔";
        if (r.getName().toLowerCase().contains("tomato")) emoji = "🍅";
        nameLabel.setIcon(createEmojiIcon(emoji));

        header.add(nameLabel, BorderLayout.WEST);

        // meta (time, difficulty, match percent)
        JPanel meta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        meta.setOpaque(false);

        JLabel matchLabel = new JLabel(String.format("Match: %.0f%%", match.matchPercent * 100));
        matchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        matchLabel.setForeground(ACCENT);

        JLabel timeLabel = new JLabel("⏱ " + r.getTimeMinutes() + " mins");
        timeLabel.setFont(TEXT_FONT);

        JLabel diffLabel = new JLabel("⭐ " + r.getDifficulty());
        diffLabel.setFont(TEXT_FONT);

        meta.add(matchLabel);
        meta.add(timeLabel);
        meta.add(diffLabel);

        header.add(meta, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        // Center: ingredients and steps (split)
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 0));
        center.setOpaque(false);

        JTextArea ingArea = new JTextArea();
        ingArea.setEditable(false);
        ingArea.setLineWrap(true);
        ingArea.setWrapStyleWord(true);
        ingArea.setFont(TEXT_FONT);
        ingArea.setText(String.join(", ", r.getIngredients()));
        ingArea.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(230,230,230)), "Ingredients"));
        ingArea.setBackground(new Color(255,255,255,245));

        JTextArea stepsArea = new JTextArea();
        stepsArea.setEditable(false);
        stepsArea.setLineWrap(true);
        stepsArea.setWrapStyleWord(true);
        stepsArea.setFont(TEXT_FONT);
        stepsArea.setText(r.getSteps());
        stepsArea.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(230,230,230)), "Steps"));
        stepsArea.setBackground(new Color(255,255,255,245));

        center.add(new JScrollPane(ingArea));
        center.add(new JScrollPane(stepsArea));

        card.add(center, BorderLayout.CENTER);

        // Footer: action buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);

        JButton viewBtn = new JButton("View Full");
        viewBtn.setBackground(new Color(245, 245, 245));
        viewBtn.setFocusPainted(false);
        viewBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewBtn.addActionListener(e -> showFullRecipeDialog(r));

        JButton useBtn = new JButton("I have ingredients");
        useBtn.setBackground(ACCENT);
        useBtn.setForeground(Color.WHITE);
        useBtn.setFocusPainted(false);
        useBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        useBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Great! You're ready to make " + r.getName() + ".\nEstimated time: " + r.getTimeMinutes() + " minutes.",
                    "Let's Cook!", JOptionPane.INFORMATION_MESSAGE);
        });

        footer.add(viewBtn);
        footer.add(useBtn);

        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private Icon createEmojiIcon(String emoji) {
        // Using JLabel text as icon would be more complex. Instead create a small label and render as icon is complicated.
        // We simply return null and set text with emoji in label. But above we set icon via setIcon(createEmojiIcon(...))
        // For simplicity, return a 1x1 transparent icon to keep text aligned. (Swing will still show emoji in label text itself.)
        return new EmptyIcon(1, 1);
    }

    private void showFullRecipeDialog(Recipe r) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(TEXT_FONT);
        StringBuilder sb = new StringBuilder();
        sb.append(r.getName()).append("\n\n");
        sb.append("Time: ").append(r.getTimeMinutes()).append(" minutes\n");
        sb.append("Difficulty: ").append(r.getDifficulty()).append("\n\n");
        sb.append("Ingredients:\n");
        for (String ing : r.getIngredients()) {
            sb.append(" - ").append(ing).append("\n");
        }
        sb.append("\nSteps:\n").append(r.getSteps()).append("\n");
        area.setText(sb.toString());
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(520, 420));
        JOptionPane.showMessageDialog(this, scroll, r.getName(), JOptionPane.PLAIN_MESSAGE);
    }

    // ---------- Helper classes ----------

    private static class MatchResult {
        Recipe recipe;
        int matchCount;
        double matchPercent;

        public MatchResult(Recipe recipe, int matchCount, double matchPercent) {
            this.recipe = recipe;
            this.matchCount = matchCount;
            this.matchPercent = matchPercent;
        }
    }

    // Minimal Recipe class
    private static class Recipe {
        private final String name;
        private final List<String> ingredients;
        private final int timeMinutes;
        private final String difficulty;
        private final String steps;

        public Recipe(String name, List<String> ingredients, int timeMinutes, String difficulty, String steps) {
            this.name = name;
            this.ingredients = new ArrayList<>(ingredients);
            this.timeMinutes = timeMinutes;
            this.difficulty = difficulty;
            this.steps = steps;
        }

        public String getName() { return name; }
        public List<String> getIngredients() { return Collections.unmodifiableList(ingredients); }
        public int getTimeMinutes() { return timeMinutes; }
        public String getDifficulty() { return difficulty; }
        public String getSteps() { return steps; }
    }

    // Preloaded recipes - easy to extend
    private static class RecipeDatabase {
        public static List<Recipe> getPreloadedRecipes() {
            List<Recipe> list = new ArrayList<>();

            list.add(new Recipe("Tomato Rice",
                    Arrays.asList("rice", "tomato", "onion", "salt", "oil"),
                    20, "Easy",
                    "1. Boil the rice and keep aside.\n2. Heat oil, sauté sliced onions until golden.\n3. Add chopped tomatoes and cook until soft.\n4. Add spices (salt) and cooked rice.\n5. Mix well and simmer for 3-4 minutes. Serve hot."));

            list.add(new Recipe("Vegetable Pulao",
                    Arrays.asList("rice", "peas", "carrot", "onion", "salt", "oil"),
                    30, "Medium",
                    "1. Rinse and soak rice for 10 minutes.\n2. Sauté onion, peas and carrots in oil.\n3. Add rice and water, season with salt and whole spices if available.\n4. Cook until rice is done. Fluff and serve."));

            list.add(new Recipe("Simple Pasta",
                    Arrays.asList("pasta", "tomato", "onion", "salt", "oil", "garlic"),
                    25, "Easy",
                    "1. Boil pasta until al dente.\n2. In a pan, sauté garlic and onion in oil.\n3. Add chopped tomatoes, simmer to make a sauce.\n4. Toss pasta with sauce, season, and serve with grated cheese if available."));

            list.add(new Recipe("Potato Fry",
                    Arrays.asList("potato", "salt", "oil", "turmeric", "chili"),
                    15, "Easy",
                    "1. Peel and slice potatoes.\n2. Heat oil, add turmeric and fry potatoes until golden and crisp.\n3. Season with salt and chili powder. Serve as a side."));

            list.add(new Recipe("Tomato Curry",
                    Arrays.asList("tomato", "onion", "salt", "oil", "chili", "water"),
                    20, "Medium",
                    "1. Heat oil, sauté onions until translucent.\n2. Add chopped tomatoes and cook until mushy.\n3. Add water and spices; simmer to a curry consistency.\n4. Garnish and serve with rice or roti."));

            // A few extras to improve suggestions
            list.add(new Recipe("Egg Fried Rice",
                    Arrays.asList("rice", "egg", "onion", "oil", "salt", "soy sauce"),
                    20, "Easy",
                    "1. Scramble eggs and keep aside.\n2. Sauté onion, add rice and soy sauce.\n3. Mix eggs back in and serve."));
            list.add(new Recipe("Masala Omelette",
                    Arrays.asList("egg", "onion", "tomato", "salt", "chili"),
                    8, "Very Easy",
                    "1. Beat eggs with chopped onion and tomato.\n2. Pour into pan and cook both sides until set.\n3. Serve with bread."));
            list.add(new Recipe("Aloo Tomato Stir",
                    Arrays.asList("potato", "tomato", "onion", "salt", "oil"),
                    18, "Easy",
                    "1. Cube potatoes and par-cook them.\n2. Sauté onion and tomato, add potatoes and cook until done."));

            return list;
        }
    }

    // Rounded border class for text field aesthetic
    private static class RoundedBorder implements Border {
        private int radius;
        private Color color;
        public RoundedBorder(int radius, Color color) { this.radius = radius; this.color = color; }
        public Insets getBorderInsets(Component c) { return new Insets(this.radius+1, this.radius+1, this.radius+2, this.radius); }
        public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width-1, height-1, radius, radius);
        }
    }

    // A white rounded panel to simulate cards
    private static class RoundedPanel extends JPanel {
        private int radius;
        private Color bg;
        public RoundedPanel(int radius, Color bg) {
            super();
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // drop shadow (subtle)
            g2.setColor(new Color(200,200,200,60));
            g2.fillRoundRect(4, 6, getWidth()-8, getHeight()-8, radius, radius);

            // main background
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth()-8, getHeight()-8, radius, radius);
            super.paintComponent(g);
        }
        @Override
        public Dimension getPreferredSize() {
            return super.getPreferredSize();
        }
    }
private static class EmptyIcon implements Icon {
        private final int w, h;
        public EmptyIcon(int w, int h) { this.w = w; this.h = h; }
        public void paintIcon(Component c, Graphics g, int x, int y) {}
        public int getIconWidth() { return w; }
        public int getIconHeight() { return h; }
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        // run UI on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look and feel for smoother appearance
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            SmartRecipeCreator app = new SmartRecipeCreator();
            app.setVisible(true);
        });
    }
}