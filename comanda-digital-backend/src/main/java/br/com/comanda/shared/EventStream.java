package br.com.comanda.shared;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.concurrent.*;

final class EventStream implements WriteListener, AsyncListener {
    private static final byte[] HEARTBEAT="event: heartbeat\ndata: {}\n\n".getBytes(StandardCharsets.UTF_8);
    private final ScheduledExecutorService clock;
    private final Executor writers;
    private final ArrayBlockingQueue<byte[]> queue;
    private final Clock time;
    private final Instant expiry;
    private final Runnable unregister;
    private AsyncContext context;
    private ServletOutputStream output;
    private ScheduledFuture<?> heartbeat, deadline, stalled;
    private boolean closed, ready, writing;

    EventStream(ScheduledExecutorService clock, Executor writers, int frames, Clock time, Instant expiry, Runnable unregister) {
        this.clock=clock;
        this.writers=writers;
        queue=new ArrayBlockingQueue<>(frames);
        this.time=time;
        this.expiry=expiry;
        this.unregister=unregister;
    }

    void start(HttpServletRequest request,HttpServletResponse response) throws IOException {
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Accel-Buffering","no");
        request.setAttribute("admittedStream",true);
        context=request.startAsync();
        context.setTimeout(1800000);
        context.addListener(this);
        output=context.getResponse().getOutputStream();
        queue.add(HEARTBEAT);
        heartbeat=clock.scheduleAtFixedRate(()->offer(HEARTBEAT),15,15,TimeUnit.SECONDS);
        deadline=clock.schedule(this::stop,Duration.between(time.instant(),expiry).toNanos(),TimeUnit.NANOSECONDS);
        output.setWriteListener(this);
    }

    void offer(byte[] frame) {
        synchronized (this) {
            if (closed) return;
            if (queue.offer(frame)) {
                schedule();
                return;
            }
        }
        stop();
    }

    private void schedule() {
        if (writing || !ready || closed || queue.isEmpty()) return;
        writing=true;
        try { writers.execute(this::drain); }
        catch (RejectedExecutionException rejected) { clock.execute(this::stop); }
    }

    @Override public synchronized void onWritePossible() {
        if (stalled!=null) stalled.cancel(false);
        ready=true;
        schedule();
    }

    private void drain() {
        try {
            while (true) {
                synchronized (this) {
                    if (closed) return;
                    if (!time.instant().isBefore(expiry)) break;
                    // Verificar também depois do último flush, mesmo sem próximo quadro.
                    if (!output.isReady()) {
                        ready=writing=false;
                        stalled=clock.schedule(this::stop,5,TimeUnit.SECONDS);
                        return;
                    }
                    var frame=queue.poll();
                    if (frame==null) {
                        writing=false;
                        return;
                    }
                    output.write(frame);
                    output.flush();
                }
            }
        } catch (IOException | RuntimeException disconnected) {
            // Nunca registrar a URL da requisição.
        }
        stop();
    }

    void stop() { unregister.run(); }

    synchronized void close() {
        closed=true;
        queue.clear();
        if (heartbeat!=null) heartbeat.cancel(false);
        if (deadline!=null) deadline.cancel(false);
        if (stalled!=null) stalled.cancel(false);
        if (context!=null) clock.execute(()->{
            try { context.complete(); } catch (IllegalStateException alreadyComplete) { }
        });
    }

    @Override public void onError(Throwable failure) { stop(); }
    private void abort(AsyncEvent event) {
        stop();
        try { event.getAsyncContext().complete(); } catch (IllegalStateException alreadyComplete) { }
    }

    @Override public void onError(AsyncEvent event) { abort(event); }
    @Override public void onTimeout(AsyncEvent event) { abort(event); }
    @Override public void onComplete(AsyncEvent event) { stop(); }
    @Override public void onStartAsync(AsyncEvent event) {}
}
