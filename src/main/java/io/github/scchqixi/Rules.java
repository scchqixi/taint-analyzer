package io.github.scchqixi;

import java.util.Set;
import java.util.HashSet;

public class Rules {

    // full names of methods that return untrusted data
    private Set<String> sources;

    // full names of methods that are dangerous to call with untrusted data
    private Set<String> sinks;

    // create both sets and fill them with the starting rules
    public Rules(){
        sources = new HashSet<>();
        sinks = new HashSet<>();

        // register the source
        sources.add("request.getParameter");

        // register the sink
        sinks.add("statement.executeQuery");
    }

    // return true if the method name is a known source;
    public boolean isSource(String name){
        return sources.contains(name);
    }

    // return true if the method name is a known sink;
    public boolean isSink(String name){
        return sinks.contains(name);
    }
}
