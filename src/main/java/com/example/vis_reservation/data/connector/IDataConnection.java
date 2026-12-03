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

public interface IDataConnection {

    ICompetitorDao createCompetitorDao();

    IOrganizerDao createOrganizerDao();

    ICategoryDao createCategoryDao();

    ICompetitionDao createCompetitionDao();

    IRegistrationDao createRegistrationDao();

    IRoundDao createRoundDao();

    ISolveDao createSolveDao();

    IResultDao createResultDao();

    IUserDao createUserDao();
}
