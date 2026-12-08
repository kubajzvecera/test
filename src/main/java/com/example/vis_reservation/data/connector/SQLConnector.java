package com.example.vis_reservation.data.connector;

import com.example.vis_reservation.data.dao.CategorySqlDao;
import com.example.vis_reservation.data.dao.CompetitionSqlDao;
import com.example.vis_reservation.data.dao.CompetitorSqlDao;
import com.example.vis_reservation.data.dao.ICategoryDao;
import com.example.vis_reservation.data.dao.ICompetitionDao;
import com.example.vis_reservation.data.dao.ICompetitorDao;
import com.example.vis_reservation.data.dao.IOrganizerDao;
import com.example.vis_reservation.data.dao.IRegistrationDao;
import com.example.vis_reservation.data.dao.IResultDao;
import com.example.vis_reservation.data.dao.IRoundDao;
import com.example.vis_reservation.data.dao.ISolveDao;
import com.example.vis_reservation.data.dao.IUserDao;
import com.example.vis_reservation.data.dao.OrganizerSqlDao;
import com.example.vis_reservation.data.dao.RegistrationSqlDao;
import com.example.vis_reservation.data.dao.ResultSqlDao;
import com.example.vis_reservation.data.dao.RoundSqlDao;
import com.example.vis_reservation.data.dao.SolveSqlDao;
import com.example.vis_reservation.data.dao.UserSqlDao;
import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.identitymap.IdentityMap;

public class SQLConnector implements IDataConnection {

    private final Database database;
    private final IdentityMap identityMap;

    public SQLConnector() {
        this(Database.getInstance());
    }

    public SQLConnector(Database database) {
        this(database, null);
    }

    public SQLConnector(IdentityMap identityMap) {
        this(Database.getInstance(), identityMap);
    }

    public SQLConnector(Database database, IdentityMap identityMap) {
        this.database = database;
        this.identityMap = identityMap;
    }

    public Database getDatabase() {
        return database;
    }

    @Override
    public ICompetitorDao createCompetitorDao() {
        return new CompetitorSqlDao(database, identityMap);
    }

    @Override
    public IOrganizerDao createOrganizerDao() {
        return new OrganizerSqlDao(database, identityMap);
    }

    @Override
    public ICategoryDao createCategoryDao() {
        return new CategorySqlDao(database, identityMap);
    }

    @Override
    public ICompetitionDao createCompetitionDao() {
        return new CompetitionSqlDao(database, identityMap);
    }

    @Override
    public IRegistrationDao createRegistrationDao() {
        return new RegistrationSqlDao(database, identityMap);
    }

    @Override
    public IRoundDao createRoundDao() {
        return new RoundSqlDao(database, identityMap);
    }

    @Override
    public ISolveDao createSolveDao() {
        return new SolveSqlDao(database, identityMap);
    }

    @Override
    public IResultDao createResultDao() {
        return new ResultSqlDao(database, identityMap);
    }

    @Override
    public IUserDao createUserDao() {
        return new UserSqlDao(database, identityMap);
    }
}
