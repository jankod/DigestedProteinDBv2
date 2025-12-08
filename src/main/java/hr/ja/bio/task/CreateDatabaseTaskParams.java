package hr.ja.bio.task;

import hr.ja.bio.Chymotrypsin;
import hr.ja.bio.Enzyme;
import hr.ja.bio.TaxonomyDivision;
import hr.ja.bio.Trypsine;
import hr.ja.task.TaskParameters;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;

@Data
public class CreateDatabaseTaskParams implements TaskParameters {

    @Min(4)
    @Max(400)
    @UIlabel(name = "Minimum Peptide Length", description = "The minimum length of peptides to be included in the database.")
    private int minPeptideLength = 7;

    @Min(4)
    @Max(400)
    private int maxPeptideLength = 50;

    @Min(1)
    @Max(2)
    private int missedCleavage = 2;

    @NotNull
    private Boolean cleanBefore = false;

    private String dbDir;

    private String uniprotXmlPath;

    private String sortTempDir;
    private String dbName;
    private SupportedEnzime enzymeType = SupportedEnzime.Trypsin;
    private TaxonomyDivision taxonomyDivision = TaxonomyDivision.ALL;
    private int[] taxonomyParentsIds;
    private String ncbiTaxonomyPath = null;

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
