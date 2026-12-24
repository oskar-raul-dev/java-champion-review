package dev.raul.oskar.learning.java.taskviewer;

import static org.assertj.core.api.Assertions.assertThat;

import dev.raul.oskar.learning.java.taskviewer.ShopTask.Status;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TaskSourceTest {

    @Test
    void theSampleIsAlwaysTheSameAndReportsProgress() throws Exception {
        List<ShopTask> tasks = new ArrayList<>();
        List<Integer> progress = new ArrayList<>();
        TaskSource.sample(5, Duration.ZERO).load((task, done, total) -> {
            tasks.add(task);
            progress.add(done * 100 / total);
        });
        assertThat(tasks).isEqualTo(TaskSource.tasks(5));
        assertThat(progress).containsExactly(20, 40, 60, 80, 100);
    }

    @Test
    void theFilterLooksAtTitleAndStatus() {
        ShopTask task = new ShopTask(1, "Empacar tazas", Status.IN_PROGRESS, 10);
        assertThat(task.matches("TAZAS")).isTrue();
        assertThat(task.matches(" en curso ")).isTrue();
        assertThat(task.matches("")).isTrue();
        assertThat(task.matches("café")).isFalse();
    }
}
