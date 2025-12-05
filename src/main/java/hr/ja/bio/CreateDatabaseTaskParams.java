package hr.ja.bio;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import hr.ja.task.TaskParameters;
import lombok.Data;
import lombok.Getter;

@Data
public class CreateDatabaseTaskParams implements TaskParameters {

    private int minPeptideLength = 7;
    int maxPeptideLength = 50;
    int missedCleavage = 2;
    boolean cleanBefore = false;
    String dbDir;
    String uniprotXmlPath;
    String sortTempDir;
    String dbName;
    SupportedEnzime enzymeType = SupportedEnzime.Trypsin;
    TaxonomyDivision taxonomyDivision = TaxonomyDivision.ALL;
    int[] taxonomyParentsIds;
    String ncbiTaxonomyPath = null;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String toJson() {
        try {
            return MAPPER.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize CreateDatabaseTaskParams", e);
        }
    }


    public void fromJson(String json) {
        try {
            Object dd = MAPPER.readerForUpdating(this).readValue(json);
            CreateDatabaseTaskParams params = (CreateDatabaseTaskParams) dd;
            this.minPeptideLength = params.minPeptideLength;
            this.maxPeptideLength = params.maxPeptideLength;
            this.missedCleavage = params.missedCleavage;
            this.cleanBefore = params.cleanBefore;
            this.dbDir = params.dbDir;
            this.uniprotXmlPath = params.uniprotXmlPath;
            this.sortTempDir = params.sortTempDir;
            this.dbName = params.dbName;
            this.enzymeType = params.enzymeType;
            this.taxonomyDivision = params.taxonomyDivision;
            this.taxonomyParentsIds = params.taxonomyParentsIds;
            this.ncbiTaxonomyPath = params.ncbiTaxonomyPath;


        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize CreateDatabaseTaskParams", e);
        }
    }


    public enum SupportedEnzime {

        Trypsin(new Trypsine()),
        Chymotrypsin(new Chymotrypsin());

        @Getter
        private final Enzyme enzyme;

        SupportedEnzime(Enzyme enzyme) {
            this.enzyme = enzyme;
        }
    }
}
