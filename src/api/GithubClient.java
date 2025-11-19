package api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;


public class GithubClient {
	private static final String API_URL_TEMPLATE = "https://api.github.com/users/%s/events/public"; // URL template for Github url
	private final String username;
	private final URL url; //should this be changeable?
	private HttpURLConnection connection;

	public GithubClient(String username)
			throws MalformedURLException, IOException
	// technically only IOException is needed since MalformedURLException is a subclass of it
	{
		this.username = username;
		this.url = new URL(API_URL_TEMPLATE.formatted(username));
		this.connection = getConnection();
	}

	private HttpURLConnection getConnection() throws IOException {
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestMethod("GET");
		connection.setRequestProperty("Accept", "application/vnd.github.v3+json");

		int responseCode = connection.getResponseCode();
		if (responseCode == 404) {
			throw new IllegalArgumentException("Github user doesn't exist: " + username);
		} else if (responseCode != 200) {
			throw new IOException("Failed to get connection to Github API, response code: " + responseCode);
		} else {
			System.out.println("Connection was successful");
		}
		return connection;
	}

	public void getActivity() throws IOException {
		// makes sure connection is established
		// alternative : public void getActivity(@NotNull HttpURLConnection connection) throws IOException ...
		if (connection == null) {
			try {
				connection = getConnection();
			} catch (IOException e) {
				throw new IOException("Failed to establish connection: " + e.getMessage());
			}
		}

		BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
		StringBuilder stringBuilder = new StringBuilder();
		String line;

		while ((line = bufferedReader.readLine()) != null)
			stringBuilder.append(line);
		bufferedReader.close();

		Gson gson = new Gson();
		JsonArray events = gson.fromJson(stringBuilder.toString(), JsonArray.class);
		for (JsonElement e : events) {
			JsonObject event = e.getAsJsonObject();
			String type = event.get("type").getAsString();
			String repo = event.get("repo").getAsJsonObject().get("name").getAsString();
			System.out.println(type + " in " + repo);
		}
	}
}
