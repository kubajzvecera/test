package com.example.vis_reservation.data.connector;

import com.example.vis_reservation.config.AppConfig;
import com.example.vis_reservation.data.csv.CsvDataContext;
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
 * CSV varianta datového připojení. Všechny DAO sdílejí jeden
 * {@link CsvStore}; změny se zapisují přímo do souborů.
 */
public class TextConnector implements IDataConnection {

    private final CsvDataContext context;

    public TextConnector() {
        this(AppConfig.getCsvDir());
    }

    public TextConnector(Path directory) {
        this(new CsvStore(directory, false));
    }

    public TextConnector(CsvStore store) {
        this(new CsvDataContext(store));
    }

    public TextConnector(CsvStore store, IdentityMap identityMap) {
        this(new CsvDataContext(store, identityMap));
    }

    public TextConnector(CsvDataContext context) {
        this.context = context;
    }

    public CsvDataContext getContext() {
        return context;
    }

    @Override
    public ICompetitorDao createCompetitorDao() {
        return context.competitorDao();
    }

    @Override
    public IOrganizerDao createOrganizerDao() {
        return context.organizerDao();
    }

    @Override
    public ICategoryDao createCategoryDao() {
        return context.categoryDao();
    }

    @Override
    public ICompetitionDao createCompetitionDao() {
        return context.competitionDao();
    }

    @Override
    public IRegistrationDao createRegistrationDao() {
        return context.registrationDao();
    }

    @Override
    public IRoundDao createRoundDao() {
        return context.roundDao();
    }

    @Override
    public ISolveDao createSolveDao() {
        return context.solveDao();
    }

    @Override
    public IResultDao createResultDao() {
        return context.resultDao();
    }

    @Override
    public IUserDao createUserDao() {
        return context.userDao();
    }
}
