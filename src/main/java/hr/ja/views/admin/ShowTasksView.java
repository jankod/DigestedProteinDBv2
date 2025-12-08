package hr.ja.views.admin;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hr.ja.model.Role;
import hr.ja.model.TaskExecution;
import hr.ja.services.TaskExecutionService;
import hr.ja.services.TaskService;
import hr.ja.task.TaskContext;
import jakarta.annotation.security.RolesAllowed;
import lombok.Getter;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@PageTitle("Admin - Show Tasks")
@Route("/admin/tasks")
@Menu(order = 2, icon = LineAwesomeIconUrl.CHILD_SOLID)
@RolesAllowed(value = Role.ADMIN_STR)
public class ShowTasksView extends VerticalLayout {

    private final Grid<GridTaskItem> grid = new Grid<>();
    private final Map<Long, GridTaskItem> itemsById = new HashMap<>();

    public ShowTasksView(TaskService taskExecutionService) {
        add(new H3("Tasks View"));

        grid.addColumn(GridTaskItem::getTaskName).setHeader("Task Name");
        grid.addColumn(GridTaskItem::getStatus).setHeader("Status");
        grid.addColumn(GridTaskItem::getStartTime).setHeader("Start Time");
        grid.addColumn(GridTaskItem::getProgress).setHeader("Progress %");
        grid.addColumn(GridTaskItem::getMessage).setHeader("Message");

        List<TaskExecution> allExecutions = taskExecutionService.getAllRunningExecutions();
        List<GridTaskItem> gridTaskItems =
              allExecutions.stream().map(this::wrapAndStore).toList();

        if (gridTaskItems.isEmpty()) {
            add(new H3("No tasks found."));
            return;
        } else {
            grid.setItems(gridTaskItems);
            add(grid);
            gridTaskItems.forEach(this::attachListener);
//            getUI().ifPresent(ui -> {
//                ui.setPollInterval(1000);
//                ui.addPollListener(e -> refreshTasks(taskExecutionService));
//            });

        }


    }

    private GridTaskItem wrapAndStore(TaskExecution holder) {
        GridTaskItem item = new GridTaskItem(holder);
        itemsById.put(item.getId(), item);
        return item;
    }

    private void attachListener(GridTaskItem item) {
        TaskContext context = item.getTaskHolder().getContext();
//        context.addListener(snapshot -> getUI().ifPresent(ui -> ui.access(() -> {
//            item.updateFromSnapshot(snapshot);
//            grid.getDataProvider().refreshItem(item);
//        })));
    }

    private void refreshTasks(TaskExecutionService taskExecutionService) {

        taskExecutionService.getAllExecutions().forEach(holder -> {
            GridTaskItem item = itemsById.computeIfAbsent(holder.getTaskExecution().getId(), id -> {
                GridTaskItem created = new GridTaskItem(holder);
                grid.getDataProvider().refreshAll();
                return created;
            });
//            item.updateFromSnapshot(holder.getContext().snapshot());
            grid.getDataProvider().refreshItem(item);
        });
    }
}

@Getter
class GridTaskItem {

    private final Long id;
    private final String taskName;
    private final String startTime;
    private String progress;
    private String message;
    private boolean cancelled;

    public GridTaskItem(TaskExecution task) {
        this.id = task.getId();
        this.taskName = task.getTaskName();
        this.startTime = task.getStartTime().toString();

        // updateFromSnapshot(task.getContext().snapshot());

    }

    public String getStatus() {
        if (cancelled) {
            return "CANCELLED";
        }
        return taskHolder.getTaskExecution().getStatus().name();
    }

}
