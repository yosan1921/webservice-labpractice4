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
 *                   File: rand/RandPublisher.java (service publisher)
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -cp <jaxws-jars>;<classes-dir> -d classes rand\RandPublisher.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   Instructor-provided publisher class (Example 4-2 from lab guide).
 *   Publishes RandService using javax.xml.ws.Endpoint (standalone HTTP server).
 *   NOTE: Endpoint.publish() with a plain HTTP URL requires JDK 6+.
 *   On this machine (JDK 1.5) the service is deployed via Tomcat WAR instead,
 *   making RandPublisher a reference/compile target only in this environment.
 *   Source code preserved exactly as provided by the instructor.
 */
package rand;
import javax.xml.ws.Endpoint;
public class RandPublisher {
 public static void main(String[ ] args) {
 final String url = "http://localhost:8080/randomTcat"; 
 System.out.println("Publishing RandService at endpoint " + url);
 Endpoint.publish(url, new RandService()); 
 }
}
