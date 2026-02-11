package com.metals.api;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Test simple para debuggear y verificar las URLs generadas.
 * Ejecuta este test para ver las URLs que se construyen.
 */
public class UrlDebugTest {
    
    private static final String TEST_API_KEY = "test_api_key_123";
    
    @Test
    void debugAllUrls() throws Exception {
        MetalsClient client = new MetalsClient(TEST_API_KEY);
        Method buildUriMethod = MetalsClient.class.getDeclaredMethod("buildUri", String.class, Map.class);
        buildUriMethod.setAccessible(true);
        
        System.out.println("=== URLs generadas por MetalsClient ===\n");
        
        // Test 1: getLatest
        Map<String, String> params1 = new HashMap<>();
        params1.put("base", "USD");
        params1.put("symbols", "GOLD,SILVER");
        String url1 = buildUriMethod.invoke(client, "/latest", params1).toString();
        System.out.println("1. getLatest:");
        System.out.println("   " + url1);
        System.out.println("   ¿Tiene barras dobles? " + url1.contains("//"));
        System.out.println();
        
        // Test 2: getHistorical
        Map<String, String> params2 = new HashMap<>();
        params2.put("base", "USD");
        params2.put("symbols", "GOLD");
        String url2 = buildUriMethod.invoke(client, "/historical/2024-05-15", params2).toString();
        System.out.println("2. getHistorical:");
        System.out.println("   " + url2);
        System.out.println("   ¿Tiene barras dobles? " + url2.contains("//"));
        System.out.println();
        
        // Test 3: getTimeSeries
        Map<String, String> params3 = new HashMap<>();
        params3.put("start_date", "2024-01-01");
        params3.put("end_date", "2024-01-31");
        params3.put("base", "USD");
        params3.put("symbols", "GOLD");
        String url3 = buildUriMethod.invoke(client, "/timeseries", params3).toString();
        System.out.println("3. getTimeSeries:");
        System.out.println("   " + url3);
        System.out.println("   ¿Tiene barras dobles? " + url3.contains("//"));
        System.out.println();
        
        // Test 4: getSymbols (sin parámetros adicionales)
        String url4 = buildUriMethod.invoke(client, "/symbols", new HashMap<>()).toString();
        System.out.println("4. getSymbols:");
        System.out.println("   " + url4);
        System.out.println("   ¿Tiene barras dobles? " + url4.contains("//"));
        System.out.println();
        
        // Test 5: Con baseUrl que termina con /
        MetalsClient clientWithSlash = new MetalsClient(TEST_API_KEY, "https://metals-api.com/api/", 
                                                         java.time.Duration.ofSeconds(10));
        String url5 = buildUriMethod.invoke(clientWithSlash, "/latest", params1).toString();
        System.out.println("5. getLatest (con baseUrl terminando en /):");
        System.out.println("   " + url5);
        System.out.println("   ¿Tiene barras dobles? " + url5.contains("//"));
        System.out.println();
        
        // Test 6: Path sin barra inicial
        String url6 = buildUriMethod.invoke(client, "latest", params1).toString();
        System.out.println("6. Path sin barra inicial:");
        System.out.println("   " + url6);
        System.out.println("   ¿Tiene barras dobles? " + url6.contains("//"));
        System.out.println();
        
        System.out.println("=== Fin de URLs ===\n");
        
        // Verificar que ninguna URL tiene barras dobles después del protocolo
        String[] urls = {url1, url2, url3, url4, url5, url6};
        for (int i = 0; i < urls.length; i++) {
            String url = urls[i];
            // Remover el protocolo para verificar barras dobles en el path
            String pathPart = url.contains("://") ? url.substring(url.indexOf("://") + 3) : url;
            if (pathPart.contains("//")) {
                System.err.println("ERROR: URL " + (i + 1) + " tiene barras dobles: " + url);
                throw new AssertionError("URL " + (i + 1) + " tiene barras dobles: " + url);
            }
        }
        
        System.out.println("✓ Todas las URLs están correctamente formadas (sin barras dobles)");
    }
}
