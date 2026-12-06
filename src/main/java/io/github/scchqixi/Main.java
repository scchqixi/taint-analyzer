package io.github.scchqixi;

// Imports: the classes from JavaParser and Java used below
import java.util.List;

public class Main {

    public static void main(String[] args) {
        System.out.println("Taint analyzer starting:");

        // store the sample code to analyze as a string
        String code = """
                class Demo {
                    void run() {
                        String name = request.getParameter("name");
                        String query = "SELECT * FROM users WHERE name = '" + name + "'";
                        if (name != null) {
                            System.out.println(name);
                            statement.executeQuery(query);
                        }
                    }
                }
                """;

        // run the analyzer
        Analyzer analyzer = new Analyzer(new Rules());
        List<Finding> findings = analyzer.analyze(code);

        // print every finding
        for (Finding f : findings) {
            System.out.println(f);
        }
    }
}