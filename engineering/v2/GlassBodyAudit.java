/** Đọc cây cú pháp Java của hồ sơ lịch sử, không phân giải kiểu hoặc chạy mã đầu vào. */
import com.sun.source.tree.*;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import javax.tools.*;

class GlassBodyAudit {
    record Body(String text, int statements) {}

    record Sample(List<Body> bodies, Map<Body, Set<String>> names) {}

    static Sample parse(String source) throws Exception {
        var file = new SimpleJavaFileObject(URI.create("string:///LiquidGlassView.java"),
                                             JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignoreErrors) { return source; }
        };
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        var compiler = ToolProvider.getSystemJavaCompiler();
        var result = new ArrayList<Body>();
        var names = new HashMap<Body, Set<String>>();
        try (var manager = compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            var task = (JavacTask) compiler.getTask(null, manager, diagnostics,
                    List.of("-proc:none", "--release", "17"), null, List.of(file));
            for (var unit : task.parse()) {
                new TreeScanner<Void, Void>() {
                    @Override public Void visitMethod(MethodTree method, Void unused) {
                        var block = method.getBody();
                        if (block != null && !block.getStatements().isEmpty()) {
                            var body = new Body(block.toString(), block.getStatements().size());
                            names.computeIfAbsent(body, key -> new TreeSet<>()).add(method.getName().toString());
                            result.add(body);
                        }
                        return super.visitMethod(method, unused);
                    }
                }.scan(unit, null);
            }
        }
        if (result.isEmpty() || diagnostics.getDiagnostics().stream()
                .anyMatch(d -> d.getKind() == Diagnostic.Kind.ERROR)) {
            throw new IllegalArgumentException("Không thể kiểm tra cú pháp");
        }
        return new Sample(result, names);
    }

    static String compare(Sample before, Sample after) {
        var common = new HashSet<>(before.bodies());
        common.retainAll(after.bodies());
        long single = common.stream().filter(b -> b.statements() == 1).count();
        String sole = "-";
        if (common.size() == 1) {
            var b = common.iterator().next();
            sole = String.join(",", before.names().get(b)) + "/" +
                   String.join(",", after.names().get(b)) + "/" + b.statements();
        }
        return after.bodies().size() + "\t" + after.names().size() + "\t" + single +
               "\t" + (common.size() - single) + "\t" + sole;
    }

    public static void main(String[] args) throws Exception {
        var sample = parse("class A { void x(){ foo(); } void y(){ a(); b(); } }");
        var changed = parse("class B { void z(){ /* note */ foo( ); } void y(){ a(); c(); } }");
        if (!compare(sample, changed).equals("2\t2\t1\t0\tx/z/1") ||
            !compare(sample, sample).equals("2\t2\t1\t1\t-")) throw new AssertionError();
        var original = parse(Files.readString(Path.of(args[0])));
        for (String arg : args) System.out.println(compare(original, parse(Files.readString(Path.of(arg)))));
    }
}
