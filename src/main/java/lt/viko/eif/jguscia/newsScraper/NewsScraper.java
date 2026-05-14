package lt.viko.eif.jguscia.newsScraper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
 * Main entry point for the News Scraper Spring Boot application.
 */
@SpringBootApplication
public class NewsScraper {
	/**
	 * Starts the News Scraper application.
	 *
	 * @param args command-line arguments passed to the application
	 */
	public static void main(String[] args) {
		SpringApplication.run(NewsScraper.class, args);
	}
}
