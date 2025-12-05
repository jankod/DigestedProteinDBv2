package hr.ja.views.admin;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import hr.ja.model.Role;
import hr.ja.services.TaskExecutionService;
import hr.ja.services.TaskHolder;
import jakarta.annotation.security.RolesAllowed;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.List;

@Slf4j
@PageTitle("Admin - Show Tasks")
@Route("/admin/tasks")
@Menu(order = 2, icon = LineAwesomeIconUrl.CHILD_SOLID)
@RolesAllowed(value = Role.ADMIN_STR)
public class ShowTasksView extends VerticalLayout {

    private final TaskExecutionService taskExecutionService;

    public ShowTasksView(TaskExecutionService taskExecutionService) {
        this.taskExecutionService = taskExecutionService;
        add(new H3("This is the Show Tasks View for Admins."));

        Grid<GridTaskItem> grid = new Grid<>();
        grid.addColumn(GridTaskItem::getTaskName).setHeader("Task Name");
        grid.addColumn(GridTaskItem::getStatus).setHeader("Status");
        grid.addColumn(GridTaskItem::getStartTime).setHeader("Start Time");
        List<TaskHolder> allExecutions = taskExecutionService.getAllExecutions();
        List<GridTaskItem> list =
              allExecutions.stream().map(GridTaskItem::new).toList();

        if (list.isEmpty()) {
            add(new H3("No tasks found."));
            return;
        }else {
            grid.setItems(list);
            add(grid);
        }


    }
}

@Data
class GridTaskItem {

    private final TaskHolder task;

    public GridTaskItem(TaskHolder task) {
        this.task = task;
        this.id = task.getTaskExecution().getId();
        this.taskName = task.getTaskExecution().getTaskName();
        this.startTime = task.getTaskExecution().getStartTime().toString();
    }

    private Long id;
    private String taskName;
    private String status;
    private String startTime;

    public String getStatus() {
        return task.getTaskExecution().getStatus().name();
    }
}
