package devtoolsfx.gui;

import one.jpro.jmemorybuddy.JMemoryBuddy;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class InspectorMemoryLeakTest {

    @BeforeAll
    static void initFx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await(30, TimeUnit.SECONDS);
        Platform.setImplicitExit(false);
    }

    @Test
    void baselineStageWithoutInspectorIsCollectable() {
        JMemoryBuddy.memoryTest(checker -> {
            Stage stage = onFx(() -> {
                Stage s = new Stage();
                s.setScene(new Scene(new StackPane(new Button("Hello")), 200, 200));
                s.show();
                return s;
            });
            onFx(stage::close);

            checker.assertCollectable(stage);
        });
    }

    @Test
    void closingBothStagesReleasesEverything() {
        JMemoryBuddy.memoryTest(checker -> {
            Stages stages = openInspector();
            onFx(() -> {
                stages.tool.close();
                stages.app.close();
            });
            checker.assertCollectable(stages.app);
            checker.assertCollectable(stages.tool);
        });
    }

    @Test
    void closingOnlyTheInspectorStageThenAppReleasesEverything() {
        JMemoryBuddy.memoryTest(checker -> {
            Stages stages = openInspector();
            onFx(stages.tool::close);
            onFx(stages.app::close);
            checker.assertCollectable(stages.app);
            checker.assertCollectable(stages.tool);
        });
    }

    @Test
    void inspectorEventSubscriberIsWiredWhileRunning() throws Exception {
        java.lang.reflect.Field subscriberField = ToolPane.class.getDeclaredField("eventBusSubscriber");
        subscriberField.setAccessible(true);

        Stages stages = openInspector();
        ToolPane toolPane = onFx(() -> (ToolPane) stages.tool.getScene().getRoot());
        if (subscriberField.get(toolPane) == null) {
            throw new AssertionError(
                "ToolPane.eventBusSubscriber is null while the inspector is running -- "
                    + "the inspector receives no scene-graph events.");
        }
        onFx(() -> {
            stages.tool.close();
            stages.app.close();
        });
    }

    @Test
    void closingTheAppViaCloseRequestReleasesEverything() {
        JMemoryBuddy.memoryTest(checker -> {
            Stages stages = openInspector();
            onFx(() -> {
                // Simulate the user clicking the X on the app window: GUI.openToolStage
                // hooks WINDOW_CLOSE_REQUEST on the primary stage to also close the tool stage.
                Event.fireEvent(stages.app, new WindowEvent(stages.app, WindowEvent.WINDOW_CLOSE_REQUEST));
                stages.app.close();
            });
            checker.assertCollectable(stages.app);
            checker.assertCollectable(stages.tool);
        });
    }

    private record Stages(Stage app, Stage tool) {}

    private static Stages openInspector() {
        Stage appStage = onFx(() -> {
            Stage s = new Stage();
            s.setScene(new Scene(new StackPane(new Button("Hello")), 400, 300));
            s.setTitle("App");
            s.show();
            GUI.openToolStage(s, dummyApp().getHostServices());
            return s;
        });
        Stage toolStage = onFx(() -> Window.getWindows().stream()
            .filter(w -> w instanceof Stage st && "devtoolsfx".equals(st.getTitle()))
            .map(Stage.class::cast)
            .findFirst()
            .orElseThrow());
        return new Stages(appStage, toolStage);
    }

    private static Application dummyApp() {
        return new Application() {
            @Override
            public void start(Stage primaryStage) {
            }
        };
    }

    private static <T> T onFx(Supplier<T> s) {
        AtomicReference<T> result = new AtomicReference<>();
        onFx(() -> result.set(s.get()));
        return result.get();
    }

    private static void onFx(Runnable r) {
        if (Platform.isFxApplicationThread()) {
            r.run();
            return;
        }
        CountDownLatch latch = new CountDownLatch(1);
        Throwable[] err = new Throwable[1];
        Platform.runLater(() -> {
            try {
                r.run();
            } catch (Throwable t) {
                err[0] = t;
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (err[0] != null) {
            throw new RuntimeException(err[0]);
        }
    }
}
