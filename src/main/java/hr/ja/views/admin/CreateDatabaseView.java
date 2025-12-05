package hr.ja.views.admin;


import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hr.ja.bio.CreateDatabaseSettings;
import hr.ja.bio.TaxonomyDivision;
import hr.ja.model.Role;
import hr.ja.views.feed.Person;
import jakarta.annotation.security.RolesAllowed;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.Arrays;
import java.util.stream.Collectors;

@PageTitle("Admin - Start Analyse")
@Route("/admin/start-analyse")
@Menu(order = 2, icon = LineAwesomeIconUrl.DONATE_SOLID)
@RolesAllowed(value = Role.ADMIN_STR)
public class CreateDatabaseView extends VerticalLayout {

    private final IntegerField minPeptideLength = new IntegerField("Min peptide length");
    private final IntegerField maxPeptideLength = new IntegerField("Max peptide length");
    private final IntegerField missedCleavage = new IntegerField("Missed cleavage");
    private final Checkbox cleanBefore = new Checkbox("Clean before");
    private final TextField dbDir = new TextField("DB directory");
    private final TextField uniprotXmlPath = new TextField("Uniprot XML path");
    private final TextField sortTempDir = new TextField("Sort temp dir");
    private final TextField dbName = new TextField("DB name");
    private final Select<CreateDatabaseSettings.SupportedEnzime> enzymeType = new Select<>();
    private final Select<TaxonomyDivision> taxonomyDivision = new Select<>();
    private final TextArea taxonomyParentsIds = new TextArea("Taxonomy parent IDs (comma separated)");
    private final TextField ncbiTaxonomyPath = new TextField("NCBI taxonomy path");


    Binder<CreateDatabaseSettings> binder = new Binder<>(CreateDatabaseSettings.class);



    public CreateDatabaseView() {
        setWidth("100%");
        enzymeType.setLabel("Enzyme type");
        enzymeType.setItems(CreateDatabaseSettings.SupportedEnzime.values());
        taxonomyDivision.setLabel("Taxonomy division");
        taxonomyDivision.setItems(TaxonomyDivision.values());

        minPeptideLength.setMin(1);
        maxPeptideLength.setMin(1);
        missedCleavage.setMin(0);

        // binder bindings
        binder.forField(minPeptideLength).bind(CreateDatabaseSettings::getMinPeptideLength, CreateDatabaseSettings::setMinPeptideLength);
        binder.forField(maxPeptideLength).bind(CreateDatabaseSettings::getMaxPeptideLength, CreateDatabaseSettings::setMaxPeptideLength);
        binder.forField(missedCleavage).bind(CreateDatabaseSettings::getMissedCleavage, CreateDatabaseSettings::setMissedCleavage);
        binder.forField(cleanBefore).bind(CreateDatabaseSettings::isCleanBefore, CreateDatabaseSettings::setCleanBefore);
        binder.forField(dbDir).bind(CreateDatabaseSettings::getDbDir, CreateDatabaseSettings::setDbDir);
        binder.forField(uniprotXmlPath).bind(CreateDatabaseSettings::getUniprotXmlPath, CreateDatabaseSettings::setUniprotXmlPath);
        binder.forField(sortTempDir).bind(CreateDatabaseSettings::getSortTempDir, CreateDatabaseSettings::setSortTempDir);
        binder.forField(dbName).bind(CreateDatabaseSettings::getDbName, CreateDatabaseSettings::setDbName);
        binder.forField(enzymeType).bind(CreateDatabaseSettings::getEnzymeType, CreateDatabaseSettings::setEnzymeType);
        binder.forField(taxonomyDivision).bind(CreateDatabaseSettings::getTaxonomyDivision, CreateDatabaseSettings::setTaxonomyDivision);
        // taxonomyParentsIds needs conversion
        binder.forField(taxonomyParentsIds)
              .withConverter(
                    s -> {
                        if (s == null || s.trim().isEmpty()) return null;
                        try {
                            return Arrays.stream(s.split(","))
                                  .map(String::trim)
                                  .mapToInt(Integer::parseInt)
                                    .toArray();
                        } catch (Exception e) {
                            return null;
                        }
                    },
                    arr -> arr == null ? "" : Arrays.stream(arr).mapToObj(String::valueOf).collect(Collectors.joining(","))
              )
              .bind(CreateDatabaseSettings::getTaxonomyParentsIds, CreateDatabaseSettings::setTaxonomyParentsIds);
        binder.forField(ncbiTaxonomyPath).bind(CreateDatabaseSettings::getNcbiTaxonomyPath, CreateDatabaseSettings::setNcbiTaxonomyPath);

        Button load = new Button("Load", e -> loadSettings());
        Button save = new Button("Save", e -> saveSettings());

        add(minPeptideLength, maxPeptideLength, missedCleavage, cleanBefore,
              dbDir, uniprotXmlPath, sortTempDir, dbName,
              enzymeType, taxonomyDivision, taxonomyParentsIds, ncbiTaxonomyPath,
              save, load);

        loadSettings();
    }

    private void loadSettings() {
        CreateDatabaseSettings s = new CreateDatabaseSettings();

        binder.readBean(s);
        Notification.show("Settings loaded", 1500, Notification.Position.TOP_CENTER);
    }

    private void saveSettings() {
        CreateDatabaseSettings s = new CreateDatabaseSettings();

        try {
            binder.writeBean(s);
           //        CreateDatabaseSettings s = new CreateDatabaseSettings(); settingsService.save(s);
            Notification.show("Settings saved", 1500, Notification.Position.TOP_CENTER);
        } catch (Exception ex) {
            Notification.show("Error saving settings: " + ex.getMessage(), 3000, Notification.Position.TOP_CENTER);
        }
    }
}
