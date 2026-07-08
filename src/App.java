import java.io.BufferedReader; 
import java.io.InputStreamReader; 

import java.net.HttpURLConnection; 
import java.net.URL; 

import java.sql.Connection; 
import java.sql.DriverManager; 

import java.sql.PreparedStatement; 

import org.json.JSONArray; 
import org.json.JSONObject; 

public class App {
    static final String API_KEY = "b151466d607bb8ee9ac1669eadec60d8";

    public static void main(String[] args) { 
        String city = "Theni"; 

        try {
            String apiurl = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY
                    + "&units=metric";
            URL url = new URL(apiurl); 
            HttpURLConnection C = (HttpURLConnection) url.openConnection(); 
                                                                            
            C.setRequestMethod("GET"); 
            BufferedReader r = new BufferedReader(new InputStreamReader(C.getInputStream())); 
                                                                                              
            StringBuilder response = new StringBuilder(); 
            String l;
            while ((l = r.readLine()) != null) {
                response.append(l);
            } 
            r.close(); 
            JSONObject json = new JSONObject(response.toString()); 
            JSONObject main = json.getJSONObject("main"); 
            JSONArray weatherArray = json.getJSONArray("weather"); 

            double temp = main.getDouble("temp"); 
            int humidity = main.getInt("humidity"); 
            String condition = weatherArray.getJSONObject(0).getString("main"); 
                                                                                
            System.out.println("City:" + city); 
            System.out.println("Temperature:" + temp); 
            System.out.println("Humidity:" + humidity); 
            System.out.println("Weather Condition:" + condition); 

            saveToDatabase(city, temp, humidity, condition); 
        } catch (Exception e) {
            e.printStackTrace(); 
        }
    }

    public static void saveToDatabase(String city, double temp, int humidity, String condition) { 

        String url = "jdbc:mysql://localhost:3306/weatherdb";
        String username = "root";
        String password = "azarudeen@31";
        String sql = "INSERT INTO weather_forecast(city, temperature, humidity, weathercondition) VALUES(?,?,?,?)"; 
                                                                                                                     
                                                                                                                     
                                                                                                                     

        try {
            Connection c = DriverManager.getConnection(url, username, password);
            PreparedStatement s = c.prepareStatement(sql);

            s.setString(1, city);
            s.setDouble(2, temp);
            s.setInt(3, humidity);
            s.setString(4, condition);

            s.executeUpdate();
            System.out.println("Data saved successfully");
            c.close();
        }

        catch (Exception e) {
            e.printStackTrace();
        }
    }
}