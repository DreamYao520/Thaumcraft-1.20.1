package thaumcraft.api.nodes;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class NodeTypeTest {
    @Test
    void preservesHistoricalNbtOrdinalOrder() {
        assertArrayEquals(
                new NodeType[] {
                    NodeType.NORMAL,
                    NodeType.UNSTABLE,
                    NodeType.DARK,
                    NodeType.TAINTED,
                    NodeType.HUNGRY,
                    NodeType.PURE
                },
                NodeType.values());
    }
}
