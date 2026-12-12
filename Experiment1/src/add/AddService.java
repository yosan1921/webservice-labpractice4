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
 *                   File: AddService.java
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -cp <jaxws-jars> -d classes
 *                 add\jaxws\Add.java add\jaxws\AddResponse.java
 *                 add\jaxws\NegativeInputFault.java
 *                 add\NegativeInputException.java add\AddService.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   A JAX-WS SOAP web service that takes two integers, adds them,
 *   and returns the result.  If either integer is negative, a
 *   NegativeInputException (mapped to a SOAP Fault) is thrown.
 *
 * TEST CASES:
 *   add(10, 20)  -> 30
 *   add(5,  7)   -> 12
 *   add(-5, 7)   -> NegativeInputException (SOAP Fault)
 *   add(5, -7)   -> NegativeInputException (SOAP Fault)
 *   add(-3, -8)  -> NegativeInputException (SOAP Fault)
 *   add(0,  5)   -> 5
 */
package add;

import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.soap.SOAPBinding;
import javax.jws.soap.SOAPBinding.Style;

/**
 * SOAP web service: accepts two integers, returns their sum.
 * Throws NegativeInputException if either input is negative.
 *
 * @WebService marks this class as a JAX-WS endpoint.
 * @SOAPBinding(style=RPC) uses RPC/literal binding style.
 */
@WebService(serviceName      = "AddService",
            portName         = "AddServicePort",
            targetNamespace  = "http://add/")
@SOAPBinding(style = Style.RPC)
public class AddService {

    /**
     * Adds two non-negative integers.
     *
     * @param a first integer  (must be >= 0)
     * @param b second integer (must be >= 0)
     * @return  a + b
     * @throws NegativeInputException if a < 0 or b < 0
     */
    @WebMethod(operationName = "add")
    public int add(
            @WebParam(name = "a") int a,
            @WebParam(name = "b") int b)
            throws NegativeInputException {

        if (a < 0 || b < 0) {
            String detail = "Both inputs must be >= 0. Got: a=" + a + ", b=" + b;
            throw new NegativeInputException("Negative input is not allowed.", detail);
        }

        return a + b;
    }
}
