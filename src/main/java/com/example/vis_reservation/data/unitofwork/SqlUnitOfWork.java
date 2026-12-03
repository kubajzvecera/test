package com.example.vis_reservation.data.unitofwork;

import com.example.vis_reservation.data.connector.SQLConnector;
import com.example.vis_reservation.data.dao.ICategoryDao;
import com.example.vis_reservation.data.dao.ICompetitionDao;
import com.example.vis_reservation.data.dao.ICompetitorDao;
import com.example.vis_reservation.data.dao.IOrganizerDao;
import com.example.vis_reservation.data.dao.IRegistrationDao;
import com.example.vis_reservation.data.dao.IResultDao;
import com.example.vis_reservation.data.dao.IRoundDao;
import com.example.vis_reservation.data.dao.ISolveDao;
import com.example.vis_reservation.data.dao.IUserDao;
import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.SQLException;

public final class SqlUnitOfWork implements IUnitOfWork {

    private final Connection connection;
    private final SQLConnector connector;
    private final IdentityMap identityMap = new IdentityMap();

    private boolean committed;
    private boolean closed;

    public SqlUnitOfWork(Connection connection) {
        this.connection = connection;

        Database database = Database.fromConnection(connection);
        this.connector = new SQLConnector(database, identityMap);

        try {
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            close();
            throw new RuntimeException("Nepodarilo se zahajit transakci", e);
        }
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
        try {
            connection.commit();
            committed = true;
        } catch (SQLException e) {
            throw new RuntimeException("Commit transakce selhal", e);
        }
    }

    @Override
    public void rollback() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException("Rollback transakce selhal", e);
        }
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;

        if (!committed) {
            try {
                connection.rollback();
            } catch (SQLException e) {
                // connection se stejne zavre
            }
        }

        try {
            connection.close();
        } catch (SQLException e) {
            // spojeni uz je zavrene
        }
    }
}
