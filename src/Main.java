import api.GithubClient;

import java.io.IOException;
import java.util.Scanner;

public class Main {
	static public void main(String[] args) throws IOException {
		// try-with-resources will ensure the scanner is closed at the end of the bloc
		try (Scanner scanner = new Scanner(System.in)) {
			while (true) {
				System.out.println("Github username (type 'exit' to quit): ");
				String username = scanner.nextLine();
				if (username.equalsIgnoreCase("exit")) {
					System.out.println("Exiting program...");
					break;
				}
				GithubClient client = new GithubClient(username);
				client.getActivity();

			}
		} catch (Exception e) {
			System.out.printf("Error!: %s", e.getMessage());
		}
	}
}
