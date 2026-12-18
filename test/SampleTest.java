import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

// [Concept] Simplest JUnit 5 test: checks that 2 + 3 equals 5 (to confirm JUnit is set up correctly)
public class SampleTest {

    // [Concept] @Test: marks a test case. JUnit finds it and runs it automatically (method must be void).
    @Test
     void sampleTest(){
        Assertions.assertEquals(5,2+3);
     }
}
