package com.example.vis_reservation.data.db;

import com.example.vis_reservation.data.connector.TextConnector;
import com.example.vis_reservation.data.csv.CsvSchema;
import com.example.vis_reservation.data.dao.ICategoryDao;
import com.example.vis_reservation.data.dao.ICompetitionDao;
import com.example.vis_reservation.data.dao.ICompetitorDao;
import com.example.vis_reservation.data.dao.IOrganizerDao;
import com.example.vis_reservation.data.dao.IRegistrationDao;
import com.example.vis_reservation.data.dao.IResultDao;
import com.example.vis_reservation.data.dao.IRoundDao;
import com.example.vis_reservation.data.dao.ISolveDao;
import com.example.vis_reservation.data.dao.IUserDao;
import com.example.vis_reservation.domain.Category;
import com.example.vis_reservation.domain.Competition;
import com.example.vis_reservation.domain.Competitor;
import com.example.vis_reservation.domain.Organizer;
import com.example.vis_reservation.domain.Registration;
import com.example.vis_reservation.domain.Result;
import com.example.vis_reservation.domain.Round;
import com.example.vis_reservation.domain.Solve;
import com.example.vis_reservation.domain.User;

import java.nio.file.Path;
import java.util.List;

/**
 * Inicializace CSV úložiště. Vytvoří soubory s hlavičkami a při prvním
 * spuštění naplní ukázková data stejná jako SQL varianta.
 *
 * <p>Logika záměrně zůstává v datové vrstvě; služby ani controllery o
 * existenci CSV souborů nevědí.</p>
 */
public final class CsvStorage {

    private final TextConnector connector;

    public CsvStorage(Path directory) {
        this(new TextConnector(directory));
    }

    public CsvStorage(TextConnector connector) {
        this.connector = connector;
    }

    /**
     * Vytvoří devět CSV souborů s hlavičkou, pokud ještě neexistují.
     */
    public void createTables() {
        for (String table : List.of(
                CsvSchema.ORGANIZER,
                CsvSchema.COMPETITOR,
                CsvSchema.CATEGORY,
                CsvSchema.COMPETITION,
                CsvSchema.REGISTRATION,
                CsvSchema.ROUND,
                CsvSchema.SOLVE,
                CsvSchema.RESULT,
                CsvSchema.USER)) {
            connector.getContext().getStore().ensureTable(table);
        }
    }

    /**
     * Naplní prázdné tabulky ukázkovými daty. Existující data se
     * nepřepisují, takže uživatelské změny zůstanou zachované.
     */
    public void seedData() {
        seedOrganizers();
        seedCompetitors();
        seedCategories();
        seedCompetitions();
        seedRegistrations();
        seedRounds();
        seedSolves();
        seedResults();
        seedUsers();
    }

    private void seedOrganizers() {
        IOrganizerDao dao = connector.createOrganizerDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (Organizer organizer : SeedData.organizers()) {
            dao.save(organizer);
        }
    }

    private void seedCompetitors() {
        ICompetitorDao dao = connector.createCompetitorDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (Competitor competitor : SeedData.competitors()) {
            dao.save(competitor);
        }
    }

    private void seedCategories() {
        ICategoryDao dao = connector.createCategoryDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (Category category : SeedData.categories()) {
            dao.save(category);
        }
    }

    private void seedCompetitions() {
        ICompetitionDao dao = connector.createCompetitionDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (Competition competition : SeedData.competitions()) {
            dao.save(competition);
        }
    }

    private void seedRegistrations() {
        IRegistrationDao dao = connector.createRegistrationDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (Registration registration : SeedData.registrations()) {
            dao.save(registration);
        }
    }

    private void seedRounds() {
        IRoundDao dao = connector.createRoundDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (Round round : SeedData.rounds()) {
            dao.save(round);
        }
    }

    private void seedSolves() {
        ISolveDao dao = connector.createSolveDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (Solve solve : SeedData.solves()) {
            dao.save(solve);
        }
    }

    private void seedResults() {
        IResultDao dao = connector.createResultDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (Result result : SeedData.results()) {
            dao.save(result);
        }
    }

    private void seedUsers() {
        IUserDao dao = connector.createUserDao();
        if (!dao.findAll().isEmpty()) {
            return;
        }
        for (User user : SeedData.users()) {
            dao.save(user);
        }
    }
}
