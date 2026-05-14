import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

class Recipe implements Serializable {
    private final String name;
    private final String ingredients;
    private final String steps;
    private final String cookingTime;
    private final String category;

    public Recipe(String name, String ingredients, String steps, String cookingTime, String category) {
        this.name = name;
        this.ingredients = ingredients;
        this.steps = steps;
        this.cookingTime = cookingTime;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public String getIngredients() {
        return ingredients;
    }

    @Override
    public String toString() {
        return "Name: " + name + "\nCategory: " + category + "\nIngredients: " + ingredients +
               "\nSteps: " + steps + "\nCooking Time: " + cookingTime + "\n";
    }
}

public class RecipeManager {
    private JFrame frame;
    private JTextArea displayArea;
    private List<Recipe> recipes;

    public RecipeManager() {
        recipes = new ArrayList<>();
        initializeUI();
    }

    private void initializeUI() {
        frame = new JFrame("Recipe Manager");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(Color.decode("#E8F5E9")); 

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Arial", Font.PLAIN, 14));
        displayArea.setBackground(Color.decode("#D1E7FD")); 
        displayArea.setForeground(Color.BLACK);
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.decode("#388E3C"), 2)); 
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(1, 5, 10, 10));
        buttonPanel.setBackground(Color.decode("#81C784")); 

        JButton addRecipeButton = createStyledButton("Add Recipe", "#388E3C");
        JButton searchRecipeButton = createStyledButton("Search Recipe", "#1976D2");
        JButton saveRecipesButton = createStyledButton("Save Recipes", "#388E3C");
        JButton loadRecipesButton = createStyledButton("Load Recipes", "#1976D2");
        JButton deleteRecipeButton = createStyledButton("Delete Recipe", "#388E3C");

        addRecipeButton.addActionListener(e -> addRecipe());
        searchRecipeButton.addActionListener(e -> searchRecipe());
        saveRecipesButton.addActionListener(e -> saveRecipesToFile());
        loadRecipesButton.addActionListener(e -> loadRecipesFromFile());
        deleteRecipeButton.addActionListener(e -> deleteRecipe());

        buttonPanel.add(addRecipeButton);
        buttonPanel.add(searchRecipeButton);
        buttonPanel.add(saveRecipesButton);
        buttonPanel.add(loadRecipesButton);
        buttonPanel.add(deleteRecipeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        frame.add(mainPanel);
        frame.setVisible(true);
    }

    private JButton createStyledButton(String text, String colorHex) {
        JButton button = new JButton(text);
        button.setBackground(Color.decode(colorHex));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        return button;
    }

    private void addRecipe() {
        JTextField nameField = new JTextField();
        JTextField ingredientsField = new JTextField();
        JTextField stepsField = new JTextField();
        JTextField timeField = new JTextField();
        JTextField categoryField = new JTextField();

        Object[] fields = {
            "Name:", nameField,
            "Ingredients (comma-separated):", ingredientsField,
            "Steps:", stepsField,
            "Cooking Time:", timeField,
            "Category:", categoryField
        };

        int result = JOptionPane.showConfirmDialog(frame, fields, "Add Recipe", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            String ingredients = ingredientsField.getText();
            String steps = stepsField.getText();
            String cookingTime = timeField.getText();
            String category = categoryField.getText();

            if (!name.isEmpty()) {
                recipes.add(new Recipe(name, ingredients, steps, cookingTime, category));
                displayArea.append("Recipe added: " + name + "\n\n");
            } else {
                JOptionPane.showMessageDialog(frame, "Recipe name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveRecipesToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("recipes.dat"))) {
            oos.writeObject(recipes);
            JOptionPane.showMessageDialog(frame, "Recipes saved successfully!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving recipes: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadRecipesFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("recipes.dat"))) {
            recipes = (List<Recipe>) ois.readObject();
            displayArea.setText("Recipes loaded successfully!\n\n");
            for (Recipe recipe : recipes) {
                displayArea.append(recipe + "\n\n");
            }
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(frame, "Error loading recipes: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchRecipe() {
        String searchTerm = JOptionPane.showInputDialog(frame, "Enter the recipe name or ingredient to search:");
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            StringBuilder result = new StringBuilder();
            for (Recipe recipe : recipes) {
                if (recipe.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                    recipe.getIngredients().toLowerCase().contains(searchTerm.toLowerCase())) {
                    result.append(recipe).append("\n");
                }
            }

            if (result.length() > 0) {
                displayArea.setText("Search Results:\n\n" + result.toString());
            } else {
                displayArea.setText("No recipes found matching: " + searchTerm);
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Please enter a valid search term.", "Search Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRecipe() {
        String nameToDelete = JOptionPane.showInputDialog(frame, "Enter the name of the recipe to delete:");
        if (nameToDelete != null && !nameToDelete.trim().isEmpty()) {
            nameToDelete = nameToDelete.trim(); 
            boolean found = false;

            for (int i = 0; i < recipes.size(); i++) {
                if (recipes.get(i).getName().equalsIgnoreCase(nameToDelete)) {
                    recipes.remove(i);
                    found = true;
                    break;
                }
            }

            if (found) {
                displayArea.setText("Recipe deleted: " + nameToDelete + "\n\n");
                for (Recipe recipe : recipes) {
                    displayArea.append(recipe + "\n\n");
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Recipe not found!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Please enter a valid recipe name.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RecipeManager::new);
    }
}