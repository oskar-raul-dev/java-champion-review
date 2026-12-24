package dev.raul.oskar.learning.java.interpreter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.raul.oskar.learning.java.interpreter.guest.Arithmetic;
import dev.raul.oskar.learning.java.interpreter.guest.Calls;
import dev.raul.oskar.learning.java.interpreter.guest.Failures;
import dev.raul.oskar.learning.java.interpreter.guest.Lambdas;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 🐉 Hito 1: leer el {@code .class}. */
@Tag("boss")
class Milestone1Test {

    private static ClassFile parse(Class<?> type) {
        return ClassFile.parse(Guests.bytes(Guests.internalName(type)));
    }

    private static ClassFile.Method method(ClassFile file, String name) {
        return file.methods().stream().filter(method -> method.name().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void readsTheClassAndItsMembers() {
        ClassFile file = parse(Calls.class);
        assertThat(file.major()).isEqualTo(65);
        assertThat(file.name()).isEqualTo(Guests.internalName(Calls.class));
        assertThat(file.superName()).isEqualTo("java/lang/Object");
        assertThat(file.interfaces()).isEmpty();
        assertThat(file.fields()).extracting(ClassFile.Field::name).containsExactly("NOTHING", "calls", "seed");
        assertThat(file.fields().get(2).descriptor()).isEqualTo("J");
        assertThat(file.methods()).extracting(ClassFile.Method::name).contains("<init>", "<clinit>", "fibonacci");
    }

    @Test
    void readsTheCodeOfAMethod() {
        ClassFile.Method add = method(parse(Arithmetic.class), "add");
        assertThat(add.descriptor()).isEqualTo("(II)I");
        assertThat(add.code().maxStack()).isEqualTo(2);
        assertThat(add.code().maxLocals()).isEqualTo(2);
        assertThat(add.code().bytes()).containsExactly(0x1a, 0x1b, 0x60, 0xac); // iload_0, iload_1, iadd, ireturn
        assertThat(add.code().handlers()).isEmpty();
    }

    @Test
    void readsTheExceptionTable() {
        ClassFile file = parse(Failures.class);
        assertThat(method(file, "caught").code().handlers()).extracting(ClassFile.Handler::type).containsExactly(
                "java/lang/ArithmeticException", "java/lang/NullPointerException",
                "java/lang/IndexOutOfBoundsException", "java/lang/RuntimeException");
        assertThat(method(file, "steps").code().handlers()).extracting(ClassFile.Handler::type).containsNull(); // finally
    }

    @Test
    void resolvesTheConstantPool() {
        ClassFile calls = parse(Calls.class);
        assertThat(calls.constants()).contains(10_000_000_000L, 0.5,
                new ClassFile.MemberRef(calls.name(), "fibonacci", "(I)I"));
        assertThat(calls.constants().getFirst()).isNull();
        int wide = calls.constants().indexOf(10_000_000_000L);
        assertThat(calls.constants().get(wide + 1)).isNull(); // un long ocupa dos lugares
    }

    @Test
    void readsTheBootstrapMethods() {
        ClassFile file = parse(Lambdas.class);
        assertThat(file.bootstraps()).extracting(bootstrap -> bootstrap.method().member().owner())
                .contains("java/lang/invoke/StringConcatFactory", "java/lang/invoke/LambdaMetafactory");
        assertThat(file.constants()).filteredOn(ClassFile.DynamicRef.class::isInstance).isNotEmpty();
    }

    @Test
    void rejectsWhatIsNotAClass() {
        assertThatThrownBy(() -> ClassFile.parse("no soy una clase".getBytes(java.nio.charset.StandardCharsets.UTF_8)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
