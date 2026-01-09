package utils.reporting;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.path.json.JsonPath;
import utils.common.ConfigManager;
import java.util.ArrayList;
import java.util.List;

public class GoogleSheet {
    private static final String GOOGLE_SHEETS_API_BASE = "https://sheets.googleapis.com/v4/spreadsheets";
    private static final String SPREADSHEET_ID = "1KkDupKaiRCEFklIy8EJ0YdFiyMJuvUIZmEejl4sW-2g";

    public static void writeDataToSheet(List<List<Object>> data, String sheetName) {
        try {
            String apiKey = ConfigManager.getInstance().getProperty("google.sheets.api.key");
            if (apiKey == null || apiKey.isEmpty()) {
                System.err.println("Google Sheets API key not configured");
                return;
            }

            clearSheetData(sheetName, apiKey);
            writeSheetData(data, sheetName, apiKey);
            System.out.println("Data written to Google Sheet successfully");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to write data to Google Sheet: " + e.getMessage());
        }
    }

    private static void clearSheetData(String sheetName, String apiKey) {
        String range = sheetName + "!A1:F";
        
        RestAssured.given()
                .queryParam("key", apiKey)
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .post(GOOGLE_SHEETS_API_BASE + "/" + SPREADSHEET_ID + "/values/" + range + ":clear")
                .then()
                .statusCode(200);
    }

    private static void writeSheetData(List<List<Object>> data, String sheetName, String apiKey) {
        String range = sheetName + "!A1";
        String requestBody = createUpdateRequestBody(data);
        
        RestAssured.given()
                .queryParam("key", apiKey)
                .queryParam("valueInputOption", "RAW")
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .put(GOOGLE_SHEETS_API_BASE + "/" + SPREADSHEET_ID + "/values/" + range)
                .then()
                .statusCode(200);
    }

    private static String createUpdateRequestBody(List<List<Object>> data) {
        StringBuilder json = new StringBuilder();
        json.append("{\"values\":[");
        
        for (int i = 0; i < data.size(); i++) {
            List<Object> row = data.get(i);
            json.append("[");
            for (int j = 0; j < row.size(); j++) {
                Object cell = row.get(j);
                if (cell instanceof String) {
                    json.append("\"").append(cell.toString().replace("\"", "\\\"")).append("\"");
                } else {
                    json.append(cell);
                }
                if (j < row.size() - 1) json.append(",");
            }
            json.append("]");
            if (i < data.size() - 1) json.append(",");
        }
        
        json.append("]}");
        return json.toString();
    }

    public static List<List<Object>> readDataFromSheet(String sheetName) {
        try {
            String apiKey = ConfigManager.getInstance().getProperty("google.sheets.api.key");
            if (apiKey == null || apiKey.isEmpty()) {
                System.err.println("Google Sheets API key not configured");
                return null;
            }

            String range = sheetName + "!A1:F";
            
            Response response = RestAssured.given()
                    .queryParam("key", apiKey)
                    .when()
                    .get(GOOGLE_SHEETS_API_BASE + "/" + SPREADSHEET_ID + "/values/" + range)
                    .then()
                    .statusCode(200)
                    .extract().response();
            
            JsonPath jsonPath = response.jsonPath();
            List<List<Object>> values = jsonPath.getList("values");
            
            return values != null ? values : new ArrayList<>();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to read data from Google Sheet: " + e.getMessage());
            return null;
        }
    }
}
