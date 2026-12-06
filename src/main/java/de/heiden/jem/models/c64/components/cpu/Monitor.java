package de.heiden.jem.models.c64.components.cpu;

import de.heiden.c64dt.assembler.Opcode;
import de.heiden.c64dt.bytes.HexUtil;
import de.heiden.jem.components.bus.BusDevice;

import static de.heiden.c64dt.bytes.HexUtil.hexByte;
import static de.heiden.c64dt.bytes.HexUtil.hexWord;

/**
 * Monitor.
 */
public class Monitor {
    /**
     * CPU state as string.
     *
     * @param state
     *         CPU state.
     */
    public static String state(CPU6510State state) {
        var result = new StringBuilder(64);
        result.append(".  PC=");
        result.append(hexWord(state.PC));
        result.append(" S=");
        result.append(hexWord(state.getS()));
        result.append(" A=");
        result.append(hexByte(state.A));
        result.append(" X=");
        result.append(hexByte(state.X));
        result.append(" Y=");
        result.append(hexByte(state.Y));
        result.append(" P=");
        result.append(state.N ? "N" : "n");
        result.append(state.V ? "V" : "v");
        result.append("1");
        result.append(state.B ? "B" : "b");
        result.append(state.D ? "D" : "d");
        result.append(state.I ? "I" : "i");
        result.append(state.Z ? "Z" : "z");
        result.append(state.C ? "C" : "c");
        if (state.NMI) {
            result.append(" NMI");
        }
        if (state.IRQ) {
            result.append(" IRQ");
        }

        return result.toString();
    }

    /**
     * Disassemble one line of code.
     *
     * @param addr
     *         Address to disassemble.
     * @param bus
     *         Bus to read opcode and arg from.
     */
    public static String disassemble(int addr, BusDevice bus) {
        // Read opcode with arg.
        var opcode = Opcode.values()[bus.read(addr)];
        var bytes = new int[] { opcode.getOpcode(), 0, 0 };
        for (var i = 1; i <= opcode.getMode().getSize(); i++) {
            bytes[i] = bus.read((addr + i) & 0xFFFF);
        }
        var arg = bytes[1] + (bytes[2] << 8);

        return disassemble(addr, bytes, opcode, arg);
    }

    /**
     * Disassemble one line of code.
     */
    public static String disassemble(int addr, int[] bytes, Opcode opcode, int arg) {
        var result = new StringBuilder(32);
        result.append(".> ");

        // Mem dump.
        result.append(HexUtil.hexWordPlain(addr));
        result.append(' ');
        for (var i = 0; i < opcode.getSize(); i++) {
            result.append(HexUtil.hexBytePlain(bytes[i]));
            result.append(' ');
        }
        for (var i = opcode.getSize(); i < 3; i++) {
            result.append("   ");
        }

        // Disassemble.
        result.append(opcode.toString(addr, arg));

        return result.toString();
    }

    /**
     * Mem dump.
     *
     * @param from
     *         Start address.
     * @param to
     *         End address.
     * @param bus
     *         Bus.
     */
    public static String dump(int from, int to, BusDevice bus) {
        var result = new StringBuilder();

        for (var i = from; i < to; ) {
            result.append("M ");
            result.append(HexUtil.hexWordPlain(i));
            for (var j = 0; j < 16 && i < to; i++, j++) {
                result.append(" ");
                result.append(HexUtil.hexBytePlain(bus.read(i)));
            }
            result.append("\n");
        }

        return result.toString();
    }
}
