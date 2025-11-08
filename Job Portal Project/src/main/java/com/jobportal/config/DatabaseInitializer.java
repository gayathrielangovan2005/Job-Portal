package com.jobportal.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        // Check if users table exists
        String checkTableSql = "SELECT COUNT(*) FROM information_schema.tables " +
                              "WHERE table_schema = DATABASE() AND table_name = 'users'";
        
        Integer tableCount = jdbcTemplate.queryForObject(checkTableSql, Integer.class);
        
        if (tableCount == null || tableCount == 0) {
            // Create users table if it doesn't exist
            String createTableSql = """
                CREATE TABLE users (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    email VARCHAR(255) NOT NULL UNIQUE,
                    password VARCHAR(255) NOT NULL,
                    role VARCHAR(50) NOT NULL DEFAULT 'JOBSEEKER',
                    first_name VARCHAR(255) NOT NULL,
                    last_name VARCHAR(255) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    INDEX idx_email (email)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                """;
            
            jdbcTemplate.execute(createTableSql);
            System.out.println("Users table created successfully!");
        } else {
            // Table exists - check and fix structure
            try {
                // Check if 'name' column exists
                String checkColumnSql = "SELECT COUNT(*) FROM information_schema.columns " +
                                      "WHERE table_schema = DATABASE() " +
                                      "AND table_name = 'users' " +
                                      "AND column_name = 'name'";
                
                Integer columnCount = jdbcTemplate.queryForObject(checkColumnSql, Integer.class);
                
                if (columnCount != null && columnCount > 0) {
                    // Remove the 'name' column
                    jdbcTemplate.execute("ALTER TABLE users DROP COLUMN name");
                    System.out.println("Removed 'name' column from users table");
                }
                
                // Ensure all required columns have correct structure
                jdbcTemplate.execute("""
                    ALTER TABLE users 
                    MODIFY COLUMN first_name VARCHAR(255) NOT NULL,
                    MODIFY COLUMN last_name VARCHAR(255) NOT NULL,
                    MODIFY COLUMN email VARCHAR(255) NOT NULL,
                    MODIFY COLUMN password VARCHAR(255) NOT NULL,
                    MODIFY COLUMN role VARCHAR(50) NOT NULL DEFAULT 'JOBSEEKER'
                    """);
                
                System.out.println("Users table structure verified and fixed!");
            } catch (Exception e) {
                System.err.println("Error fixing users table: " + e.getMessage());
                // Don't fail startup if table fix fails
            }
        }
    }
}
