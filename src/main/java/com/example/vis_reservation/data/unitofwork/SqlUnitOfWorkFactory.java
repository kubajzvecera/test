package com.example.vis_reservation.data.unitofwork;

import com.example.vis_reservation.data.db.Database;

import java.sql.Connection;
import java.sql.SQLException;

public final class SqlUnitOfWorkFactory implements IUnitOfWorkFactory {

    private final Database database;

    public SqlUnitOfWorkFactory(Database database) {
        this.database = database;
    }

    @Override
    public IUnitOfWork createUnitOfWork() {
        try {
            Connection connection = database.createConnection();
            return new SqlUnitOfWork(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Nepodarilo se vytvorit spojeni", e);
        }
    }
}
