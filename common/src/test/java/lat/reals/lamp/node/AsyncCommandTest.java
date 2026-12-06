package lat.reals.lamp.node;

import lat.reals.lamp.Lamp;
import lat.reals.lamp.annotation.Async;
import lat.reals.lamp.annotation.Command;
import lat.reals.lamp.annotation.Named;
import lat.reals.lamp.command.CommandActor;
import lat.reals.lamp.exception.CommandInvocationException;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AsyncCommandTest {

    private static final String ASYNC_THREAD = "lamp-async-test";

    private final List<String> ran = new CopyOnWriteArrayList<>();
    private final List<Throwable> handled = new CopyOnWriteArrayList<>();
    private ExecutorService executor;
    private CountDownLatch done;
    private Lamp<CommandActor> lamp;

    @BeforeEach
    void setUp() {
        executor = Executors.newSingleThreadExecutor(r -> new Thread(r, ASYNC_THREAD));
        done = new CountDownLatch(1);
        lamp = Lamp.builder()
                .asyncExecutor(executor)
                .exceptionHandler((throwable, context) -> {
                    handled.add(throwable);
                    done.countDown();
                })
                .build();
    }

    @AfterEach
    void tearDown() {
        executor.shutdownNow();
    }

    private void await() throws InterruptedException {
        assertTrue(done.await(5, TimeUnit.SECONDS), "the command never finished");
    }

    @Test
    void asyncBodyRunsOnTheExecutor() throws InterruptedException {
        lamp.register(new Object() {
            @Async
            @Command("lookup <name>")
            void lookup(@Named("name") String name) {
                ran.add(name + "@" + Thread.currentThread().getName());
                done.countDown();
            }
        });

        lamp.dispatch(new TestActor(), "lookup bob");
        await();

        assertEquals(Collections.singletonList("bob@" + ASYNC_THREAD), ran);
        assertTrue(handled.isEmpty());
    }

    @Test
    void commandsWithoutTheAnnotationStayOnTheCallingThread() {
        String caller = Thread.currentThread().getName();
        lamp.register(new Object() {
            @Command("ping")
            void ping() {
                ran.add(Thread.currentThread().getName());
            }
        });

        lamp.dispatch(new TestActor(), "ping");

        // No waiting: it already ran by the time dispatch returned
        assertEquals(Collections.singletonList(caller), ran);
    }

    @Async
    static class AsyncClass {
        private final List<String> ran;
        private final CountDownLatch done;

        AsyncClass(List<String> ran, CountDownLatch done) {
            this.ran = ran;
            this.done = done;
        }

        @Command("fromclass")
        void fromClass() {
            ran.add(Thread.currentThread().getName());
            done.countDown();
        }
    }

    @Test
    void annotationOnTheClassAppliesToItsMethods() throws InterruptedException {
        lamp.register(new AsyncClass(ran, done));

        lamp.dispatch(new TestActor(), "fromclass");
        await();

        assertEquals(Collections.singletonList(ASYNC_THREAD), ran);
    }

    @Test
    void anExceptionInTheBodyReachesTheExceptionHandler() throws InterruptedException {
        lamp.register(new Object() {
            @Async
            @Command("fail")
            void fail() {
                throw new IllegalArgumentException("boom");
            }
        });

        lamp.dispatch(new TestActor(), "fail");
        await();

        // Wrapped the same way as for a synchronous command
        assertEquals(1, handled.size());
        assertInstanceOf(CommandInvocationException.class, handled.get(0));
        assertInstanceOf(IllegalArgumentException.class, ((CommandInvocationException) handled.get(0)).cause());
        // Loggers read getCause(), which used to be null
        assertSame(((CommandInvocationException) handled.get(0)).cause(), handled.get(0).getCause());
    }

    @Test
    void aRejectedTaskReachesTheExceptionHandler() {
        Lamp<CommandActor> refusing = Lamp.builder()
                .asyncExecutor(task -> {
                    throw new RejectedExecutionException("shut down");
                })
                .exceptionHandler((throwable, context) -> handled.add(throwable))
                .build();

        refusing.register(new Object() {
            @Async
            @Command("never")
            void never() {
                ran.add("never");
            }
        });

        refusing.dispatch(new TestActor(), "never");

        assertTrue(ran.isEmpty());
        assertEquals(1, handled.size());
        assertInstanceOf(CommandInvocationException.class, handled.get(0));
        assertInstanceOf(RejectedExecutionException.class, ((CommandInvocationException) handled.get(0)).cause());
    }

    @Test
    void registeringAnAsyncCommandWithoutAnExecutorFails() {
        Lamp<CommandActor> noExecutor = Lamp.builder().build();

        IllegalStateException error = assertThrows(IllegalStateException.class, () ->
                noExecutor.register(new Object() {
                    @Async
                    @Command("orphan")
                    void orphan() {
                    }
                }));
        assertTrue(error.getMessage().contains("asyncExecutor"));
    }

    private final class TestActor implements CommandActor {

        @NotNull @Override public String name() {
            return "test";
        }

        @NotNull @Override public UUID uniqueId() {
            return new UUID(0, 0);
        }

        @Override public void sendRawMessage(@NotNull String message) {
        }

        @Override public void sendRawError(@NotNull String message) {
        }

        @NotNull @Override public Lamp<?> lamp() {
            return lamp;
        }
    }
}
