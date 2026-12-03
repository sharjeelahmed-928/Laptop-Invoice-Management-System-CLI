package database;

import java.io.File;
import java.io.FileInputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

// Uses Java's built-in HttpClient. No JDBC driver or JSON library is required.
public class Database {
    private static String projectUrl;
    private static String apiKey;
    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20)).build();

    public static void connect() throws Exception {
        Properties properties = new Properties();
        try (FileInputStream file = new FileInputStream(findConfig())) {
            properties.load(file);
        } catch (Exception e) {
            throw new Exception("config.properties not found. Copy config.properties.example and fill it.");
        }
        projectUrl = properties.getProperty("supabase.url", "").trim();
        apiKey = properties.getProperty("supabase.key", "").trim();
        if (projectUrl.isEmpty() || apiKey.isEmpty() || projectUrl.contains("YOUR-") || apiKey.contains("YOUR-")) {
            throw new Exception("Complete supabase.url and supabase.key in config.properties.");
        }
        while (projectUrl.endsWith("/")) projectUrl = projectUrl.substring(0, projectUrl.length()-1);
        // A small request confirms that the REST API can be reached.
        get("app_users", "select=user_id&limit=1");
    }

    // Looks in the working directory first, then next to the compiled "out" folder / jar,
    // so the app also starts when launched from a different directory.
    private static File findConfig() {
        File local = new File("config.properties");
        if (local.exists()) return local;
        try {
            File code = new File(Database.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File dir = code.isDirectory() ? code.getParentFile() : code.getParentFile();
            if (dir != null) {
                File beside = new File(dir, "config.properties");
                if (beside.exists()) return beside;
            }
        } catch (Exception ignored) { }
        return local;
    }

    // Turns PostgREST's JSON error body into a readable message.
    private static String describeError(int status, String body) {
        String message = null;
        try {
            Object parsed = Json.parse(body);
            if (parsed instanceof Map) {
                Object m = ((Map<?, ?>) parsed).get("message");
                if (m != null) message = String.valueOf(m);
            }
        } catch (Exception ignored) { }
        if (message == null) return "Supabase API error (" + status + "): " + body;
        if (message.contains("schema cache"))
            message += " (Run the latest database/schema.sql in the Supabase SQL Editor.)";
        if (status == 401 || status == 403)
            message += " (Check supabase.key in config.properties.)";
        return message;
    }

    private static String request(String method, String path, String body, String prefer) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(projectUrl + "/rest/v1/" + path))
                .timeout(Duration.ofSeconds(30))
                .header("apikey", apiKey)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json");
        if (prefer != null) builder.header("Prefer", prefer);
        if (method.equals("GET")) builder.GET();
        else if (method.equals("POST")) builder.POST(HttpRequest.BodyPublishers.ofString(body == null ? "{}" : body));
        else if (method.equals("PATCH")) builder.method("PATCH", HttpRequest.BodyPublishers.ofString(body == null ? "{}" : body));
        else if (method.equals("DELETE")) builder.DELETE();
        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new Exception(describeError(response.statusCode(), response.body()));
        }
        return response.body();
    }

    public static List<Map<String,Object>> get(String table, String query) throws Exception {
        String result = request("GET", table + (query == null || query.isEmpty() ? "" : "?" + query), null, null);
        return Json.parseRows(result);
    }
    public static List<Map<String,Object>> post(String table, Map<String,Object> values) throws Exception {
        String result = request("POST", table, Json.stringify(values), "return=representation");
        return Json.parseRows(result);
    }
    public static List<Map<String,Object>> upsert(String table, String query, Map<String,Object> values) throws Exception {
        String result = request("POST", table + "?" + query, Json.stringify(values), "resolution=merge-duplicates,return=representation");
        return Json.parseRows(result);
    }
    public static List<Map<String,Object>> patch(String table, String query, Map<String,Object> values) throws Exception {
        String result = request("PATCH", table + "?" + query, Json.stringify(values), "return=representation");
        return Json.parseRows(result);
    }
    public static List<Map<String,Object>> rpc(String function, Map<String,Object> values) throws Exception {
        String result = request("POST", "rpc/" + function, Json.stringify(values), "return=representation");
        return Json.parseRows(result);
    }
    public static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
    public static Map<String,Object> row(Object... pairs) {
        Map<String,Object> result = new LinkedHashMap<>();
        for (int i=0; i<pairs.length; i+=2) result.put((String)pairs[i], pairs[i+1]);
        return result;
    }
    public static String value(Map<String,Object> row, String key) {
        Object value = row.get(key);
        return value == null ? "" : String.valueOf(value);
    }
    public static int intValue(Map<String,Object> row, String key) {
        try { return Integer.parseInt(value(row,key)); } catch (Exception e) { return 0; }
    }
    public static java.math.BigDecimal money(Map<String,Object> row, String key) {
        try { return new java.math.BigDecimal(value(row,key)); } catch (Exception e) { return java.math.BigDecimal.ZERO; }
    }

    // Small JSON reader/writer for the simple objects used by this project.
    private static class Json {
        private final String s; private int pos;
        private Json(String s) { this.s=s; }
        static Object parse(String s) throws Exception { Json j=new Json(s); return j.readValue(); }
        @SuppressWarnings("unchecked")
        static List<Map<String,Object>> parseRows(String s) throws Exception {
            if (s == null || s.trim().isEmpty()) return new ArrayList<>();
            Object data=parse(s); List<Map<String,Object>> rows=new ArrayList<>();
            if (data instanceof List) { for(Object item:(List<?>)data) if(item instanceof Map) rows.add((Map<String,Object>)item); }
            else if (data instanceof Map) rows.add((Map<String,Object>)data);
            else if (data instanceof Number || data instanceof String || data instanceof Boolean) rows.add(row("result",data));
            return rows;
        }
        Object readValue() throws Exception {
            skip(); if(pos>=s.length()) return null; char c=s.charAt(pos);
            if(c=='{') return readObject(); if(c=='[') return readArray(); if(c=='"') return readString();
            if(s.startsWith("true",pos)){pos+=4;return true;} if(s.startsWith("false",pos)){pos+=5;return false;} if(s.startsWith("null",pos)){pos+=4;return null;}
            int start=pos; while(pos<s.length() && ",]} \r\n\t".indexOf(s.charAt(pos))<0) pos++;
            String n=s.substring(start,pos); try { if(n.contains(".")||n.contains("e")||n.contains("E")) return new java.math.BigDecimal(n); return Long.parseLong(n); } catch(Exception e){return n;}
        }
        Map<String,Object> readObject() throws Exception {
            Map<String,Object> map=new LinkedHashMap<>(); pos++; skip(); if(take('}')) return map;
            while(true){skip(); String key=readString(); skip(); expect(':'); map.put(key,readValue()); skip(); if(take('}')) return map; expect(',');}
        }
        List<Object> readArray() throws Exception {
            List<Object> list=new ArrayList<>(); pos++; skip(); if(take(']')) return list;
            while(true){list.add(readValue()); skip(); if(take(']')) return list; expect(',');}
        }
        String readString() throws Exception {
            expect('"'); StringBuilder b=new StringBuilder();
            while(pos<s.length()){char c=s.charAt(pos++); if(c=='"') return b.toString(); if(c=='\\'){if(pos>=s.length())break; char e=s.charAt(pos++); if(e=='n')b.append('\n'); else if(e=='r')b.append('\r'); else if(e=='t')b.append('\t'); else if(e=='b')b.append('\b'); else if(e=='f')b.append('\f'); else if(e=='u'){int code=Integer.parseInt(s.substring(pos,pos+4),16);b.append((char)code);pos+=4;} else b.append(e);} else b.append(c);}
            throw new Exception("Invalid JSON string");
        }
        void skip(){while(pos<s.length() && Character.isWhitespace(s.charAt(pos)))pos++;}
        boolean take(char c){if(pos<s.length()&&s.charAt(pos)==c){pos++;return true;}return false;}
        void expect(char c)throws Exception{skip();if(!take(c))throw new Exception("Invalid JSON: expected "+c);}
        static String stringify(Object value) {
            if(value==null)return "null"; if(value instanceof Number||value instanceof Boolean)return value.toString();
            if(value instanceof Map){StringBuilder b=new StringBuilder("{");boolean first=true;for(Object k:((Map<?,?>)value).keySet()){if(!first)b.append(',');first=false;b.append(quote(String.valueOf(k))).append(':').append(stringify(((Map<?,?>)value).get(k)));}return b.append('}').toString();}
            if(value instanceof List){StringBuilder b=new StringBuilder("[");boolean first=true;for(Object x:(List<?>)value){if(!first)b.append(',');first=false;b.append(stringify(x));}return b.append(']').toString();}
            return quote(String.valueOf(value));
        }
        static String quote(String s){StringBuilder b=new StringBuilder("\"");for(char c:s.toCharArray()){if(c=='"'||c=='\\')b.append('\\').append(c);else if(c=='\n')b.append("\\n");else if(c=='\r')b.append("\\r");else if(c=='\t')b.append("\\t");else if(c<0x20)b.append(String.format("\\u%04x",(int)c));else b.append(c);}return b.append('"').toString();}
    }
}
