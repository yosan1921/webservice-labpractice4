/*
 * GROUP NAME: Not specified
 *
 * GROUP MEMBERS NAME AND ID:
 * 1. Oliad Dandena - 1786/15
 * 2. Yabets Tinsae - 1040/15
 * 3. Yosan Gonfa   - 1084/15
 * 4. Abdi Tamene   - 0008/15
 *
 * TITLE OF PROGRAM: Experiment 2 - SOAP Web Service for Addition and Multiplication
 *                   File: CalcClient.java (test client)
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -d classes CalcClient.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   Java test client for the CalcService SOAP web service.
 *   Uses raw HttpURLConnection with handwritten SOAP/XML envelopes.
 *   Tests both add() and multiply() operations for four test pairs.
 *
 * HOW TO RUN:
 *   1. Start Tomcat and confirm calcservice.war is deployed.
 *   2. Compile: javac -d classes CalcClient.java
 *   3. Run:     java  -cp classes CalcClient
 */

import java.io.OutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Test client for CalcService.
 * Calls both add() and multiply() for four test pairs and prints results.
 */
public class CalcClient {

    // Service endpoint (Tomcat context=calcservice, url-pattern=/calc)
    private static final String ENDPOINT =
            "http://localhost:8080/calcservice/calc";

    public static void main(String[] args) throws Exception {

        System.out.println("=========================================");
        System.out.println(" CalcService SOAP Client - Experiment 2  ");
        System.out.println("=========================================");
        System.out.println();
        System.out.printf("%-6s %-6s %-12s %-15s%n",
                "a", "b", "add(a,b)", "multiply(a,b)");
        System.out.println("-----------------------------------------");

        int[][] cases = { {5, 3}, {10, 4}, {7, 2}, {0, 5} };
        for (int[] c : cases) {
            int a = c[0], b = c[1];
            String sum     = callOperation("add",      a, b);
            String product = callOperation("multiply", a, b);
            System.out.printf("%-6d %-6d %-12s %-15s%n", a, b, sum, product);
        }

        System.out.println();
        System.out.println("=========================================");
        System.out.println(" All test cases finished.                ");
        System.out.println("=========================================");
    }

    /**
     * Sends a SOAP request for the given operation name and returns the
     * result integer as a String, or a fault message if the call fails.
     */
    private static String callOperation(String op, int a, int b)
            throws Exception {

        String soapRequest =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
          + "<soapenv:Envelope "
          +   "xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
          +   "xmlns:calc=\"http://calc/\">"
          +   "<soapenv:Body>"
          +     "<calc:" + op + ">"
          +       "<a>" + a + "</a>"
          +       "<b>" + b + "</b>"
          +     "</calc:" + op + ">"
          +   "</soapenv:Body>"
          + "</soapenv:Envelope>";

        HttpURLConnection conn = (HttpURLConnection)
                new URL(ENDPOINT).openConnection();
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

        byte[] buf = new byte[8192];
        int    len = in.read(buf);
        String response = (len > 0) ? new String(buf, 0, len, "UTF-8") : "";
        in.close();

        if (httpCode == 200) {
            int s = response.indexOf("<return>") + 8;
            int e = response.indexOf("</return>", s);
            return (s > 7 && e > s) ? response.substring(s, e) : "[?]";
        } else {
            int s = response.indexOf("<faultstring>") + 13;
            int e = response.indexOf("</faultstring>", s);
            return "FAULT: " + (s > 12 && e > s ? response.substring(s, e) : "?");
        }
    }
}
