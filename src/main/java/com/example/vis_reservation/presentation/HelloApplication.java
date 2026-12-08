package com.example.vis_reservation.presentation;

import com.example.vis_reservation.config.AppConfig;
import com.example.vis_reservation.data.connector.GlobalConnector;
import com.example.vis_reservation.data.connector.IDataConnection;
import com.example.vis_reservation.data.connector.SQLConnector;
import com.example.vis_reservation.data.connector.TextConnector;
import com.example.vis_reservation.data.db.CsvStorage;
import com.example.vis_reservation.data.db.Database;
import com.example.vis_reservation.data.db.Storage;
import com.example.vis_reservation.data.unitofwork.IUnitOfWorkFactory;
import com.example.vis_reservation.data.unitofwork.SqlUnitOfWorkFactory;
import com.example.vis_reservation.data.unitofwork.TextUnitOfWorkFactory;
import com.example.vis_reservation.domain.service.AuthService;
import com.example.vis_reservation.domain.service.CategoryService;
import com.example.vis_reservation.domain.service.CompetitionService;
import com.example.vis_reservation.domain.service.CompetitorService;
import com.example.vis_reservation.domain.service.OrganizerService;
import com.example.vis_reservation.domain.service.RegistrationService;
import com.example.vis_reservation.domain.service.ResultService;
import com.example.vis_reservation.domain.service.RoundService;
import com.example.vis_reservation.domain.service.SolveService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        String storageType = AppConfig.getStorageType();

        IDataConnection dataConnection;
        IUnitOfWorkFactory unitOfWorkFactory;
        if ("csv".equals(storageType)) {
            TextConnector textConnector = new TextConnector();
            CsvStorage csvStorage = new CsvStorage(textConnector);
            csvStorage.createTables();
            csvStorage.seedData();
            dataConnection = textConnector;
            unitOfWorkFactory = new TextUnitOfWorkFactory(textConnector.getContext().getStore());
        } else {
            Database database = Database.getInstance();
            try {
                database.init();
                Storage storage = new Storage(database);
                storage.createTables();
                storage.seedData();
                database.startWebServer();
            } catch (SQLException e) {
                throw new IOException("Nepodařilo se inicializovat databázi", e);
            }
            dataConnection = new SQLConnector(database);
            unitOfWorkFactory = new SqlUnitOfWorkFactory(database);
        }

        GlobalConnector connector = new GlobalConnector(dataConnection, unitOfWorkFactory);
        AuthService authService = connector.createAuthService();

        CompetitionService competitionService = connector.createCompetitionService();
        OrganizerService organizerService = connector.createOrganizerService();
        CompetitorService competitorService = connector.createCompetitorService();
        CategoryService categoryService = connector.createCategoryService();
        RegistrationService registrationService = connector.createRegistrationService();
        RoundService roundService = connector.createRoundService();
        SolveService solveService = connector.createSolveService();
        ResultService resultService = connector.createResultService();

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1020, 760);

        LoginController loginController =
                (LoginController) fxmlLoader.getNamespace().get("loginViewController");
        CompetitionsController competitionsController =
                (CompetitionsController) fxmlLoader.getNamespace().get("competitionsViewController");
        RegistrationsController registrationsController =
                (RegistrationsController) fxmlLoader.getNamespace().get("registrationsViewController");
        ResultsController resultsController =
                (ResultsController) fxmlLoader.getNamespace().get("resultsViewController");
        CompetitorsController competitorsController =
                (CompetitorsController) fxmlLoader.getNamespace().get("competitorsViewController");

        loginController.setServices(authService);
        competitionsController.setServices(competitionService, organizerService, authService);
        registrationsController.setServices(registrationService, competitionService,
                competitorService, authService);
        resultsController.setServices(competitionService, roundService, solveService,
                resultService, registrationService, competitorService,
                categoryService, authService);
        competitorsController.setServices(competitorService, authService);

        // Observer: po přihlášení/odhlášení se překreslí všechny taby a role.
        loginController.addUserStateListener(competitionsController::refresh);
        loginController.addUserStateListener(registrationsController::refresh);
        loginController.addUserStateListener(resultsController::refresh);
        loginController.addUserStateListener(competitorsController::refresh);

        TabPane tabPane = (TabPane) fxmlLoader.getNamespace().get("mainTabPane");
        tabPane.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldTab, newTab) -> {
                    if (newTab == null || newTab.getId() == null) {
                        return;
                    }
                    switch (newTab.getId()) {
                        case "competitionsTab" -> competitionsController.refresh();
                        case "registrationsTab" -> registrationsController.refresh();
                        case "resultsTab" -> resultsController.refresh();
                        case "competitorsTab" -> competitorsController.refresh();
                        default -> {
                            // Přihlašovací tab nevyžaduje obnovení dat.
                        }
                    }
                });

        stage.setTitle("Speedcubing – správa soutěží (VIS)");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        Database.getInstance().stopWebServer();
        Database.getInstance().close();
    }
}
