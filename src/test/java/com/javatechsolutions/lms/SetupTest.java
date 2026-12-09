package com.javatechsolutions.lms;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SetupTest {

    @Test
    void addAddition_plus_addNr() {
        double nr = 10;

        double add = nr + 15;

        assertEquals(25, add);
    }
}
