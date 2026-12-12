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
 *                   File: CalcService.java
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -cp <jaxws-jars> -d classes calc\CalcService.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   A JAX-WS SOAP web service that takes two integers and exposes two
 *   operations: add (returns a+b) and multiply (returns a*b).
 *   Deployed as calcservice.war to Tomcat at:
 *     http://localhost:8080/calcservice/calc
 *   WSDL accessible at:
 *     http://localhost:8080/calcservice/calc?wsdl
 *
 * TEST CASES:
 *   add(5, 3)       ->  8    multiply(5, 3)  -> 15
 *   add(10, 4)      -> 14    multiply(10, 4) -> 40
 *   add(7, 2)       ->  9    multiply(7, 2)  -> 14
 *   add(0, 5)       ->  5    multiply(0, 5)  ->  0
 */
package calc;

import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.soap.SOAPBinding;
import javax.jws.soap.SOAPBinding.Style;

/**
 * SOAP web service with two operations: add and multiply.
 *
 * @WebService marks this class as a JAX-WS endpoint.
 * @SOAPBinding(style=RPC) uses RPC/literal binding style.
 */
@WebService(serviceName     = "CalcService",
            portName        = "CalcServicePort",
            targetNamespace = "http://calc/")
@SOAPBinding(style = Style.RPC)
public class CalcService {

    /**
     * Returns the sum of two integers.
     *
     * @param a first integer
     * @param b second integer
     * @return  a + b
     */
    @WebMethod(operationName = "add")
    public int add(
            @WebParam(name = "a") int a,
            @WebParam(name = "b") int b) {
        return a + b;
    }

    /**
     * Returns the product of two integers.
     *
     * @param a first integer
     * @param b second integer
     * @return  a * b
     */
    @WebMethod(operationName = "multiply")
    public int multiply(
            @WebParam(name = "a") int a,
            @WebParam(name = "b") int b) {
        return a * b;
    }
}
