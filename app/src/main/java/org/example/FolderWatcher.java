package org.example;

import java.io.IOException;
import java.nio.file.*;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static java.nio.file.StandardWatchEventKinds.*;

public class FolderWatcher {
    private static final Logger log = LoggerFactory.getLogger(FolderWatcher.class);
    List<FileChangeConsumer> consumers = new LinkedList<>();
    List<FileChange> eventsBuffer = new LinkedList<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> ongoingNotificationTask;

    private static final Path ROOT =
            Paths.get("/home/raskov/synced");

    public void start() throws IOException, InterruptedException {
        WatchService watcher = FileSystems.getDefault().newWatchService();
        ROOT.register(watcher, ENTRY_CREATE, ENTRY_MODIFY, ENTRY_DELETE);
        log.info("Monitoruję: {} (bez zawartości podfolderów)", ROOT);

        while (true) {
            WatchKey key = watcher.take();

            for (WatchEvent<?> event : key.pollEvents()) {
                handleRawEvent(event);
            }
            boolean isKeyValid = key.reset();
            if (!isKeyValid) {
                log.warn("Katalog nie jest już monitorowany — kończę");
                break;
            }
        }
    }

    private void handleRawEvent(WatchEvent<?> event){
                Path changed = ROOT.resolve((Path) event.context());
                log.info("{}: {} (liczba: {}) {}",
                        event.kind().name(), changed, event.count(), event.context());
                if(ongoingNotificationTask != null)
                    ongoingNotificationTask.cancel(false);
                ongoingNotificationTask = scheduler.schedule(
                    () -> this.notifyConsumers(), 5, TimeUnit.SECONDS);
    }

    public void subscribe(FileChangeConsumer consumer){
        consumers.add(consumer);
    }


    public void notifyConsumers(){
        System.err.println("HALO");
    }
    public static void main(String[] args) {

        try {
            new FolderWatcher().start();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.info("Przerwano oczekiwanie na zdarzenia", e);
        } catch (Exception e) {
            log.error("Nie udało się monitorować katalogu {}", ROOT, e);
        }
    }
}
