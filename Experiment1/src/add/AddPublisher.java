/*
 * GROUP NAME         : [Enter Group Name]
 * GROUP MEMBERS      : [Enter Group Members Names and IDs]
 * TITLE OF PROGRAM   : Experiment 1 – SOAP Web Service for Integer Addition
 * OUTPUT/COMPILATION : Compiled with javac using JAX-WS runtime jars.
 *                      No compilation errors.
 *
 * DESCRIPTION:
 *   Publishes the AddService web service using the lightweight built-in
 *   JAX-WS HTTP server (javax.xml.ws.Endpoint).  This avoids the need
 *   for Tomcat for standalone testing.
 *
 *   Once running, the WSDL is accessible at:
 *     http://localhost:9090/add?wsdl
 */
package add;

import javax.xml.ws.Endpoint;

/**
 * Entry point that publishes the AddService SOAP endpoint.
 * Run this class first, then run AddClient in a separate process.
 */
public class AddPublisher {

    public static void main(String[] args) {

        final String url = "http://localhost:9090/add";

        System.out.println("Publishing AddService at: " + url);
        System.out.println("WSDL available at       : " + url + "?wsdl");
        System.out.println("Press Ctrl+C to stop the service.");

        // Endpoint.publish() starts the service and blocks until the
        // JVM is killed (Ctrl+C).
        Endpoint.publish(url, new AddService());
    }
}
