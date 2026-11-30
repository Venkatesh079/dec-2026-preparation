package tutorial.kafka;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    @Test void parsesMoneyWithoutFloatingPoint() {
        assertEquals(new Order("e1", "c1", 1050), Order.parse("e1|c1|1050"));
    }
    @Test void rejectsPoisonRecordsForRouterDlqClassification() {
        for (String bad : new String[]{"", "e|c", "|c|1", "e||1", "e|c|0", "e|c|-1", "e|c|abc", "e|c|9223372036854775808", "e|c|1|extra"})
            assertThrows(IllegalArgumentException.class, () -> Order.parse(bad), bad);
        assertThrows(IllegalArgumentException.class, () -> Order.parse(null));
    }
}
