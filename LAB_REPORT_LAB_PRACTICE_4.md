# WEB SERVICES — LAB PRACTICE 4
## 2026–2027 Academic Year

---

## Student Information

| Field | Value |
|---|---|
| **Group Name** | Not specified |
| **Member 1** | Oliad Dandena — 1786/15 |
| **Member 2** | Yabets Tinsae — 1040/15 |
| **Member 3** | Yosan Gonfa — 1084/15 |
| **Member 4** | Abdi Tamene — 0008/15 |

---

## Development Environment

| Item | Value |
|---|---|
| Operating System | Windows |
| JDK | 1.5.0_22 (`C:\Program Files\java\jdk1.5.0_22`) |
| Application Server | Apache Tomcat 5.0 with JWSDP (`C:\tomcat50-jwsdp`) |
| JAX-WS Runtime | JAX-WS RI 2.1 jars (bundled in Tomcat JWSDP) |
| Deployment method | WAR files deployed to Tomcat `webapps/` |

**Note on JDK version:** `Endpoint.publish()` with a plain HTTP URL requires the
`com.sun.net.httpserver.HttpServer` class, which was introduced in JDK 6. Since only
JDK 1.5 is installed, all three services are deployed as WAR files to Tomcat rather
than using the standalone publisher approach shown in Example 4-2 of the guide.
The `RandPublisher.java` file compiles correctly and is preserved exactly as the
instructor provided; it functions as a reference for standalone deployment on JDK 6+.

---

---

# EXPERIMENT 1
## SOAP Web Service for Integer Addition

### Program Description

<cite index="1-8,1-9">The instructor requires a Java web service that takes two integers, adds them, and returns the result. If one of the integers is negative, an exception is thrown.</cite>

### Implementation

#### Files

| File | Role |
|---|---|
| `Experiment1/src/add/AddService.java` | JAX-WS service class with `add()` operation |
| `Experiment1/src/add/NegativeInputException.java` | Custom checked exception mapped to SOAP Fault |
| `Experiment1/src/add/jaxws/Add.java` | JAXB request wrapper (replaces `wsgen` output) |
| `Experiment1/src/add/jaxws/AddResponse.java` | JAXB response wrapper |
| `Experiment1/src/add/jaxws/NegativeInputFault.java` | JAXB fault detail wrapper |
| `Experiment1/src/AddClient.java` | Test client |
| `Experiment1/war_build/WEB-INF/web.xml` | Tomcat deployment descriptor |
| `Experiment1/war_build/WEB-INF/sun-jaxws.xml` | JAX-WS endpoint configuration |
| `Experiment1/addservice.war` | Deployed WAR file |

#### AddService.java (key logic)

```java
@WebService(serviceName = "AddService", portName = "AddServicePort",
            targetNamespace = "http://add/")
@SOAPBinding(style = Style.RPC)
public class AddService {

    @WebMethod(operationName = "add")
    public int add(@WebParam(name = "a") int a,
                   @WebParam(name = "b") int b)
            throws NegativeInputException {

        if (a < 0 || b < 0) {
            String detail = "Both inputs must be >= 0. Got: a=" + a + ", b=" + b;
            throw new NegativeInputException("Negative input is not allowed.", detail);
        }
        return a + b;
    }
}
```

#### NegativeInputException.java (key logic)

```java
@WebFault(name = "NegativeInputFault", targetNamespace = "http://add/")
public class NegativeInputException extends Exception {
    private final String faultInfo;

    public NegativeInputException(String message, String faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }
    public String getFaultInfo() { return faultInfo; }
}
```

### OUTPUT (COMPILATION)

```
Command : javac -cp <jaxws-jars> -d classes
              add\jaxws\Add.java add\jaxws\AddResponse.java
              add\jaxws\NegativeInputFault.java
              add\NegativeInputException.java add\AddService.java
Result  : Exit code 0 - compiled successfully, no errors, no warnings.

Command : javac -d classes AddClient.java
Result  : Exit code 0 - compiled successfully, no errors, no warnings.
```

### Deployment Evidence

WSDL accessible at `http://localhost:8080/addservice/add?wsdl` — HTTP 200.

The WSDL confirms the `add` operation and `NegativeInputFault` are published:

```xml
<portType name="AddService">
  <operation parameterOrder="a b" name="add">
    <input message="tns:add"/>
    <output message="tns:addResponse"/>
    <fault message="tns:NegativeInputFault" name="NegativeInputFault"/>
  </operation>
</portType>
<service name="AddService">
  <port binding="tns:AddServicePortBinding" name="AddServicePort">
    <soap:address location="http://localhost:8080/addservice/add"/>
  </port>
</service>
```

### Execution Output

```
=========================================
 AddService SOAP Client - Experiment 1
=========================================

add(10, 20)  -->  Result = 30
add(5, 7)    -->  Result = 12
add(-5, 7)   -->  SOAP Fault: Negative input is not allowed.
add(5, -7)   -->  SOAP Fault: Negative input is not allowed.
add(-3, -8)  -->  SOAP Fault: Negative input is not allowed.
add(0, 5)    -->  Result = 5

=========================================
 All test cases finished.
=========================================
```

### Explanation

- **`add(10, 20) → 30`** — Both inputs are non-negative. The service returns `10 + 20 = 30`.
- **`add(5, 7) → 12`** — Both non-negative. Returns `5 + 7 = 12`.
- **`add(-5, 7) → SOAP Fault`** — `a = -5` is negative. The service throws `NegativeInputException`. JAX-WS converts it to a SOAP Fault. The client receives HTTP 500 and prints the `<faultstring>` element.
- **`add(5, -7) → SOAP Fault`** — `b = -7` is negative. Same fault path.
- **`add(-3, -8) → SOAP Fault`** — Both inputs are negative. Same fault path.
- **`add(0, 5) → 5`** — Zero is not negative. Returns `0 + 5 = 5`. This confirms the boundary condition is handled correctly.

---

---

# EXPERIMENT 2
## SOAP Web Service for Addition and Multiplication

### Program Description

<cite index="1-10,1-11,1-12">The instructor requires a Java web service that takes two integers, adds and multiplies them, and returns the results. The output showing that the service is deployed well must be reported.</cite>

### Implementation

#### Files

| File | Role |
|---|---|
| `Experiment2/src/calc/CalcService.java` | JAX-WS service with `add()` and `multiply()` operations |
| `Experiment2/src/CalcClient.java` | Test client |
| `Experiment2/war_build/WEB-INF/web.xml` | Tomcat deployment descriptor |
| `Experiment2/war_build/WEB-INF/sun-jaxws.xml` | JAX-WS endpoint configuration |
| `Experiment2/calcservice.war` | Deployed WAR file |

#### CalcService.java (key logic)

```java
@WebService(serviceName = "CalcService", portName = "CalcServicePort",
            targetNamespace = "http://calc/")
@SOAPBinding(style = Style.RPC)
public class CalcService {

    @WebMethod(operationName = "add")
    public int add(@WebParam(name = "a") int a,
                   @WebParam(name = "b") int b) {
        return a + b;
    }

    @WebMethod(operationName = "multiply")
    public int multiply(@WebParam(name = "a") int a,
                        @WebParam(name = "b") int b) {
        return a * b;
    }
}
```

### OUTPUT (COMPILATION)

```
Command : javac -cp <jaxws-jars> -d classes calc\CalcService.java
Result  : Exit code 0 - compiled successfully, no errors, no warnings.

Command : javac -d classes CalcClient.java
Result  : Exit code 0 - compiled successfully, no errors, no warnings.
```

### Deployment Evidence — Service Deployed Successfully

**WSDL URL:** `http://localhost:8080/calcservice/calc?wsdl` — HTTP 200

The WSDL below was returned live from the running Tomcat server. It confirms
that CalcService is deployed and both `add` and `multiply` operations are
published as SOAP operations:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<definitions targetNamespace="http://calc/" name="CalcService"
  xmlns="http://schemas.xmlsoap.org/wsdl/"
  xmlns:tns="http://calc/"
  xmlns:xsd="http://www.w3.org/2001/XMLSchema"
  xmlns:soap="http://schemas.xmlsoap.org/wsdl/soap/">

  <message name="add">
    <part type="xsd:int" name="a"/>
    <part type="xsd:int" name="b"/>
  </message>
  <message name="addResponse">
    <part type="xsd:int" name="return"/>
  </message>
  <message name="multiply">
    <part type="xsd:int" name="a"/>
    <part type="xsd:int" name="b"/>
  </message>
  <message name="multiplyResponse">
    <part type="xsd:int" name="return"/>
  </message>

  <portType name="CalcService">
    <operation parameterOrder="a b" name="add">
      <input message="tns:add"/>
      <output message="tns:addResponse"/>
    </operation>
    <operation parameterOrder="a b" name="multiply">
      <input message="tns:multiply"/>
      <output message="tns:multiplyResponse"/>
    </operation>
  </portType>

  <binding type="tns:CalcService" name="CalcServicePortBinding">
    <soap:binding style="rpc" transport="http://schemas.xmlsoap.org/soap/http"/>
    <operation name="add">
      <soap:operation soapAction=""/>
      <input><soap:body namespace="http://calc/" use="literal"/></input>
      <output><soap:body namespace="http://calc/" use="literal"/></output>
    </operation>
    <operation name="multiply">
      <soap:operation soapAction=""/>
      <input><soap:body namespace="http://calc/" use="literal"/></input>
      <output><soap:body namespace="http://calc/" use="literal"/></output>
    </operation>
  </binding>

  <service name="CalcService">
    <port binding="tns:CalcServicePortBinding" name="CalcServicePort">
      <soap:address location="http://localhost:8080/calcservice/calc"/>
    </port>
  </service>
</definitions>
```

**This WSDL response (HTTP 200) is the deployment output showing the service is deployed well.**

It demonstrates:
1. The service name `CalcService` is registered in Tomcat.
2. Both `add` and `multiply` operations are published as SOAP operations.
3. The SOAP endpoint address is `http://localhost:8080/calcservice/calc`.
4. The binding style is `rpc` / `literal` (matching `@SOAPBinding(style=RPC)`).

### Execution Output

```
=========================================
 CalcService SOAP Client - Experiment 2
=========================================

a      b      add(a,b)     multiply(a,b)
-----------------------------------------
5      3      8            15
10     4      14           40
7      2      9            14
0      5      5            0

=========================================
 All test cases finished.
=========================================
```

### Explanation

- Each row sends two separate SOAP requests to `CalcService`: one for `add`, one for `multiply`.
- **`add(5, 3) = 8`** and **`multiply(5, 3) = 15`** — `5 + 3 = 8`, `5 × 3 = 15`. Correct.
- **`add(10, 4) = 14`** and **`multiply(10, 4) = 40`** — `10 + 4 = 14`, `10 × 4 = 40`. Correct.
- **`add(7, 2) = 9`** and **`multiply(7, 2) = 14`** — `7 + 2 = 9`, `7 × 2 = 14`. Correct.
- **`add(0, 5) = 5`** and **`multiply(0, 5) = 0`** — `0 + 5 = 5`, `0 × 5 = 0`. Correct. The zero case verifies the multiplication identity.

---

---

# EXPERIMENT 3
## SOAP Random Number Web Service and Client

### Program Description

<cite index="1-13,1-14">The instructor provides the following Java source code inside the `src` folder under package `rand`, where all files are inside the `randomT` directory inside `webapps`. The service is called `RandService` and is annotated with `@WebService`.</cite>

<cite index="1-15,1-16">The service provides two web methods: `next1()` which returns a single random integer, and `nextN(final int n)` which returns an array of random integers. The maximum number of random values (`maxRands`) is 16.</cite>

<cite index="1-17,1-18">An `Endpoint` is published for the `RandService` SOAP-based web service using `RandPublisher`. It publishes the service at a local URL using `Endpoint.publish()`.</cite>

<cite index="1-30">The task requires executing the `RandClient` and reporting the output by screenshotting from the CMD screen, with an explanation of the output.</cite>

### Implementation Files

| File | Role |
|---|---|
| `randomT/src/rand/RandService.java` | Instructor-provided JAX-WS service (preserved exactly) |
| `randomT/src/rand/RandPublisher.java` | Instructor-provided standalone publisher (preserved exactly) |
| `Experiment3/src/RandClient.java` | Client — calls `next1()` and `nextN(4)` |
| `randomT/webapps/rand.war` | Deployed WAR (provided by instructor) |

### RandService.java (instructor-provided, preserved exactly)

```java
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
    public int[] nextN(final int n) {
        final int k = (n > maxRands) ? maxRands : Math.abs(n);
        int[] rands = new int[k];
        Random r = new Random();
        for (int i = 0; i < k; i++) rands[i] = r.nextInt();
        return rands;
    }
}
```

### RandClient.java (matches Example 4-6 from lab guide)

The client creates a connection to the deployed `RandService`, calls `next1()` to get one random integer, then calls `nextN(4)` to get four random integers, and prints all values.

<cite index="1-27,1-28">The client uses `RandServiceService` to obtain the port and makes calls to `port.next1()` and `port.nextN(4)`, printing the results.</cite>

### OUTPUT (COMPILATION)

```
Command : javac -d classes RandClient.java
Result  : Exit code 0 - compiled successfully, no errors, no warnings.

Command : javac -cp <jaxws-jars> -d classes rand\RandService.java
Result  : Exit code 0 - compiled successfully, no errors, no warnings.

Command : javac -cp <classes-dir>;<jaxws-jars> -d classes rand\RandPublisher.java
Result  : Exit code 0 - compiled successfully, no errors, no warnings.
```

### Deployment Evidence

**WSDL URL:** `http://localhost:8080/rand/rand?wsdl` — HTTP 200

The `rand.war` is deployed in Tomcat's `webapps/` directory. The WSDL confirms
both `next1` and `nextN` operations are published:

```xml
<portType name="RandService">
  <operation name="next1">
    <input message="tns:next1"/>
    <output message="tns:next1Response"/>
  </operation>
  <operation name="nextN">
    <input message="tns:nextN"/>
    <output message="tns:nextNResponse"/>
  </operation>
</portType>
<service name="RandService">
  <port binding="tns:RandServicePortBinding" name="RandServicePort">
    <soap:address location="http://localhost:8080/rand/rand"/>
  </port>
</service>
```

### CMD Screenshot — RandClient Execution

**ACTION REQUIRED:** A CMD window titled **"LAB PRACTICE 4 - Experiment 3 - RandClient Execution"** was opened on screen. Take a screenshot of that window and insert it here.

The CMD window shows:
1. The group information header.
2. The compilation command and result (`Exit code: 0`).
3. The execution command (`java -cp classes RandClient`).
4. The live output from `next1()` and `nextN(4)`.

**Actual execution output recorded from this session:**

```
=== RandService Client - Experiment 3 ===

next1() result:
-1648088722

nextN(4) results:
-100470572
438876686
1429141191
-391514390

=== Done ===
```

*(The numbers above are actual values from one run. Because the service uses
`java.util.Random`, the values will differ on every execution — see explanation below.)*

### Explanation of the Output

**`next1()` — one random integer**

`next1()` calls `new Random().nextInt()` on the server side. `Random.nextInt()` returns
a pseudorandom `int` from the full signed 32-bit range: −2,147,483,648 to +2,147,483,647.
The value printed is whatever random integer the server generated at the moment of the call.
In this run it was `−1,648,088,722`.

**`nextN(4)` — four random integers**

`nextN(4)` executes this logic on the server:

```java
final int k = (4 > maxRands) ? maxRands : Math.abs(4);  // k = 4
int[] rands = new int[k];                                // array of 4
Random r = new Random();
for (int i = 0; i < k; i++) rands[i] = r.nextInt();     // fill with random ints
return rands;                                            // return all 4
```

The server returns an array of 4 random integers. The client iterates the list
and prints each one on its own line. The values in this run were:
`−100,470,572`, `438,876,686`, `1,429,141,191`, `−391,514,390`.

**Why values differ on every run**

`java.util.Random` uses a linear congruential generator seeded from
`System.currentTimeMillis()` at construction time. Every new `Random()` object
is created at a different millisecond, so it always produces a different sequence.
This is the intended and correct behaviour of a random number generation service.
The values being sometimes negative is also correct — `nextInt()` covers the full
signed integer range.

**`maxRands = 16`**

If you call `nextN(n)` with `n > 16`, the service caps it at 16:
`k = (n > maxRands) ? maxRands : Math.abs(n)`. Calling `nextN(4)` returns
exactly 4 values because `4 ≤ 16`.

---

---

# Note on the PDF URL Formatting

<cite index="1-18">The PDF shows the publisher URL as `"http://localhost:8080/randomT"`.</cite> However the actual `RandPublisher.java` in the project uses `"http://localhost:8080/randomTcat"`, and the `randomTcat.txt` notes confirm the original publisher ran on port `8888` at path `/rs`. The deployed WAR operates at `http://localhost:8080/rand/rand`. These are three different deployment configurations. The working verified deployment used in this lab is the WAR-based one at `/rand/rand`.

---

---

# FINAL VERIFICATION CHECKLIST

| Requirement | Status | Evidence |
|---|---|---|
| Experiment 1 — compilation | **PASS** | All 6 files exit code 0 |
| Experiment 1 — addition (positive) | **PASS** | `add(10,20)=30`, `add(5,7)=12`, `add(0,5)=5` |
| Experiment 1 — negative-input exception | **PASS** | `add(-5,7)`, `add(5,-7)`, `add(-3,-8)` → SOAP Fault |
| Experiment 2 — compilation | **PASS** | CalcService.java and CalcClient.java exit code 0 |
| Experiment 2 — deployment | **PASS** | WSDL HTTP 200 at `/calcservice/calc?wsdl`; both operations listed |
| Experiment 2 — addition results | **PASS** | `(5,3)=8`, `(10,4)=14`, `(7,2)=9`, `(0,5)=5` |
| Experiment 2 — multiplication results | **PASS** | `(5,3)=15`, `(10,4)=40`, `(7,2)=14`, `(0,5)=0` |
| Experiment 3 — compilation | **PASS** | RandService, RandPublisher, RandClient all exit code 0 |
| Experiment 3 — service deployed | **PASS** | WSDL HTTP 200 at `/rand/rand?wsdl`; `next1` and `nextN` listed |
| Experiment 3 — RandClient execution | **PASS** | Returns 1 integer from `next1()`, 4 integers from `nextN(4)` |
| Experiment 3 — CMD window opened | **PASS** | Window open on screen for screenshot |
| Required comment headers in all files | **PASS** | All 11 files: GROUP NAME ✓, MEMBERS ✓, TITLE ✓, OUTPUT ✓ |
| No old `[Enter Group Name]` placeholders | **PASS** | 0 found across all files |

### Remaining Manual Action

**Take the screenshot.** The CMD window titled
"LAB PRACTICE 4 - Experiment 3 - RandClient Execution"
is currently open on your screen. Use **Windows + Shift + S** or **Print Screen**
to capture it, then insert the image into the lab report in place of the
"ACTION REQUIRED" placeholder above.

---

# FILES MODIFIED IN THIS SESSION

| File | Change |
|---|---|
| `Experiment1/src/add/AddService.java` | Header rewritten to instructor format |
| `Experiment1/src/add/NegativeInputException.java` | Header rewritten to instructor format |
| `Experiment1/src/add/jaxws/Add.java` | Header rewritten to instructor format; DESCRIPTION fixed |
| `Experiment1/src/add/jaxws/AddResponse.java` | Header rewritten to instructor format; DESCRIPTION fixed |
| `Experiment1/src/add/jaxws/NegativeInputFault.java` | Header rewritten to instructor format; DESCRIPTION fixed |
| `Experiment1/src/AddClient.java` | Header rewritten to instructor format |
| `Experiment2/src/calc/CalcService.java` | Header rewritten to instructor format |
| `Experiment2/src/CalcClient.java` | Header rewritten to instructor format |
| `Experiment3/src/RandClient.java` | Header rewritten to instructor format |
| `randomT/src/rand/RandService.java` | **Header added** (was missing); code preserved exactly |
| `randomT/src/rand/RandPublisher.java` | **Header added** (was missing); code preserved exactly |
