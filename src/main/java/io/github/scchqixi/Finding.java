package io.github.scchqixi;

public class Finding {
    private String variable;
    private String sink;
    private int line;

    // set all three fields when a Finding is created
    public Finding(String variable, String sink, int line) {
        this.variable = variable;
        this.sink = sink;
        this.line = line;
    }

    // return the name of the tainted variable
    public String getVariable() {
        return variable;
    }

    // return the name of the sink method
    public String getSink() {
        return sink;
    }

    // return the line number of the sink call
    public int getLine() {
        return line;
    }

    // describe the finding as a readable sentence
    @Override
    public String toString() {
        return "Tainted variable '" + variable + "' passed to " + sink + " (line " + line + ")";
    }
}