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
 *                   File: NegativeInputException.java
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -cp <jaxws-jars> -d classes add\NegativeInputException.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   Custom checked exception thrown by AddService.add() when either input
 *   integer is negative.  The @WebFault annotation instructs JAX-WS to map
 *   this Java exception to a SOAP Fault element automatically.
 */
package add;

import javax.xml.ws.WebFault;

/**
 * Custom SOAP fault exception for AddService.
 * Thrown when one or both integer inputs to add() are negative.
 */
@WebFault(name = "NegativeInputFault", targetNamespace = "http://add/")
public class NegativeInputException extends Exception {

    private static final long serialVersionUID = 1L;

    // faultInfo is required by JAX-WS for proper SOAP fault mapping
    private final String faultInfo;

    public NegativeInputException(String message, String faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    /**
     * Required by JAX-WS - provides the fault detail content.
     */
    public String getFaultInfo() {
        return faultInfo;
    }
}
