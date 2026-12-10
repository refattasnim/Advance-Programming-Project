// ============================================================================
// FILE : Async.java
// ROLE : Runs database work on a separate thread, so the window never freezes.
// KEY POINTS:
//   - One single worker thread = jobs run one after another (safe for the shared connection)
//   - Screen changes are always done back on the screen thread with invokeLater()
// ============================================================================
package travelagency;

// Imports: SwingUtilities = go back to the screen thread, ExecutorService / Executors = ready-made thread pool,
// Consumer = a function that takes one value (the error message).
import javax.swing.SwingUtilities;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

// Async = "asynchronous" = the work happens in the background while the screen stays responsive.
public class Async {
    // A Job is any piece of work that may throw an exception (like a database query).
    // It is written as a lambda, for example:  () -> dao.getCounts()
    public interface Job {
        void run() throws Exception;
    }

    // ONE worker thread for the whole program. Jobs wait in a queue and run one after another,
    // so two database queries never use the shared connection at the same time.
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();

    // ============================================================
    // LOGIC: Background database work (threads)
    //   job       = database work, runs on a separate worker thread, so the window never freezes.
    //   whenDone  = what to show on screen when the job finished (runs on the screen thread via invokeLater).
    //   whenError = what to do with the error message if the job failed.
    //   One single worker thread = jobs run one after another, so the shared connection is safe.
    // ============================================================
    public static void run(Job job, Runnable whenDone, Consumer<String> whenError) {
        // Give the job to the worker thread. This line returns immediately.
        worker.execute(() -> {
            try {
                // Do the real (slow) work here, on the worker thread.
                job.run();
                // Success: go back to the screen thread, because only that thread may change the window.
                SwingUtilities.invokeLater(whenDone);
            } catch (Exception e) {
                // Failure (for example no internet): close the broken connection so a fresh one is opened next time,
                // then show the error message on the screen thread.
                DBConnection.closeConnection();
                SwingUtilities.invokeLater(() -> whenError.accept(e.getMessage()));
            }
        });
    }
}
