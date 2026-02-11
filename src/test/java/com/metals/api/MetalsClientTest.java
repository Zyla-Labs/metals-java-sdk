package com.metals.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class MetalsClientTest {
    
    private MetalsClient client;
    private static final String TEST_API_KEY = "test_api_key_123";
    
    @BeforeEach
    void setUp() {
        client = new MetalsClient(TEST_API_KEY);
    }
    
    @Test
    void testBuildUriWithDefaultBaseUrl() throws Exception {
        // Test que la URL se construye correctamente sin barras dobles
        Method buildUriMethod = MetalsClient.class.getDeclaredMethod("buildUri", String.class, Map.class);
        buildUriMethod.setAccessible(true);
        
        Map<String, String> params = new HashMap<>();
        params.put("base", "USD");
        params.put("symbols", "GOLD");
        
        URI uri = (URI) buildUriMethod.invoke(client, "/latest", params);
        String uriString = uri.toString();
        
        // Verificar que no hay barras dobles
        assertFalse(uriString.contains("//"), "URL no debe contener barras dobles: " + uriString);
        
        // Verificar formato correcto
        assertTrue(uriString.startsWith("https://metals-api.com/api/latest"), 
                   "URL debe empezar correctamente: " + uriString);
        assertTrue(uriString.contains("access_key=" + TEST_API_KEY), 
                   "URL debe contener el API key: " + uriString);
    }
    
    @Test
    void testBuildUriWithBaseUrlEndingWithSlash() throws Exception {
        // Test con baseUrl que termina con /
        MetalsClient clientWithSlash = new MetalsClient(TEST_API_KEY, "https://metals-api.com/api/", 
                                                         java.time.Duration.ofSeconds(10));
        
        Method buildUriMethod = MetalsClient.class.getDeclaredMethod("buildUri", String.class, Map.class);
        buildUriMethod.setAccessible(true);
        
        URI uri = (URI) buildUriMethod.invoke(clientWithSlash, "/latest", new HashMap<>());
        String uriString = uri.toString();
        
        // Verificar que no hay barras dobles
        assertFalse(uriString.contains("//"), 
                   "URL no debe contener barras dobles incluso si baseUrl termina con /: " + uriString);
        assertTrue(uriString.startsWith("https://metals-api.com/api/latest"), 
                   "URL debe estar correctamente formada: " + uriString);
    }
    
    @Test
    void testBuildUriWithPathWithoutLeadingSlash() throws Exception {
        // Test con path que no empieza con /
        Method buildUriMethod = MetalsClient.class.getDeclaredMethod("buildUri", String.class, Map.class);
        buildUriMethod.setAccessible(true);
        
        URI uri = (URI) buildUriMethod.invoke(client, "latest", new HashMap<>());
        String uriString = uri.toString();
        
        // Verificar que se agregó la barra inicial
        assertTrue(uriString.contains("/latest"), 
                  "URL debe contener /latest: " + uriString);
        assertFalse(uriString.contains("//"), 
                   "URL no debe contener barras dobles: " + uriString);
    }
    
    @Test
    void testBuildUriWithHistoricalPath() throws Exception {
        // Test con path histórico que ya contiene /
        Method buildUriMethod = MetalsClient.class.getDeclaredMethod("buildUri", String.class, Map.class);
        buildUriMethod.setAccessible(true);
        
        URI uri = (URI) buildUriMethod.invoke(client, "/historical/2024-05-15", new HashMap<>());
        String uriString = uri.toString();
        
        assertFalse(uriString.contains("//"), 
                   "URL histórica no debe contener barras dobles: " + uriString);
        assertTrue(uriString.contains("/historical/2024-05-15"), 
                  "URL debe contener el path histórico correcto: " + uriString);
    }
    
    @Test
    void testGetLatestUrl() {
        // Test indirecto: verificar que getLatest no lanza excepción de construcción de URL
        // (aunque puede fallar por API key inválida, no debe fallar por formato de URL)
        assertDoesNotThrow(() -> {
            try {
                client.getLatest("USD", "GOLD");
            } catch (MetalsApiException e) {
                // Esperado si la API key es inválida, pero no debe ser por formato de URL
                // Verificar que el error no es 404 por URL mal formada
                if (e.getStatusCode() != null && e.getStatusCode() == 404) {
                    // Si es 404, podría ser problema de URL
                    String message = e.getMessage();
                    if (message != null && message.contains("//")) {
                        fail("Error 404 causado por URL mal formada con barras dobles: " + message);
                    }
                }
            }
        });
    }
    
    @Test
    void testGetHistoricalUrl() {
        // Test que getHistorical construye URLs correctamente
        assertDoesNotThrow(() -> {
            try {
                client.getHistorical("2024-05-15", "USD", "GOLD");
            } catch (MetalsApiException e) {
                // Verificar que no es 404 por URL mal formada
                if (e.getStatusCode() != null && e.getStatusCode() == 404) {
                    String message = e.getMessage();
                    if (message != null && message.contains("//")) {
                        fail("Error 404 causado por URL mal formada: " + message);
                    }
                }
            }
        });
    }
    
    @Test
    void testUrlEncoding() throws Exception {
        // Test que los parámetros se codifican correctamente
        Method buildUriMethod = MetalsClient.class.getDeclaredMethod("buildUri", String.class, Map.class);
        buildUriMethod.setAccessible(true);
        
        Map<String, String> params = new HashMap<>();
        params.put("symbols", "GOLD,SILVER");
        
        URI uri = (URI) buildUriMethod.invoke(client, "/latest", params);
        String uriString = uri.toString();
        
        // Verificar que los parámetros están codificados
        assertTrue(uriString.contains("symbols="), 
                  "URL debe contener parámetro symbols: " + uriString);
        assertTrue(uriString.contains("access_key="), 
                  "URL debe contener access_key: " + uriString);
    }
    
    @Test
    void testConstructorWithNullApiKey() {
        assertThrows(IllegalArgumentException.class, () -> {
            new MetalsClient(null);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            new MetalsClient("");
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            new MetalsClient("   ");
        });
    }
    
    @Test
    void testConstructorWithCustomBaseUrl() throws Exception {
        String customBaseUrl = "https://custom-api.com/v1";
        MetalsClient customClient = new MetalsClient(TEST_API_KEY, customBaseUrl, 
                                                     java.time.Duration.ofSeconds(5));
        
        Method buildUriMethod = MetalsClient.class.getDeclaredMethod("buildUri", String.class, Map.class);
        buildUriMethod.setAccessible(true);
        
        URI uri = (URI) buildUriMethod.invoke(customClient, "/latest", new HashMap<>());
        String uriString = uri.toString();
        
        assertTrue(uriString.startsWith(customBaseUrl + "/latest"), 
                  "URL debe usar el baseUrl personalizado: " + uriString);
        assertFalse(uriString.contains("//"), 
                   "URL no debe contener barras dobles: " + uriString);
    }
}
