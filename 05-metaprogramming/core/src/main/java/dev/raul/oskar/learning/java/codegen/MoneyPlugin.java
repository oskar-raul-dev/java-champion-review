package dev.raul.oskar.learning.java.codegen;

import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.Plugin;
import com.sun.source.util.TaskEvent;
import com.sun.source.util.TaskListener;
import com.sun.source.util.TreePath;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import javax.lang.model.type.TypeKind;
import javax.tools.Diagnostic;

/**
 * Un plugin de javac ({@code -Xplugin:Money}) que rechaza {@code new BigDecimal(double)}.
 *
 * <p>Un procesador de anotaciones solo ve declaraciones; un plugin recorre también el cuerpo de los métodos, ya con
 * sus tipos. Es como se engancha Error Prone.
 */
public final class MoneyPlugin implements Plugin {

    /** javac lo crea con {@link java.util.ServiceLoader}. */
    public MoneyPlugin() {
    }

    @Override
    public String getName() {
        return "Money";
    }

    @Override
    public void init(JavacTask task, String... args) {
        Trees trees = Trees.instance(task);
        task.addTaskListener(new TaskListener() {
            @Override
            public void finished(TaskEvent event) {
                if (event.getKind() == TaskEvent.Kind.ANALYZE) { // los tipos ya están resueltos
                    new Scanner(trees).scan(trees.getPath(event.getCompilationUnit(), event.getCompilationUnit()), null);
                }
            }
        });
    }

    private static final class Scanner extends TreePathScanner<Void, Void> {
        private final Trees trees;

        Scanner(Trees trees) {
            this.trees = trees;
        }

        @Override
        public Void visitNewClass(NewClassTree node, Void unused) {
            if (node.getIdentifier() instanceof IdentifierTree id && id.getName().contentEquals("BigDecimal")
                    && trees.getTypeMirror(new TreePath(getCurrentPath(), node.getArguments().get(0)))
                            .getKind() == TypeKind.DOUBLE) {
                trees.printMessage(Diagnostic.Kind.ERROR, "new BigDecimal(double) pierde centavos: usa un String",
                        node, getCurrentPath().getCompilationUnit());
            }
            return super.visitNewClass(node, unused);
        }
    }
}
