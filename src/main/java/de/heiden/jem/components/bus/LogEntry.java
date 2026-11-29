package de.heiden.jem.components.bus;

import static de.heiden.c64dt.bytes.HexUtil.hexByte;
import static de.heiden.c64dt.bytes.HexUtil.hexWord;

/**
 * Represents a single access to the bus.
 *
 * @param read
 *         Read (true) or write (false)?.
 * @param address
 *         Accessed address.
 * @param value
 *         Value read from or written to the accessed address.
 */
public record LogEntry(boolean read, int address, int value) {
    @Override
    public String toString() {
        return "%s %s value %s.".formatted(read ? "Read from " : "Write to ", hexWord(address), hexByte(value));
    }
}
