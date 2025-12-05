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
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import hr.ja.bio.CreateDatabaseTaskParams;
import hr.ja.bio.TaxonomyDivision;
import hr.ja.bio.task.CreateDatabaseTask;
import hr.ja.model.Role;
import hr.ja.model.TaskExecution;
import hr.ja.security.AuthenticatedUser;
import hr.ja.services.TaskExecutionService;
import hr.ja.services.TaskSubmitService;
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

    private IntegerField minPeptideLength = new IntegerField("Min peptide length");
    private IntegerField maxPeptideLength = new IntegerField("Max peptide length");
    private IntegerField missedCleavage = new IntegerField("Missed cleavage");
    private TextField dbDir = new TextField("DB directory");
    private Checkbox cleanDBdirectory = new Checkbox("Clean DB directory");
    private TextField uniprotXmlPath = new TextField("Uniprot XML path");
    private TextField sortTempDir = new TextField("Sort temp dir");
    private TextField dbName = new TextField("DB name");
    private Select<CreateDatabaseTaskParams.SupportedEnzime> enzymeType = new Select<>();
    private Select<TaxonomyDivision> taxonomyDivision = new Select<>();
    private TextArea taxonomyParentsIds = new TextArea("Taxonomy parent IDs (comma separated)");
    private TextField ncbiTaxonomyPath = new TextField("NCBI taxonomy path");

    private final ObjectMapper objectMapper;

    private final TaskSubmitService taskService;

    private String storageKey;

    Binder<CreateDatabaseTaskParams> binder = new Binder<>(CreateDatabaseTaskParams.class);

    public CreateDatabaseView(AuthenticatedUser authenticatedUser, ObjectMapper objectMapper, TaskSubmitService taskService) {
        this.objectMapper = objectMapper;
        this.taskService = taskService;
        Optional<String> username = authenticatedUser.get().map(u -> u.getUsername());
        this.storageKey = "digpro-create-db-" + username.orElse("guest");
        enzymeType.setLabel("Enzyme type");
        enzymeType.setItems(CreateDatabaseTaskParams.SupportedEnzime.values());
        taxonomyDivision.setLabel("Taxonomy division");
        taxonomyDivision.setItems(TaxonomyDivision.values());


        minPeptideLength.setMin(1);
        maxPeptideLength.setMin(1);

        missedCleavage.setMin(0);
        missedCleavage.setMax(2);
        missedCleavage.setErrorMessage("Possible values are 0, 1 or 2");

        // binder bindings
        binder.forField(minPeptideLength).bind(CreateDatabaseTaskParams::getMinPeptideLength, CreateDatabaseTaskParams::setMinPeptideLength);
        binder.forField(maxPeptideLength).bind(CreateDatabaseTaskParams::getMaxPeptideLength, CreateDatabaseTaskParams::setMaxPeptideLength);
        binder.forField(missedCleavage).bind(CreateDatabaseTaskParams::getMissedCleavage, CreateDatabaseTaskParams::setMissedCleavage);
        binder.forField(cleanDBdirectory).bind(CreateDatabaseTaskParams::isCleanBefore, CreateDatabaseTaskParams::setCleanBefore);
        binder.forField(dbDir)
              .withValidator(path -> path == null || path.isBlank() || Files.isDirectory(Path.of(path)), "Enter a valid directory")
              .bind(CreateDatabaseTaskParams::getDbDir, CreateDatabaseTaskParams::setDbDir);
        binder.forField(uniprotXmlPath)
              .withValidator(path -> path == null || path.isBlank() || Files.exists(Path.of(path)), "File not exists")
              .bind(CreateDatabaseTaskParams::getUniprotXmlPath, CreateDatabaseTaskParams::setUniprotXmlPath);
        binder.forField(sortTempDir)
              .withValidator(path -> path == null || path.isBlank() || Files.isDirectory(Path.of(path)), "Enter a valid directory")
              .bind(CreateDatabaseTaskParams::getSortTempDir, CreateDatabaseTaskParams::setSortTempDir);

        binder.forField(dbName)
              .bind(CreateDatabaseTaskParams::getDbName, CreateDatabaseTaskParams::setDbName);
        binder.forField(enzymeType).bind(CreateDatabaseTaskParams::getEnzymeType, CreateDatabaseTaskParams::setEnzymeType);
        binder.forField(taxonomyDivision).bind(CreateDatabaseTaskParams::getTaxonomyDivision, CreateDatabaseTaskParams::setTaxonomyDivision);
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
              .bind(CreateDatabaseTaskParams::getTaxonomyParentsIds, CreateDatabaseTaskParams::setTaxonomyParentsIds);
        binder.forField(ncbiTaxonomyPath)
              .withValidator(path -> path == null || path.isBlank() || Files.exists(Path.of(path)), "File not exists")
              .bind(CreateDatabaseTaskParams::getNcbiTaxonomyPath, CreateDatabaseTaskParams::setNcbiTaxonomyPath);

        Button load = new Button("Load", e -> loadSettings());
        Button save = new Button("Save", e -> saveSettings());

        FormLayout form = new FormLayout();


        form.setWidthFull();


        form.setAutoResponsive(true);

        form.addFormRow(minPeptideLength, maxPeptideLength, missedCleavage);

        //form.getElement().appendChild(ElementFactory.createHr()); // row break
        dbDir.setWidth("170em");

        // add margin or padding top to checkbox to align it properly
        cleanDBdirectory.getStyle().set("margin-top", "2em");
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
        CreateDatabaseTaskParams defaults = new CreateDatabaseTaskParams();

        binder.readBean(defaults);
        loadFromLocalStorage();
        Notification.show("Settings loaded", 1500, Notification.Position.TOP_CENTER);
    }

    private void saveSettings() {
        CreateDatabaseTaskParams s = new CreateDatabaseTaskParams();

        try {
            binder.writeBean(s);
            saveToLocalStorage(s);
            TaskExecution taskExecution = taskService.submit(CreateDatabaseTask.class, s);
            Notification.show("Settings saved", 1500, Notification.Position.TOP_CENTER);

            // forward to task list view
            UI.getCurrent().navigate(ShowTasksView.class, QueryParameters.of("id", taskExecution.getId().toString()));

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
                      CreateDatabaseTaskParams stored = objectMapper.readValue(json, CreateDatabaseTaskParams.class);
                      binder.readBean(stored);
                  } catch (Exception ignored) {
                      // ignore malformed stored data
                  }
              });
    }

    private void saveToLocalStorage(CreateDatabaseTaskParams settings) {
        try {
            String json = objectMapper.writeValueAsString(settings);
            UI.getCurrent().getPage().executeJs("window.localStorage.setItem($0, $1)", storageKey, json);
        } catch (JsonProcessingException e) {
            // ignore serialization issues to keep UX simple
        }
    }
}
