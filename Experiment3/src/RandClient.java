/*
 * GROUP NAME: Not specified
 *
 * GROUP MEMBERS NAME AND ID:
 * 1. Oliad Dandena - 1786/15
 * 2. Yabets Tinsae - 1040/15
 * 3. Yosan Gonfa   - 1084/15
 * 4. Abdi Tamene   - 0008/15
 *
 * TITLE OF PROGRAM: Experiment 3 - SOAP Random Number Web Service and Client
 *                   File: RandClient.java
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -d classes RandClient.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   Java client for the RandService SOAP web service.
 *   The RandService is provided by the instructor's rand.war, deployed at:
 *     http://localhost:8080/rand/rand
 *   WSDL: http://localhost:8080/rand/rand?wsdl
 *
 *   RandService exposes two @WebMethod operations:
 *     next1()      - returns one randomly generated integer
 *     nextN(int n) - returns n randomly generated integers (max 16)
 *
 *   This client matches the behaviour of Example 4-6 in the lab guide:
 *     1. Calls next1()   - prints one random integer.
 *     2. Calls nextN(4)  - prints four random integers.
 *
 *   Raw HttpURLConnection is used (no wsimport stubs needed, since
 *   wsimport requires JDK 6+ and only JDK 1.5 is available here).
 *
 *   Deployed service details:
 *     Namespace   : http://endpoint/
 *     Service name: RandService
 *     Port        : RandServicePort
 *     Endpoint    : http://localhost:8080/rand/rand
 *
 * HOW TO RUN:
 *   1. Start Tomcat (C:\tomcat50-jwsdp\bin\startup.bat).
 *   2. Confirm rand.war is deployed (WSDL returns HTTP 200).
 *   3. Compile : javac -d classes RandClient.java
 *   4. Run     : java  -cp classes RandClient
 */

import java.io.OutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Client for the deployed RandService.
 * Replicates Example 4-6 from the lab guide:
 *   - Calls next1(), prints one random integer.
 *   - Calls nextN(4), prints four random integers.
 */
public class RandClient {

    // Endpoint of the deployed rand WAR (Tomcat context=rand, url-pattern=/rand)
    private static final String ENDPOINT = "http://localhost:8080/rand/rand";

    // Namespace used by the deployed service (from its WSDL targetNamespace)
    private static final String NS = "http://endpoint/";

    public static void main(String[] args) throws Exception {

        System.out.println("=== RandService Client - Experiment 3 ===");
        System.out.println();

        // --- Call next1() ---
        String next1Raw = callService("next1", "");
        int s1 = next1Raw.indexOf("<return>") + 8;
        int e1 = next1Raw.indexOf("</return>", s1);
        String next1Value = (s1 > 7 && e1 > s1)
                ? next1Raw.substring(s1, e1) : next1Raw;
        System.out.println("next1() result:");
        System.out.println(next1Value);
        System.out.println();

        // --- Call nextN(4) ---
        System.out.println("nextN(4) results:");
        callNextN(4);

        System.out.println();
        System.out.println("=== Done ===");
    }

    /**
     * Sends a SOAP request for the given operation and returns the full
     * raw response XML string.
     *
     * @param operation   SOAP operation name (e.g. "next1")
     * @param bodyContent XML content to place inside the operation element
     * @return raw SOAP response XML
     */
    private static String callService(String operation, String bodyContent)
            throws Exception {

        String soapRequest =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
          + "<soapenv:Envelope "
          +   "xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
          +   "xmlns:end=\"" + NS + "\">"
          +   "<soapenv:Body>"
          +     "<end:" + operation + ">"
          +       bodyContent
          +     "</end:" + operation + ">"
          +   "</soapenv:Body>"
          + "</soapenv:Envelope>";

        HttpURLConnection conn =
                (HttpURLConnection) new URL(ENDPOINT).openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
        conn.setRequestProperty("SOAPAction", "\"\"");

        OutputStream out = conn.getOutputStream();
        out.write(soapRequest.getBytes("UTF-8"));
        out.flush();
        out.close();

        int httpCode = conn.getResponseCode();
        InputStream in = (httpCode == 200)
                ? conn.getInputStream() : conn.getErrorStream();

        byte[] buf = new byte[16384];
        int    len = in.read(buf);
        in.close();
        return (len > 0) ? new String(buf, 0, len, "UTF-8") : "";
    }

    /**
     * Calls nextN(n), parses all <return>...</return> values from the
     * response XML, and prints each one on its own line.
     *
     * @param n number of random integers to request (must be <= 16)
     */
    private static void callNextN(int n) throws Exception {

        String response = callService("nextN", "<arg0>" + n + "</arg0>");

        int pos = 0, count = 0;
        while (true) {
            int s = response.indexOf("<return>", pos);
            if (s < 0) break;
            s += 8;
            int e = response.indexOf("</return>", s);
            if (e < 0) break;
            System.out.println(response.substring(s, e));
            count++;
            pos = e + 9;
        }

        if (count == 0) {
            System.out.println("[raw response] " + response);
        }
    }
}
