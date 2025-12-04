
package main.java.org.td1;

import org.td1.dao.DataRetriever;
import org.td1.model.Product;

import java.time.Instant;

public class Main {
    public static void main(String[] args) {

        DataRetriever dr = new DataRetriever();

        System.out.println("\n=== ALL CATEGORIES ===");
        dr.getAllCategories().forEach(System.out::println);

        System.out.println("\n=== PAGINATION TEST (page 1, size 2) ===");
        dr.getProductList(1, 2).forEach(System.out::println);

        System.out.println("\n=== FILTER : productName contains 'iPhone' ===");
        dr.getProductsByCriteria("iPhone", null, null, null).forEach(System.out::println);

        System.out.println("\n=== FILTER + PAGINATION ===");
        dr.getProductsByCriteria(null, "Informatique", null, null, 1, 1)
          .forEach(System.out::println);
    }
}
