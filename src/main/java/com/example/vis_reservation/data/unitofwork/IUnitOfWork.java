package com.example.vis_reservation.data.unitofwork;

import com.example.vis_reservation.data.connector.IDataConnection;
import com.example.vis_reservation.data.identitymap.IdentityMap;

public interface IUnitOfWork extends IDataConnection, AutoCloseable {

    // identity map plati jen v ramci tohoto use case (jednoho Unit of Work)
    IdentityMap getIdentityMap();

    void commit();

    void rollback();

    @Override
    void close();
}
