package de.heiden.jem.models.c64.gui.swing.monitor;

import de.heiden.c64dt.assembler.Disassembler;
import de.heiden.c64dt.gui.swing.JC64TextArea;
import de.heiden.jem.models.c64.components.cpu.CPU6510Debugger;
import org.jspecify.annotations.Nullable;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.io.IOException;
import java.io.StringWriter;

/**
 * GUI for showing the trace of execution.
 */
public class TraceGUI extends JPanel {
    private final JC64TextArea text;

    private final Disassembler disassembler;

    private @Nullable CPU6510Debugger cpu;

    /**
     * Constructor.
     */
    public TraceGUI() {
        setLayout(new BorderLayout());

        text = new JC64TextArea(26, 10, 2, false);

        add(text, BorderLayout.CENTER);

        disassembler = new Disassembler();
    }

    public final void setCpu(@Nullable CPU6510Debugger cpu) {
        this.cpu = cpu;

        stateChanged();
    }

    //
    // Painting.
    //

    /**
     * The state changed, so update text.
     */
    public void stateChanged() {
        // Update text.
        text.clear();
        if (cpu != null) {
            try {
                var currentTrace = cpu.getCurrentTrace();
                var traces = cpu.getTraces();
                for (var i = 9; i >= 0; i--) {
                    currentTrace--;
                    if (currentTrace < 0) {
                        currentTrace = traces.length - 1;
                    }
                    var trace = traces[currentTrace];

                    var output = new StringWriter(20);
                    disassembler.disassemble(trace.toCodeBuffer(), output);

                    text.setText(0, i, output.toString());

                }
            } catch (IOException e) {
                // Ignore.
            }
        }

        repaint();
    }
}
