package com.example.vis_reservation.data.connector;

import com.example.vis_reservation.data.dao.ICategoryDao;
import com.example.vis_reservation.data.dao.ICompetitionDao;
import com.example.vis_reservation.data.dao.ICompetitorDao;
import com.example.vis_reservation.data.dao.IOrganizerDao;
import com.example.vis_reservation.data.dao.IRegistrationDao;
import com.example.vis_reservation.data.dao.IResultDao;
import com.example.vis_reservation.data.dao.IRoundDao;
import com.example.vis_reservation.data.dao.ISolveDao;
import com.example.vis_reservation.data.dao.IUserDao;
import com.example.vis_reservation.domain.service.AuthService;
import com.example.vis_reservation.domain.service.CategoryService;
import com.example.vis_reservation.domain.service.CompetitionService;
import com.example.vis_reservation.domain.service.CompetitorService;
import com.example.vis_reservation.domain.service.OrganizerService;
import com.example.vis_reservation.domain.service.RegistrationService;
import com.example.vis_reservation.domain.service.ResultService;
import com.example.vis_reservation.domain.service.RoundService;
import com.example.vis_reservation.domain.service.SolveService;

/**
 * Facade nad datovym pripojenim. Sdruzuje vytvareni DAO a sluzeb na jednom
 * miste, aby prezentacni vrstva neznamala konkretni implementaci uloziste.
 */
public class GlobalConnector {

    private IDataConnection connection;

    public GlobalConnector(IDataConnection connection) {
        this.connection = connection;
    }

    public IDataConnection getDataConnection() {
        return connection;
    }

    public void setDataConnection(IDataConnection connection) {
        this.connection = connection;
    }

    public ICompetitorDao createCompetitorDao() {
        return connection.createCompetitorDao();
    }

    public IOrganizerDao createOrganizerDao() {
        return connection.createOrganizerDao();
    }

    public ICategoryDao createCategoryDao() {
        return connection.createCategoryDao();
    }

    public ICompetitionDao createCompetitionDao() {
        return connection.createCompetitionDao();
    }

    public IRegistrationDao createRegistrationDao() {
        return connection.createRegistrationDao();
    }

    public IRoundDao createRoundDao() {
        return connection.createRoundDao();
    }

    public ISolveDao createSolveDao() {
        return connection.createSolveDao();
    }

    public IResultDao createResultDao() {
        return connection.createResultDao();
    }

    public IUserDao createUserDao() {
        return connection.createUserDao();
    }

    public CompetitorService createCompetitorService() {
        return new CompetitorService(createCompetitorDao());
    }

    public OrganizerService createOrganizerService() {
        return new OrganizerService(createOrganizerDao());
    }

    public CategoryService createCategoryService() {
        return new CategoryService(createCategoryDao());
    }

    public CompetitionService createCompetitionService() {
        return new CompetitionService(createCompetitionDao());
    }

    public RegistrationService createRegistrationService() {
        return new RegistrationService(createRegistrationDao());
    }

    public RoundService createRoundService() {
        return new RoundService(createRoundDao());
    }

    public SolveService createSolveService() {
        return new SolveService(createSolveDao());
    }

    public ResultService createResultService() {
        return new ResultService(createResultDao(), createSolveDao());
    }

    public AuthService createAuthService() {
        return new AuthService(createUserDao());
    }
}
