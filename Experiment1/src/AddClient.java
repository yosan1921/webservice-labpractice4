/*
 * GROUP NAME: Not specified
 *
 * GROUP MEMBERS NAME AND ID:
 * 1. Oliad Dandena - 1786/15
 * 2. Yabets Tinsae - 1040/15
 * 3. Yosan Gonfa   - 1084/15
 * 4. Abdi Tamene   - 0008/15
 *
 * TITLE OF PROGRAM: Experiment 1 - SOAP Web Service for Integer Addition
 *                   File: AddClient.java (test client)
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -d classes AddClient.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   Java test client for the AddService SOAP web service.
 *   Uses raw HttpURLConnection with handwritten SOAP/XML envelopes.
 *   No wsimport-generated stubs are required.
 *
 *   Tests all six required cases from the lab guideline:
 *     add(10, 20)  -> Result = 30
 *     add(5,  7)   -> Result = 12
 *     add(-5, 7)   -> SOAP Fault: Negative input is not allowed.
 *     add(5, -7)   -> SOAP Fault: Negative input is not allowed.
 *     add(-3, -8)  -> SOAP Fault: Negative input is not allowed.
 *     add(0,  5)   -> Result = 5
 *
 * HOW TO RUN:
 *   1. Start Tomcat and confirm AddService WAR is deployed.
 *   2. Compile: javac -d classes AddClient.java
 *   3. Run:     java  -cp classes AddClient
 */

import java.io.OutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Test client for AddService. Sends SOAP requests manually over HTTP
 * and prints the result or SOAP fault string for each test case.
 */
public class AddClient {

    // Service endpoint (Tomcat context=addservice, url-pattern=/add)
    private static final String ENDPOINT =
            "http://localhost:8080/addservice/add";

    public static void main(String[] args) throws Exception {

        System.out.println("=========================================");
        System.out.println(" AddService SOAP Client - Experiment 1   ");
        System.out.println("=========================================");
        System.out.println();

        callAdd(10,  20);   // expected: Result = 30
        callAdd( 5,   7);   // expected: Result = 12
        callAdd(-5,   7);   // expected: SOAP Fault
        callAdd( 5,  -7);   // expected: SOAP Fault
        callAdd(-3,  -8);   // expected: SOAP Fault
        callAdd( 0,   5);   // expected: Result = 5

        System.out.println();
        System.out.println("=========================================");
        System.out.println(" All test cases finished.                ");
        System.out.println("=========================================");
    }

    /**
     * Builds a SOAP envelope for add(a,b), posts it to AddService, and
     * prints the returned sum or the SOAP fault string.
     */
    private static void callAdd(int a, int b) throws Exception {

        // RPC/literal SOAP envelope - matches the AddService WSDL binding
        String soapRequest =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
          + "<soapenv:Envelope "
          +   "xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" "
          +   "xmlns:add=\"http://add/\">"
          +   "<soapenv:Body>"
          +     "<add:add>"
          +       "<a>" + a + "</a>"
          +       "<b>" + b + "</b>"
          +     "</add:add>"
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

        // HTTP 500 is returned for SOAP Faults; use error stream in that case
        int httpCode = conn.getResponseCode();
        InputStream in = (httpCode == 200)
                ? conn.getInputStream() : conn.getErrorStream();

        byte[] buf = new byte[8192];
        int    len = in.read(buf);
        String response = (len > 0) ? new String(buf, 0, len, "UTF-8") : "";
        in.close();

        System.out.print("add(" + a + ", " + b + ")  -->  ");

        if (httpCode == 200) {
            int s = response.indexOf("<return>") + 8;
            int e = response.indexOf("</return>", s);
            System.out.println(s > 7 && e > s
                    ? "Result = " + response.substring(s, e)
                    : "[raw] " + response);
        } else {
            int s = response.indexOf("<faultstring>") + 13;
            int e = response.indexOf("</faultstring>", s);
            System.out.println("SOAP Fault: "
                    + (s > 12 && e > s ? response.substring(s, e) : response));
        }
    }
}
