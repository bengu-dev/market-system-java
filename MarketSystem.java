import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.*;

/**
 * 🛒 Market Yönetim Sistemi
 * Kavramlar: OOP, Generics, Interface, Stream API, File I/O, Design Pattern
 */

// Fiyatlandırma stratejisi — Strategy Pattern
interface PricingStrategy {
    double calculatePrice(double basePrice, int quantity);
    String getStrategyName();
}

class RegularPricing implements PricingStrategy {
    @Override public double calculatePrice(double basePrice, int quantity) { return basePrice * quantity; }
    @Override public String getStrategyName() { return "Normal Fiyat"; }
}

class BulkDiscountPricing implements PricingStrategy {
    private int threshold;
    private double discountRate;

    public BulkDiscountPricing(int threshold, double discountRate) {
        this.threshold = threshold;
        this.discountRate = discountRate;
    }

    @Override
    public double calculatePrice(double basePrice, int quantity) {
        if (quantity >= threshold) return basePrice * quantity * (1 - discountRate);
        return basePrice * quantity;
    }

    @Override
    public String getStrategyName() {
        return threshold + "+ adet için %" + (int)(discountRate * 100) + " indirim";
    }
}

class Product {
    private String id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private PricingStrategy pricingStrategy;

    public Product(String id, String name, String category, double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.pricingStrategy = new RegularPricing();
    }

    public void setPricingStrategy(PricingStrategy strategy) { this.pricingStrategy = strategy; }

    public double calculateTotal(int quantity) { return pricingStrategy.calculatePrice(price, quantity); }

    public boolean sell(int quantity) {
        if (quantity > stock) return false;
        stock -= quantity;
        return true;
    }

    public void restock(int quantity) { stock += quantity; }

    public boolean isLowStock() { return stock < 10; }

    @Override
    public String toString() {
        return String.format("[%s] %-20s | Kat: %-12s | %.2f TL | Stok: %d %s",
            id, name, category, price, stock, isLowStock() ? "⚠️ DÜŞÜK" : "");
    }

    public String getId()       { return id; }
    public String getName()     { return name; }
    public String getCategory() { return category; }
    public double getPrice()    { return price; }
    public int getStock()       { return stock; }
}

class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public double getTotal() { return product.calculateTotal(quantity); }

    @Override
    public String toString() {
        return String.format("  %-20s x%d = %.2f TL (%s)",
            product.getName(), quantity, getTotal(),
            product.pricingStrategy != null ? "" : "");
    }

    public Product getProduct() { return product; }
    public int getQuantity()    { return quantity; }
}

class ShoppingCart {
    private Map<String, CartItem> items = new LinkedHashMap<>();

    public void addItem(Product product, int quantity) {
        if (!product.sell(quantity)) {
            System.out.printf("❌ '%s' için yeterli stok yok! (Mevcut: %d)%n",
                product.getName(), product.getStock());
            return;
        }
        items.merge(product.getId(),
            new CartItem(product, quantity),
            (existing, newItem) -> new CartItem(product, existing.getQuantity() + quantity));
        System.out.printf("✅ %dx %s sepete eklendi. (%.2f TL)%n",
            quantity, product.getName(), product.calculateTotal(quantity));
    }

    public void removeItem(String productId) {
        CartItem item = items.remove(productId);
        if (item != null) {
            item.getProduct().restock(item.getQuantity());
            System.out.println("✅ " + item.getProduct().getName() + " sepetten çıkarıldı.");
        }
    }

    public double getTotal() {
        return items.values().stream().mapToDouble(CartItem::getTotal).sum();
    }

    public void printCart() {
        System.out.println("\n🛒 SEPET İÇERİĞİ:");
        if (items.isEmpty()) { System.out.println("  Sepet boş!"); return; }
        items.values().forEach(System.out::println);
        System.out.printf("  %-20s       = %.2f TL%n", "TOPLAM", getTotal());
    }

    public Map<String, CartItem> getItems() { return items; }
    public boolean isEmpty() { return items.isEmpty(); }
    public void clear() { items.clear(); }
}

class Receipt {
    private String receiptId;
    private List<CartItem> items;
    private double total;
    private double paid;
    private LocalDateTime dateTime;

    public Receipt(List<CartItem> items, double total, double paid) {
        this.receiptId = "RCP-" + System.currentTimeMillis();
        this.items = new ArrayList<>(items);
        this.total = total;
        this.paid = paid;
        this.dateTime = LocalDateTime.now();
    }

    public void print() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        System.out.println("\n========== FİŞ ==========");
        System.out.println("Fiş No : " + receiptId);
        System.out.println("Tarih  : " + dateTime.format(fmt));
        System.out.println("-------------------------");
        items.forEach(System.out::println);
        System.out.println("-------------------------");
        System.out.printf("TOPLAM : %.2f TL%n", total);
        System.out.printf("ÖDENEN : %.2f TL%n", paid);
        System.out.printf("PARA ÜS: %.2f TL%n", paid - total);
        System.out.println("=========================\n");
    }

    public void saveToFile() throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter("receipts.txt", true))) {
            w.write("=== " + receiptId + " | " + dateTime + " ===");
            w.newLine();
            for (CartItem item : items) {
                w.write(item.toString());
                w.newLine();
            }
            w.write("TOPLAM: " + total);
            w.newLine(); w.newLine();
        }
    }
}

class Market {
    private String name;
    private Map<String, Product> inventory = new LinkedHashMap<>();

    public Market(String name) { this.name = name; }

    public void addProduct(Product p) { inventory.put(p.getId(), p); }

    public Product findProduct(String id) { return inventory.get(id); }

    public void searchByName(String keyword) {
        System.out.println("\n🔍 '" + keyword + "' arama sonuçları:");
        inventory.values().stream()
            .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
            .forEach(System.out::println);
    }

    public void listByCategory(String category) {
        System.out.println("\n📦 Kategori: " + category);
        inventory.values().stream()
            .filter(p -> p.getCategory().equalsIgnoreCase(category))
            .forEach(System.out::println);
    }

    public void checkLowStock() {
        System.out.println("\n⚠️ DÜŞÜK STOK UYARISI:");
        inventory.values().stream()
            .filter(Product::isLowStock)
            .forEach(System.out::println);
    }

    public Receipt checkout(ShoppingCart cart, double paid) throws IOException {
        if (cart.isEmpty()) throw new IllegalStateException("❌ Sepet boş!");
        double total = cart.getTotal();
        if (paid < total) throw new IllegalArgumentException(
            String.format("❌ Yetersiz ödeme! Gereken: %.2f TL", total));

        Receipt receipt = new Receipt(new ArrayList<>(cart.getItems().values()), total, paid);
        receipt.print();
        receipt.saveToFile();
        cart.clear();
        return receipt;
    }

    public void printInventory() {
        System.out.println("\n========== " + name.toUpperCase() + " STOK LİSTESİ ==========");
        inventory.values().forEach(System.out::println);
        System.out.printf("Toplam %d ürün | Toplam stok değeri: %.2f TL%n",
            inventory.size(),
            inventory.values().stream().mapToDouble(p -> p.getPrice() * p.getStock()).sum());
    }
}

public class MarketSystem {
    public static void main(String[] args) throws IOException {
        Market market = new Market("Bengü Market");

        Product p1 = new Product("P001", "Süt 1L", "Süt Ürünleri", 28.50, 50);
        Product p2 = new Product("P002", "Ekmek", "Fırın", 7.50, 100);
        Product p3 = new Product("P003", "Elma 1kg", "Meyve", 34.90, 30);
        Product p4 = new Product("P004", "Makarna 500g", "Kuru Gıda", 18.75, 5); // düşük stok
        Product p5 = new Product("P005", "Su 1.5L", "İçecek", 12.00, 200);

        // Toplu alım indirimi
        p5.setPricingStrategy(new BulkDiscountPricing(10, 0.15)); // 10+ alınca %15 indirim

        market.addProduct(p1); market.addProduct(p2); market.addProduct(p3);
        market.addProduct(p4); market.addProduct(p5);

        market.printInventory();
        market.checkLowStock();

        // Alışveriş
        ShoppingCart cart = new ShoppingCart();
        cart.addItem(p1, 2);
        cart.addItem(p2, 1);
        cart.addItem(p3, 3);
        cart.addItem(p5, 12); // indirim devreye girer
        cart.addItem(p4, 10); // stok yetersiz
        cart.printCart();

        market.checkout(cart, 300.0);
        market.printInventory();
    }
}
