package hr.ja.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import hr.ja.bio.TaxonomyDivision;
import hr.ja.bio.task.CreateDatabaseTask;
import hr.ja.bio.task.CreateDatabaseTaskParams;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskParametersTest {

    @Test
    void testDefaultTaskParameters() {

        ObjectMapper mapper = new ObjectMapper();
        CreateDatabaseTaskParams params = new CreateDatabaseTaskParams();
        params.setCleanBefore(true);
        params.setDbName("test");
        params.setTaxonomyDivision(TaxonomyDivision.BACTERIA);

        String json = params.toJson(mapper);

        // change some values
        params.setCleanBefore(false);
        params.setTaxonomyDivision(TaxonomyDivision.PHAGES);
        params.setDbName("test2");

        params = params.copyFromJson(json, mapper);

        assertTrue(params.getCleanBefore());
        assertEquals("test", params.getDbName());
        assertEquals(TaxonomyDivision.BACTERIA, params.getTaxonomyDivision());

    }

}
