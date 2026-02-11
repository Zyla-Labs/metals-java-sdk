package com.metals.api;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Test simple para verificar las URLs generadas.
 * Ejecuta este archivo directamente para ver las URLs que se construyen.
 * 
 * Para ejecutar:
 * javac -cp ".:jackson-databind-2.17.0.jar" SimpleUrlTest.java
 * java -cp ".:jackson-databind-2.17.0.jar" com.metals.api.SimpleUrlTest
 */
public class SimpleUrlTest {
    
    public static void main(String[] args) {
        try {
            String testApiKey = "test_api_key_123";
            MetalsClient client = new MetalsClient(testApiKey);
            
            // Usar reflexión para acceder al método privado buildUri
            Method buildUriMethod = MetalsClient.class.getDeclaredMethod("buildUri", String.class, Map.class);
            buildUriMethod.setAccessible(true);
            
            System.out.println("=== Verificación de URLs generadas ===\n");
            
            // Test 1: getLatest
            Map<String, String> params1 = new HashMap<>();
            params1.put("base", "USD");
            params1.put("symbols", "GOLD,SILVER");
            String url1 = buildUriMethod.invoke(client, "/latest", params1).toString();
            System.out.println("1. getLatest:");
            System.out.println("   URL: " + url1);
            System.out.println("   ¿Tiene barras dobles? " + (url1.contains("//") && !url1.startsWith("https://")));
            System.out.println();
            
            // Test 2: getHistorical
            Map<String, String> params2 = new HashMap<>();
            params2.put("base", "USD");
            params2.put("symbols", "GOLD");
            String url2 = buildUriMethod.invoke(client, "/historical/2024-05-15", params2).toString();
            System.out.println("2. getHistorical:");
            System.out.println("   URL: " + url2);
            System.out.println("   ¿Tiene barras dobles? " + (url2.contains("//") && !url2.startsWith("https://")));
            System.out.println();
            
            // Test 3: Con baseUrl que termina con /
            MetalsClient clientWithSlash = new MetalsClient(testApiKey, "https://metals-api.com/api/", 
                                                             java.time.Duration.ofSeconds(10));
            String url3 = buildUriMethod.invoke(clientWithSlash, "/latest", params1).toString();
            System.out.println("3. getLatest (con baseUrl terminando en /):");
            System.out.println("   URL: " + url3);
            System.out.println("   ¿Tiene barras dobles? " + (url3.contains("//") && !url3.startsWith("https://")));
            System.out.println();
            
            // Test 4: Path sin barra inicial
            String url4 = buildUriMethod.invoke(client, "latest", params1).toString();
            System.out.println("4. Path sin barra inicial:");
            System.out.println("   URL: " + url4);
            System.out.println("   ¿Tiene barras dobles? " + (url4.contains("//") && !url4.startsWith("https://")));
            System.out.println();
            
            // Verificación final
            String[] urls = {url1, url2, url3, url4};
            boolean hasErrors = false;
            for (int i = 0; i < urls.length; i++) {
                String url = urls[i];
                // Verificar barras dobles después del protocolo
                String pathPart = url.contains("://") ? url.substring(url.indexOf("://") + 3) : url;
                if (pathPart.contains("//")) {
                    System.err.println("ERROR: URL " + (i + 1) + " tiene barras dobles: " + url);
                    hasErrors = true;
                }
            }
            
            if (!hasErrors) {
                System.out.println("✓ Todas las URLs están correctamente formadas (sin barras dobles)");
            } else {
                System.err.println("\n✗ Se encontraron URLs con barras dobles");
                System.exit(1);
            }
            
        } catch (Exception e) {
            System.err.println("Error ejecutando test: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
