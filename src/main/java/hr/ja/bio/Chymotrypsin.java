package hr.ja.bio;


import java.util.List;

import static hr.ja.bio.BioUtil.*;

public class Chymotrypsin implements Enzyme {

	@Override
	public List<String> cleavage(String prot, int missedCleavage, int minLength, int maxLength) {
		if(missedCleavage != 1) {
			throw new IllegalArgumentException("Missed cleavage must be 1 for chymotrypsin.");
		}
		return chymotrypsin1mc(prot, minLength, maxLength);
	}
}
