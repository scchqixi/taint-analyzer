package io.github.scchqixi;

// Imports: the classes from JavaParser and Java used below
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Analyzer {

    // the rules that say what counts as a source or a sink
    private Rules rules;

    // store the rules this analyzer will use
    public Analyzer(Rules rules){
        this.rules = rules;
    }

    // return the scope and name joined by a dot, or just the name if there is no scope.
    private static String fullName(MethodCallExpr call) {
        if (call.getScope().isPresent()) {
            // prepend the scope to the method name
            return call.getScope().get() + "." + call.getNameAsString();
        } else {
            // use the bare name when there is no scope
            return call.getNameAsString();
        }
    }

    // analyze Java source code and return every finding.
    public List<Finding> analyze(String code){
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
            if (init.isMethodCallExpr() && rules.isSource(fullName(init.asMethodCallExpr()))) {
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

        // store findings as objects
        List<Finding> findings = new ArrayList<>();

        // check each call's arguments against tainted
        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {
            for (Expression arg : call.getArguments()) {

                // skip the argument if it is not a plain variable name
                if (!arg.isNameExpr()) continue;

                // get the variable's name as a String
                String argName = arg.asNameExpr().getNameAsString();

                // record a finding if the variable is tainted
                if (tainted.contains(argName) && rules.isSink(fullName(call))) {
                    int line = call.getRange().isPresent() ? call.getRange().get().begin.line : -1;
                    findings.add(new Finding(argName, fullName(call), line));
                }
            }
        }

        // return every finding
        return findings;
    }
}
