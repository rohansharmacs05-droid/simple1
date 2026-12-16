package vvce.simple1;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class AppTest {

    App app = new App();

    @Test
    public void testAddition() {
        assertEquals(15, app.add(10, 5));
    }

    @Test
    public void testSubtraction() {
        assertEquals(5, app.sub(10, 5));
    }
}