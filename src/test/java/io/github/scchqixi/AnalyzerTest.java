package io.github.scchqixi;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AnalyzerTest {

    // a tainted variable passed straight to a sink should be flagged
    @Test
    void flagsTaintedVariablePassedToSink() {
        String code = """
                class Demo {
                    void run() {
                        String name = request.getParameter("name");
                        statement.executeQuery(name);
                    }
                }
                """;

        Analyzer analyzer = new Analyzer(new Rules());
        List<Finding> findings = analyzer.analyze(code);

        assertEquals(1, findings.size());
    }

    // a hardcoded string passed to a sink is not user input, so no finding
    @Test
    void doesNotFlagHardcodedString() {
        String code = """
            class Demo {
                void run() {
                    String name = "hello";
                    statement.executeQuery(name);
                }
            }
            """;

        Analyzer analyzer = new Analyzer(new Rules());
        List<Finding> findings = analyzer.analyze(code);

        assertEquals(0, findings.size());
    }

    // taint should spread to a variable built from a tainted variable
    @Test
    void flagsVariableBuiltFromTaintedVariable() {
        String code = """
            class Demo {
                void run() {
                    String name = request.getParameter("name");
                    String query = "SELECT * FROM users WHERE name = '" + name + "'";
                    statement.executeQuery(query);
                }
            }
            """;

        Analyzer analyzer = new Analyzer(new Rules());
        List<Finding> findings = analyzer.analyze(code);

        assertEquals(1, findings.size());
    }

    // a tainted variable passed to a method that is not a sink is not a vulnerability
    @Test
    void doesNotFlagTaintedVariablePassedToNonSink() {
        String code = """
            class Demo {
                void run() {
                    String name = request.getParameter("name");
                    System.out.println(name);
                }
            }
            """;

        Analyzer analyzer = new Analyzer(new Rules());
        List<Finding> findings = analyzer.analyze(code);

        assertEquals(0, findings.size());
    }

    // a clean variable passed to a sink should not be flagged, even if another variable is tainted
    @Test
    void doesNotFlagUnrelatedCleanVariable() {
        String code = """
            class Demo {
                void run() {
                    String name = request.getParameter("name");
                    String other = "hello";
                    statement.executeQuery(other);
                }
            }
            """;

        Analyzer analyzer = new Analyzer(new Rules());
        List<Finding> findings = analyzer.analyze(code);

        assertEquals(0, findings.size());
    }
}