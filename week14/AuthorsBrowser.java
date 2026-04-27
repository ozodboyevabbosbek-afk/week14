package com.example.week14;


import java.sql.*;
import java.util.Scanner;

public class AuthorsBrowser {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);


        System.out.println("All authors:");
        String selectAllSql = "SELECT * FROM Authors";

        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(selectAllSql)) {

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("AuthorID") + " — " +
                        rs.getString("FirstName") + " " + rs.getString("LastName"));
            }


            System.out.print("\nEnter last-name prefix to search: ");
            String prefix = scanner.nextLine();

            String searchSql = "SELECT * FROM Authors WHERE LastName LIKE ?";

            try (PreparedStatement pstmt = conn.prepareStatement(searchSql)) {

                pstmt.setString(1, prefix + "%");

                try (ResultSet searchRs = pstmt.executeQuery()) {
                    boolean found = false;
                    while (searchRs.next()) {
                        found = true;
                        System.out.println("ID: " + searchRs.getInt("AuthorID") + " — " +
                                searchRs.getString("FirstName") + " " + searchRs.getString("LastName"));
                    }

                    if (!found) {
                        System.out.println("No results found.");
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("Database error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}