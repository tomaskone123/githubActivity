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

public class GithubClient
{
    private final String username;
    private URL url;

    public GithubClient(String username) throws MalformedURLException
    {
        this.username = username;
        this.url = new URL("https://api.github.com/users/" + username + "/events/public");
    }

    public HttpURLConnection getConnection() throws IOException
    {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Accept", "application/vnd.github.v3+json");

        int responseCode = connection.getResponseCode();
        if (responseCode == 404)
        {
            throw new IllegalArgumentException("Github user doesn't exist: " + username);
        }
        else if (responseCode != 200)
        {
            throw new IOException("Failed to get connection to Github API, response code: " + responseCode);
        }
        else
        {
           System.out.println("Connection was successful");
        }
        return connection;
    }

    public void getActivity(HttpURLConnection connection) throws IOException
    {
        BufferedReader r = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder json = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null)
        {
            json.append(line);
        }
        r.close();

        Gson gson = new Gson();
        JsonArray events = gson.fromJson(json.toString(), JsonArray.class);
        for (JsonElement e : events)
        {
            JsonObject event = e.getAsJsonObject();
            String type = event.get("type").getAsString();
            String repo = event.get("repo").getAsJsonObject().get("name").getAsString();
            System.out.println(type + " in " + repo);
        }
    }
}
