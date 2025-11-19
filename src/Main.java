import api.GithubClient;

import java.io.*;
import java.net.HttpURLConnection;
import java.util.Scanner;

public class Main {
    static public void main(String[] args) throws IOException {
        Scanner r = new Scanner(System.in);
        while (true)
        {
            System.out.println("Github username (type 'exit' to quit): ");
            String username = r.nextLine();
            if (username.equalsIgnoreCase("exit"))
            {
                System.out.println("Exiting program...");
                break;
            }
            GithubClient client = new GithubClient(username);
            HttpURLConnection connection = client.getConnection();
            client.getActivity(connection);

        }

    }
}
