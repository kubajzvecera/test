package com.example.vis_reservation.data.unitofwork;

import com.example.vis_reservation.config.AppConfig;

import java.nio.file.Path;

public final class TextUnitOfWorkFactory implements IUnitOfWorkFactory {

    private final Path directory;

    public TextUnitOfWorkFactory() {
        this(AppConfig.getCsvDir());
    }

    public TextUnitOfWorkFactory(Path directory) {
        this.directory = directory;
    }

    @Override
    public IUnitOfWork createUnitOfWork() {
        return new TextUnitOfWork(directory);
    }
}
