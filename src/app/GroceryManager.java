package app;

import java.util.*;
import java.io.*;
import java.nio.file.*;

public class GroceryManager {
    private List<GroceryItem> items = new ArrayList<>();
    private Path csvPath;

    public GroceryManager(String csvFile) {
        this.csvPath = Paths.get(csvFile);
        load();
    }

    public synchronized void load() {
        items.clear();
        if (!Files.exists(csvPath)) return;
        try (BufferedReader br = Files.newBufferedReader(csvPath)) {
            String line;
            while ((line = br.readLine()) != null) {
                GroceryItem it = GroceryItem.fromCSV(line);
                if (it != null) items.add(it);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void save() {
        try (BufferedWriter bw = Files.newBufferedWriter(csvPath)) {
            for (GroceryItem it : items) {
                bw.write(it.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized List<GroceryItem> list() {
        return new ArrayList<>(items);
    }

    public synchronized GroceryItem add(String name, String category, int quantity, double pricePerUnit) {
        int id = 1;
        if (!items.isEmpty()) {
            id = items.get(items.size()-1).getId() + 1;
        }
        GroceryItem it = new GroceryItem(id, name, category, quantity, pricePerUnit);
        items.add(it);
        save();
        return it;
    }

    public synchronized boolean update(int id, String name, String category, int quantity, double pricePerUnit) {
        for (int i=0;i<items.size();i++) {
            if (items.get(i).getId() == id) {
                GroceryItem it = new GroceryItem(id, name, category, quantity, pricePerUnit);
                items.set(i, it);
                save();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean delete(int id) {
        Iterator<GroceryItem> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                save();
                return true;
            }
        }
        return false;
    }
}
