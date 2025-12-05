package hr.ja.views.admin;


import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.binder.Result;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.data.binder.ValueContext;
import com.vaadin.flow.data.converter.Converter;
import com.vaadin.flow.dom.ElementFactory;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hr.ja.bio    .CreateDatabaseSettings;
import hr.ja.bio.TaxonomyDivision;
import hr.ja.model.Role;
import hr.ja.security.AuthenticatedUser;
import jakarta.annotation.security.RolesAllowed;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;
import java.nio.file.Files;
import java.nio.file.Path;

@PageTitle("Admin - Start Analyse")
@Route("/admin/start-analyse")
@Menu(order = 2, icon = LineAwesomeIconUrl.DONATE_SOLID)
@RolesAllowed(value = Role.ADMIN_STR)
public class CreateDatabaseView extends VerticalLayout {

    private final IntegerField minPeptideLength = new IntegerField("Min peptide length");
    private final IntegerField maxPeptideLength = new IntegerField("Max peptide length");
    private final IntegerField missedCleavage = new IntegerField("Missed cleavage");
    private final TextField dbDir = new TextField("DB directory");
    private final Checkbox cleanDBdirectory = new Checkbox("Clean DB directory");
    private final TextField uniprotXmlPath = new TextField("Uniprot XML path");
    private final TextField sortTempDir = new TextField("Sort temp dir");
    private final TextField dbName = new TextField("DB name");
    private final Select<CreateDatabaseSettings.SupportedEnzime> enzymeType = new Select<>();
    private final Select<TaxonomyDivision> taxonomyDivision = new Select<>();
    private final TextArea taxonomyParentsIds = new TextArea("Taxonomy parent IDs (comma separated)");
    private final TextField ncbiTaxonomyPath = new TextField("NCBI taxonomy path");

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String storageKey;

    Binder<CreateDatabaseSettings> binder = new Binder<>(CreateDatabaseSettings.class);

    public CreateDatabaseView(AuthenticatedUser authenticatedUser) {
        Optional<String> username = authenticatedUser.get().map(u -> u.getUsername());
        this.storageKey = "digpro-create-db-" + username.orElse("guest");

        enzymeType.setLabel("Enzyme type");
        enzymeType.setItems(CreateDatabaseSettings.SupportedEnzime.values());
        taxonomyDivision.setLabel("Taxonomy division");
        taxonomyDivision.setItems(TaxonomyDivision.values());


        minPeptideLength.setMin(1);
        maxPeptideLength.setMin(1);

        missedCleavage.setMin(0);
        missedCleavage.setMax(2);
        missedCleavage.setErrorMessage("Possible values are 0, 1 or 2");

        // binder bindings
        binder.forField(minPeptideLength).bind(CreateDatabaseSettings::getMinPeptideLength, CreateDatabaseSettings::setMinPeptideLength);
        binder.forField(maxPeptideLength).bind(CreateDatabaseSettings::getMaxPeptideLength, CreateDatabaseSettings::setMaxPeptideLength);
        binder.forField(missedCleavage).bind(CreateDatabaseSettings::getMissedCleavage, CreateDatabaseSettings::setMissedCleavage);
        binder.forField(cleanDBdirectory).bind(CreateDatabaseSettings::isCleanBefore, CreateDatabaseSettings::setCleanBefore);
        binder.forField(dbDir)
              .withValidator(path -> path == null || path.isBlank() || Files.isDirectory(Path.of(path)), "Enter a valid directory")
              .bind(CreateDatabaseSettings::getDbDir, CreateDatabaseSettings::setDbDir);
        binder.forField(uniprotXmlPath)
              .withValidator(path -> path == null || path.isBlank() || Files.exists(Path.of(path)), "File not exists")
              .bind(CreateDatabaseSettings::getUniprotXmlPath, CreateDatabaseSettings::setUniprotXmlPath);
        binder.forField(sortTempDir)
              .withValidator(path -> path == null || path.isBlank() || Files.isDirectory(Path.of(path)), "Enter a valid directory")
              .bind(CreateDatabaseSettings::getSortTempDir, CreateDatabaseSettings::setSortTempDir);

        binder.forField(dbName)
              .bind(CreateDatabaseSettings::getDbName, CreateDatabaseSettings::setDbName);
        binder.forField(enzymeType).bind(CreateDatabaseSettings::getEnzymeType, CreateDatabaseSettings::setEnzymeType);
        binder.forField(taxonomyDivision).bind(CreateDatabaseSettings::getTaxonomyDivision, CreateDatabaseSettings::setTaxonomyDivision);
        // taxonomyParentsIds needs conversion
        binder.forField(taxonomyParentsIds)
              .withConverter(new Converter<String, int[]>() {
                  @Override
                  public Result<int[]> convertToModel(String value, ValueContext context) {
                      if (value == null || value.trim().isEmpty()) return Result.ok(null);
                      try {
                          int[] parsed = Arrays.stream(value.split(","))
                                .map(String::trim)
                                .filter(str -> !str.isEmpty())
                                .mapToInt(Integer::parseInt)
                                .toArray();
                          return Result.ok(parsed);
                      } catch (NumberFormatException e) {
                          return Result.error("Use comma separated integers, e.g. 9606,10090,...");
                      }
                  }

                  @Override
                  public String convertToPresentation(int[] value, ValueContext context) {
                      return value == null ? "" : Arrays.stream(value).mapToObj(String::valueOf).collect(Collectors.joining(","));
                  }
              })
              .bind(CreateDatabaseSettings::getTaxonomyParentsIds, CreateDatabaseSettings::setTaxonomyParentsIds);
        binder.forField(ncbiTaxonomyPath)
              .withValidator(path -> path == null || path.isBlank() || Files.exists(Path.of(path)), "File not exists")
              .bind(CreateDatabaseSettings::getNcbiTaxonomyPath, CreateDatabaseSettings::setNcbiTaxonomyPath);

        Button load = new Button("Load", e -> loadSettings());
        Button save = new Button("Save", e -> saveSettings());

        FormLayout form = new FormLayout();

        // form.setMaxColumns(3);

        // form.setAutoRows(true);

        form.setWidthFull();
//        form.getStyle().set("max-width", "100%");
//        this.setSizeFull(); // VerticalLayout
//
//        form.setResponsiveSteps(
//              new FormLayout.ResponsiveStep("0", 1),
//              new FormLayout.ResponsiveStep("600px", 2),
//              new FormLayout.ResponsiveStep("1200px", 3)
//        );

//        form.setResponsiveSteps(
//              new FormLayout.ResponsiveStep("10px", 1),
//              new FormLayout.ResponsiveStep("900px", 2)
//        );

//        form.setAutoRows(false);
//        form.add(minPeptideLength, maxPeptideLength, missedCleavage);
//        form.getElement().appendChild(ElementFactory.createBr());
//        form.add(dbDir);
//        form.add(cleanDBdirectory);
//        form.getElement().appendChild(ElementFactory.createBr());
//        form.add(uniprotXmlPath);
//        form.add(sortTempDir);
//        form.add(dbName);
//        form.add(enzymeType, taxonomyDivision);
//        form.add(taxonomyParentsIds);
//        form.add(ncbiTaxonomyPath);


        form.setAutoResponsive(true);

        form.addFormRow(minPeptideLength, maxPeptideLength, missedCleavage);

        //form.getElement().appendChild(ElementFactory.createHr()); // row break
        dbDir.setWidth("170em");

        form.addFormRow(dbDir, cleanDBdirectory).setColspan(dbDir, 4);

        form.addFormRow(uniprotXmlPath);
        form.addFormRow(sortTempDir);
        form.getElement().appendChild(ElementFactory.createHr()); // row break
        form.addFormRow(dbName);
        form.addFormRow(enzymeType, taxonomyDivision);
        form.addFormRow(taxonomyParentsIds);
        form.addFormRow(ncbiTaxonomyPath);

        HorizontalLayout actions = new HorizontalLayout(save, load);
        actions.setWidthFull();
        actions.setJustifyContentMode(JustifyContentMode.START);

        this.setPadding(true);
        add(new H3("Create Database"));
        add(form, actions);


        loadSettings();
    }

    private void loadSettings() {
        CreateDatabaseSettings defaults = new CreateDatabaseSettings();

        binder.readBean(defaults);
        loadFromLocalStorage();
        Notification.show("Settings loaded", 1500, Notification.Position.TOP_CENTER);
    }

    private void saveSettings() {
        CreateDatabaseSettings s = new CreateDatabaseSettings();

        try {
            binder.writeBean(s);
            saveToLocalStorage(s);
            Notification.show("Settings saved", 1500, Notification.Position.TOP_CENTER);
        } catch (ValidationException ex) {
            Notification.show("Error saving settings: " + ex.getMessage(), 3000, Notification.Position.TOP_CENTER);
        }
    }

    private void loadFromLocalStorage() {
        UI.getCurrent().getPage()
              .executeJs("return window.localStorage.getItem($0)", storageKey)
              .then(String.class, json -> {
                  if (json == null) {
                      return;
                  }
                  try {
                      CreateDatabaseSettings stored = objectMapper.readValue(json, CreateDatabaseSettings.class);
                      binder.readBean(stored);
                  } catch (Exception ignored) {
                      // ignore malformed stored data
                  }
              });
    }

    private void saveToLocalStorage(CreateDatabaseSettings settings) {
        try {
            String json = objectMapper.writeValueAsString(settings);
            UI.getCurrent().getPage().executeJs("window.localStorage.setItem($0, $1)", storageKey, json);
        } catch (JsonProcessingException e) {
            // ignore serialization issues to keep UX simple
        }
    }
}
