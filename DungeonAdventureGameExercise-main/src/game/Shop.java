package game;

import model.characters.Character;
import model.exceptions.InvalidActionException;
import model.items.Item;
import model.items.Weapon;
import model.items.Armor;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {
    
    private String name;
    private ArrayList<Item> inventory;
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי
    
    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }
    
    // ============================================================
    // TODO: ניהול מלאי החנות
    // ============================================================
    
    /**
     * TODO: מימוש addItemToShop
     * מוסיף פריט לחנות עם כמות מסוימת.
     * 
     * @param item הפריט להוספה
     * @param quantity הכמות
     */
    public void addItemToShop(Item item, int quantity) {

        if (!inventory.contains(item)) {
            inventory.add(item);
        }

        int nowStock = getItemStock(item.getName());
        stock.put(item.getName(), nowStock + quantity);
    }
    
    /**
     * TODO: מימוש getAvailableItems
     * מחזיר רשימה של כל הפריטים הזמינים (שיש מהם במלאי).
     * 
     * @return רשימת פריטים זמינים
     */
    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> available = new ArrayList<>();
        for (Item i : inventory) {
            if (getItemStock(i.getName()) > 0) {
                available.add(i);
            }
        }
        return available;
    }
    
    /**
     * TODO: מימוש getItemsByCategory
     * מחזיר פריטים לפי קטגוריה (Weapon, Armor, Potion).
     * השתמש ב-instanceof.
     * 
     * @param category שם הקטגוריה ("weapon", "armor", "potion")
     * @return רשימת פריטים מהקטגוריה
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> list = new ArrayList<>();
        for (Item i : inventory) {
            if (category.equals("weapon") && i instanceof Weapon) {
                list.add(i);
            } else if (category.equals("armor") && i instanceof Armor) {
                list.add(i);
            } else if (category.equals("potion") && i instanceof Potion) {
                list.add(i);
            }
        }
        return list;
    }
    
    // ============================================================
    // TODO: קנייה ומכירה
    // ============================================================
    
    /**
     * TODO: מימוש buyItem
     * השחקן קונה פריט מהחנות.
     * 
     * @param customer השחקן הקונה
     * @param itemName שם הפריט לקנייה
     * @return הפריט שנקנה
     * @throws ItemNotFoundException אם הפריט לא קיים בחנות
     * @throws InsufficientGoldException אם אין מספיק זהב
     * @throws InventoryFullException אם המלאי של השחקן מלא
     */
    public Item buyItem(Character customer, String itemName) 
            throws ItemNotFoundException, InsufficientGoldException, 
                   InventoryFullException {

        Item item = null;
        for (Item i : inventory) {
            if (i.getName().equalsIgnoreCase(itemName)) {
                item = i;
                break;
            }
        }

        if (item == null || getItemStock(itemName) <= 0) {
            throw new ItemNotFoundException(itemName);
        }
        if (customer.getGold() < item.getBuyPrice()) {
            throw new InsufficientGoldException(item.getBuyPrice(), customer.getGold());
        }

        customer.spendGold(item.getBuyPrice());
        customer.addItem(item);

        int Stock = stock.get(itemName);
        stock.put(itemName, Stock - 1);

        return item;
    }
    
    /**
     * TODO: מימוש sellItem
     * השחקן מוכר פריט לחנות.
     * 
     * @param seller השחקן המוכר
     * @param itemName שם הפריט למכירה
     * @return כמות הזהב שהתקבלה
     * @throws ItemNotFoundException אם הפריט לא נמצא במלאי השחקן
     * @throws InvalidActionException אם הפריט לא ניתן למכירה
     */
    public int sellItem(Character seller, String itemName) 
            throws ItemNotFoundException,InvalidActionException {

        Item item = null;
        for (Item i : seller.getInventory()) {
            if (i.getName().equalsIgnoreCase(itemName)) {
                item = i;
                break;
            }
        }

        if (item == null) {
            throw new ItemNotFoundException(itemName);
        }


        if (!item.isSellable()) {
            throw new InvalidActionException("sellItem","isnt sellable");
        }

        int price = item.getSellPrice();
        seller.removeItem(item.getName());
        seller.addGold(price);
        addItemToShop(item, 1);

        return price;
    }
    
    /**
     * TODO: מימוש getItemStock
     * מחזיר את כמות המלאי של פריט מסוים.
     * 
     * @param itemName שם הפריט
     * @return הכמות במלאי, או 0 אם לא קיים
     */
    public int getItemStock(String itemName) {
        if (stock.containsKey(itemName)) {
            return stock.get(itemName);
        }
        return 0;
    }
    
    /**
     * TODO: מימוש getTotalValue
     * מחשב את הערך הכולל של כל הפריטים בחנות.
     * 
     * @return הערך הכולל
     */
    public int getTotalValue() {
        int totalValue = 0;
        for (Item i : inventory) {
            int amount = getItemStock(i.getName());
            totalValue += (i.getBuyPrice() * amount);
        }
        return totalValue;
    }
    
    // ============================================================
    // TODO: דוחות (שימוש ב-HashMap)
    // ============================================================
    
    /**
     * TODO: מימוש getInventoryReport
     * מחזיר HashMap עם דוח מלאי: שם פריט -> מידע (מחיר וכמות).
     * 
     * @return HashMap של (String -> String) בפורמט "Price: X, Stock: Y"
     */
    public HashMap<String, String> getInventoryReport() {
        HashMap<String, String> report = new HashMap<>();
        for (Item i : inventory) {
            String info = "Price: " + i.getBuyPrice() + ", Stock: " +
                    getItemStock(i.getName());
            report.put(i.getName(), info);
        }
        return report;
    }
    
    /**
     * TODO: מימוש getPriceComparison
     * משווה מחירים בין קנייה למכירה.
     * 
     * @return HashMap של (String -> int[]) כאשר [0]=buyPrice, [1]=sellPrice
     */
    public HashMap<String, int[]> getPriceComparison() {
        HashMap<String, int[]> comparison = new HashMap<>();
        for (Item i : inventory) {
            int[] prices = { i.getBuyPrice(), i.getSellPrice() };
            comparison.put(i.getName(), prices);
        }
        return comparison;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public int getUniqueItemCount() {
        return inventory.size();
    }
    
    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }
    
    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
            name, getUniqueItemCount(), getTotalItemCount());
    }
}
