package hr.ja.bio;

import lombok.Data;
import lombok.Getter;

@Data
public class CreateDatabaseSettings {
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
