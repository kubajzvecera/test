package com.example.vis_reservation.data.csv;

import com.example.vis_reservation.data.dao.CategoryCsvDao;
import com.example.vis_reservation.data.dao.CompetitionCsvDao;
import com.example.vis_reservation.data.dao.CompetitorCsvDao;
import com.example.vis_reservation.data.dao.ICategoryDao;
import com.example.vis_reservation.data.dao.ICompetitionDao;
import com.example.vis_reservation.data.dao.ICompetitorDao;
import com.example.vis_reservation.data.dao.IOrganizerDao;
import com.example.vis_reservation.data.dao.IRegistrationDao;
import com.example.vis_reservation.data.dao.IResultDao;
import com.example.vis_reservation.data.dao.IRoundDao;
import com.example.vis_reservation.data.dao.ISolveDao;
import com.example.vis_reservation.data.dao.IUserDao;
import com.example.vis_reservation.data.dao.OrganizerCsvDao;
import com.example.vis_reservation.data.dao.RegistrationCsvDao;
import com.example.vis_reservation.data.dao.ResultCsvDao;
import com.example.vis_reservation.data.dao.RoundCsvDao;
import com.example.vis_reservation.data.dao.SolveCsvDao;
import com.example.vis_reservation.data.dao.UserCsvDao;
import com.example.vis_reservation.data.identitymap.IdentityMap;

import java.util.HashMap;
import java.util.Map;

/**
 * Sdílený kontext CSV DAO. Všechny DAO vidí stejný {@link CsvStore},
 * takže změny v rámci jednoho Unit of Work jsou konzistentní.
 */
public final class CsvDataContext {

    private final CsvStore store;
    private final IdentityMap identityMap;
    private final Map<Class<?>, Object> daos = new HashMap<>();

    public CsvDataContext(CsvStore store) {
        this(store, null);
    }

    public CsvDataContext(CsvStore store, IdentityMap identityMap) {
        this.store = store;
        this.identityMap = identityMap;
    }

    public CsvStore getStore() {
        return store;
    }

    /**
     * Vrátí kanonickou instanci z Identity Map, pokud je k dispozici.
     */
    public <T> T canonical(Class<T> type, long id, T value) {
        if (identityMap == null || value == null) {
            return value;
        }
        return identityMap.get(type, id, () -> value);
    }

    public ICompetitorDao competitorDao() {
        return (ICompetitorDao) daos.computeIfAbsent(ICompetitorDao.class,
                key -> new CompetitorCsvDao(this));
    }

    public IOrganizerDao organizerDao() {
        return (IOrganizerDao) daos.computeIfAbsent(IOrganizerDao.class,
                key -> new OrganizerCsvDao(this));
    }

    public ICategoryDao categoryDao() {
        return (ICategoryDao) daos.computeIfAbsent(ICategoryDao.class,
                key -> new CategoryCsvDao(this));
    }

    public ICompetitionDao competitionDao() {
        return (ICompetitionDao) daos.computeIfAbsent(ICompetitionDao.class,
                key -> new CompetitionCsvDao(this));
    }

    public IRegistrationDao registrationDao() {
        return (IRegistrationDao) daos.computeIfAbsent(IRegistrationDao.class,
                key -> new RegistrationCsvDao(this));
    }

    public IRoundDao roundDao() {
        return (IRoundDao) daos.computeIfAbsent(IRoundDao.class,
                key -> new RoundCsvDao(this));
    }

    public ISolveDao solveDao() {
        return (ISolveDao) daos.computeIfAbsent(ISolveDao.class,
                key -> new SolveCsvDao(this));
    }

    public IResultDao resultDao() {
        return (IResultDao) daos.computeIfAbsent(IResultDao.class,
                key -> new ResultCsvDao(this));
    }

    public IUserDao userDao() {
        return (IUserDao) daos.computeIfAbsent(IUserDao.class,
                key -> new UserCsvDao(this));
    }
}
