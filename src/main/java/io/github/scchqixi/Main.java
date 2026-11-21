package io.github.scchqixi;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.printer.YamlPrinter;

public class Main {
    public static void main(String[] args) {
        System.out.println("Taint analyzer starting:");

        String code = """
                class Demo {
                    void run() {
                        String name = request.getParameter("name");
                        System.out.println(name);
                    }
                }
                """;

        CompilationUnit cu = StaticJavaParser.parse(code);
        System.out.println(new YamlPrinter(true).output(cu));

        for (MethodCallExpr call : cu.findAll(MethodCallExpr.class)) {
            System.out.println("Method call: " + call.getNameAsString());
        }
    }
}