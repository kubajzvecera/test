package com.example.vis_reservation.data.unitofwork;

import com.example.vis_reservation.config.AppConfig;
import com.example.vis_reservation.data.csv.CsvStore;

import java.nio.file.Path;

public final class TextUnitOfWorkFactory implements IUnitOfWorkFactory {

    private final Path directory;
    private final CsvStore sharedStore;

    public TextUnitOfWorkFactory() {
        this(AppConfig.getCsvDir(), null);
    }

    public TextUnitOfWorkFactory(Path directory) {
        this(directory, null);
    }

    public TextUnitOfWorkFactory(CsvStore sharedStore) {
        this(sharedStore.getDirectory(), sharedStore);
    }

    private TextUnitOfWorkFactory(Path directory, CsvStore sharedStore) {
        this.directory = directory;
        this.sharedStore = sharedStore;
    }

    @Override
    public IUnitOfWork createUnitOfWork() {
        Runnable onCommit = sharedStore != null ? sharedStore::clearCache : null;
        return new TextUnitOfWork(directory, onCommit);
    }
}
