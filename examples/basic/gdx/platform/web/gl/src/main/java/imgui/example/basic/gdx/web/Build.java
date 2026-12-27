package imgui.example.basic.gdx.web;

import com.github.xpenatan.gdx.teavm.backends.shared.config.AssetFileHandle;
import com.github.xpenatan.gdx.teavm.backends.shared.config.builder.TeaBuilder;
import com.github.xpenatan.gdx.teavm.backends.web.config.backend.WebBackend;
import java.io.File;
import java.util.Collection;
import org.teavm.callgraph.CallGraph;
import org.teavm.diagnostics.DefaultProblemTextConsumer;
import org.teavm.diagnostics.Problem;
import org.teavm.diagnostics.ProblemProvider;
import org.teavm.diagnostics.ProblemSeverity;
import org.teavm.vm.TeaVMOptimizationLevel;

public final class Build {
    private Build() {
    }

    public static void main(String[] args) {
        new TeaBuilder(new WebBackend() {
            @Override
            protected void logBuild(ProblemProvider problems, Collection<String> classes, CallGraph graph) {
                // TeaVM emits the original JSBody for jParser's valid {memory, reserve} shorthand.
                // gdx-teavm 1.6.1 otherwise treats these parser warnings as build failures.
                if (!problems.getProblems().isEmpty() && problems.getProblems().stream().allMatch(Build::isLoaderWarning)) {
                    System.err.println("TeaVM used the original jParser WebAssembly memory initializer.");
                    return;
                }
                super.logBuild(problems, classes, graph);
            }
        }
                .setStartJettyAfterBuild(false)
                .setWebAssembly(true))
                .addAssets(new AssetFileHandle("../../../../../assets"))
                .setOptimizationLevel(TeaVMOptimizationLevel.SIMPLE)
                .setMainClass(Launcher.class.getName())
                .setObfuscated(true)
                .build(new File("build/dist"));
    }

    private static boolean isLoaderWarning(Problem problem) {
        if (problem.getSeverity() != ProblemSeverity.WARNING || problem.getLocation() == null) return false;
        var method = problem.getLocation().getMethod();
        if (!method.getClassName().equals("com.github.xpenatan.jparser.loader.JParserLibraryLoader")
                || !method.getName().equals("attach")) return false;
        DefaultProblemTextConsumer message = new DefaultProblemTextConsumer();
        problem.render(message);
        return message.getText().endsWith("SyntaxError: invalid object initializer");
    }
}
