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
 *                   File: rand/RandService.java (SOAP service implementation)
 *
 * OUTPUT (COMPILATION):
 *   Command : javac -cp <jaxws-jars> -d classes rand\RandService.java
 *   Result  : Exit code 0 - compiled successfully, no errors, no warnings.
 *
 * DESCRIPTION:
 *   Instructor-provided JAX-WS SOAP web service (Example 4-1 from lab guide).
 *   Provides two @WebMethod operations:
 *     next1()      - returns one randomly generated integer
 *     nextN(int n) - returns an array of up to maxRands(=16) random integers
 *   Source code preserved exactly as provided by the instructor.
 */
package rand;

import javax.jws.WebService;
import javax.jws.WebMethod;
import java.util.Random;

@WebService
public class RandService {
    private static final int maxRands = 16;

    @WebMethod
    public int next1() { return new Random().nextInt(); }

    @WebMethod
    public int[ ] nextN(final int n) {
	final int k = (n > maxRands) ? maxRands : Math.abs(n);
	int[ ] rands = new int[k];

	Random r = new Random();
	for (int i = 0; i < k; i++) rands[i] = r.nextInt();
	return rands;
    }
}
