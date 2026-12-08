package com.example.vis_reservation.data.unitofwork;

import com.example.vis_reservation.config.AppConfig;
import com.example.vis_reservation.data.connector.TextConnector;
import com.example.vis_reservation.data.csv.CsvStore;
import com.example.vis_reservation.data.dao.ICategoryDao;
import com.example.vis_reservation.data.dao.ICompetitionDao;
import com.example.vis_reservation.data.dao.ICompetitorDao;
import com.example.vis_reservation.data.dao.IOrganizerDao;
import com.example.vis_reservation.data.dao.IRegistrationDao;
import com.example.vis_reservation.data.dao.IResultDao;
import com.example.vis_reservation.data.dao.IRoundDao;
import com.example.vis_reservation.data.dao.ISolveDao;
import com.example.vis_reservation.data.dao.IUserDao;
import com.example.vis_reservation.data.identitymap.IdentityMap;

import java.nio.file.Path;

/**
 * CSV Unit of Work. Změny se drží v paměťovém bufferu a zapisují se
 * až při {@link #commit()}. {@link #rollback()} buffer zahodí.
 */
public final class TextUnitOfWork implements IUnitOfWork {

    private final CsvStore store;
    private final TextConnector connector;
    private final IdentityMap identityMap = new IdentityMap();
    private final Runnable onCommit;

    public TextUnitOfWork() {
        this(AppConfig.getCsvDir());
    }

    public TextUnitOfWork(Path directory) {
        this(new CsvStore(directory, true), null);
    }

    public TextUnitOfWork(Path directory, Runnable onCommit) {
        this(new CsvStore(directory, true), onCommit);
    }

    public TextUnitOfWork(CsvStore store) {
        this(store, null);
    }

    public TextUnitOfWork(CsvStore store, Runnable onCommit) {
        this.store = store;
        this.onCommit = onCommit;
        // Sdílená Identity Map musí být předána i CSV DAO, jinak by
        // Unit of Work vracel různé instance stejné entity.
        this.connector = new TextConnector(store, identityMap);
    }

    @Override
    public IdentityMap getIdentityMap() {
        return identityMap;
    }

    @Override
    public ICompetitorDao createCompetitorDao() {
        return connector.createCompetitorDao();
    }

    @Override
    public IOrganizerDao createOrganizerDao() {
        return connector.createOrganizerDao();
    }

    @Override
    public ICategoryDao createCategoryDao() {
        return connector.createCategoryDao();
    }

    @Override
    public ICompetitionDao createCompetitionDao() {
        return connector.createCompetitionDao();
    }

    @Override
    public IRegistrationDao createRegistrationDao() {
        return connector.createRegistrationDao();
    }

    @Override
    public IRoundDao createRoundDao() {
        return connector.createRoundDao();
    }

    @Override
    public ISolveDao createSolveDao() {
        return connector.createSolveDao();
    }

    @Override
    public IResultDao createResultDao() {
        return connector.createResultDao();
    }

    @Override
    public IUserDao createUserDao() {
        return connector.createUserDao();
    }

    @Override
    public void commit() {
        store.commit();
        if (onCommit != null) {
            onCommit.run();
        }
    }

    @Override
    public void rollback() {
        store.rollback();
    }

    @Override
    public void close() {
        store.close();
    }
}
