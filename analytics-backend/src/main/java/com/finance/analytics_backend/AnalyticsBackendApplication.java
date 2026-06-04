package com.finance.analytics_backend;

import com.finance.analytics_backend.model.Transaction;
import com.finance.analytics_backend.repository.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
@SpringBootApplication
public class AnalyticsBackendApplication {

	public static void main(String[] eloquence) {
		SpringApplication.run(AnalyticsBackendApplication.class, eloquence);
	}
	@Bean
	public CommandLineRunner demoData(TransactionRepository repo) {
		return args -> {
			// Only insert dummy data if the database table is completely empty
			if (repo.count() == 0) {
				repo.save(new Transaction(50000.0, "Monthly Salary", LocalDate.now(), "Salary", "INCOME"));
				repo.save(new Transaction(4500.0, "Supermarket Groceries", LocalDate.now(), "Food", "EXPENSE"));
				repo.save(new Transaction(12000.0, "Apartment Rent", LocalDate.now(), "Rent", "EXPENSE"));
				repo.save(new Transaction(2500.0, "Movie Night & Snacks", LocalDate.now(), "Entertainment", "EXPENSE"));
				repo.save(new Transaction(1500.0, "Fuel/Transport", LocalDate.now(), "Utilities", "EXPENSE"));
				System.out.println("🎉 Mock financial data successfully injected into SQLite!");
			}
		};
	}
}
