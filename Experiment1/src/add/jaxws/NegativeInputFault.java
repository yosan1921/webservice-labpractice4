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
 *                   File: add/jaxws/NegativeInputFault.java (SOAP fault wrapper)
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -cp <jaxws-jars> -d classes add\jaxws\NegativeInputFault.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   JAX-WS/JAXB fault detail wrapper corresponding to NegativeInputException.
 *   The class name "NegativeInputFault" matches the @WebFault(name=...)
 *   annotation in NegativeInputException.java. The JAX-WS runtime looks for
 *   this class in the add.jaxws package when building its runtime model.
 */
package add.jaxws;

import javax.xml.bind.annotation.AccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * SOAP fault detail wrapper for NegativeInputException.
 */
@XmlRootElement(name = "NegativeInputFault", namespace = "http://add/")
@XmlAccessorType(AccessType.FIELD)
@XmlType(name = "NegativeInputFault", namespace = "http://add/")
public class NegativeInputFault {

    @XmlElement(name = "message", namespace = "")
    private String message;

    public String getMessage() { return this.message; }
    public void setMessage(String message) { this.message = message; }
}
