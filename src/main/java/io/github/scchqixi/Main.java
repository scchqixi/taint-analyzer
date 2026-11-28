package io.github.scchqixi;

// Imports: the classes from JavaParser and Java used below
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.printer.YamlPrinter;
import java.util.HashSet;
import java.util.Set;

public class Main {

    // return the scope and name joined by a dot, or just the name if there is no scope.
    static String fullName(MethodCallExpr call) {
        if (call.getScope().isPresent()) {
            // prepend the scope to the method name
            return call.getScope().get() + "." + call.getNameAsString();
        } else {
            // use the bare name when there is no scope
            return call.getNameAsString();
        }
    }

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

        // parse the text into a tree
        CompilationUnit cu = StaticJavaParser.parse(code);

        // track names of variables that are tainted (untrusted data)
        Set<String> tainted = new HashSet<>();

        // find tainted variables: direct sources first, then spread
        for (VariableDeclarator var : cu.findAll(VariableDeclarator.class)) {

            // skip variables with no initial value
            if (var.getInitializer().isEmpty()) continue;

            // get the value on the right side of the =
            Expression init = var.getInitializer().get();

            // mark the variable as tainted if the value is a known source
            if (init.isMethodCallExpr() && fullName(init.asMethodCallExpr()).equals("request.getParameter")) {
                tainted.add(var.getNameAsString());
                continue;
            }

            // otherwise mark it as tainted if the value uses a tainted variable
            for (NameExpr used : init.findAll(NameExpr.class)) {
                if (tainted.contains(used.getNameAsString())) {
                    tainted.add(var.getNameAsString());
                    break;
                }
            }
        }

        // verify: expect [name, query]
        System.out.println("Tainted variables: " + tainted);

        // check each call's arguments against tainted
        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {
            for (Expression arg : call.getArguments()) {
                // skip the argument if it is not a plain variable name
                if (!arg.isNameExpr()) continue;

                // get the variable's name as a String
                String argName = arg.asNameExpr().getNameAsString();

                // if tainted contains that name, print a warning
                if (tainted.contains(argName)) {
                    System.out.println("Tainted variable '" + argName + "' passed to " + fullName(call));
                }
            }
        }

        // Print the whole tree as YAML
        System.out.println(new YamlPrinter(true).output(cu));

        // print the full name of every method call
        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {
            System.out.println(fullName(call));
        }
    }
}