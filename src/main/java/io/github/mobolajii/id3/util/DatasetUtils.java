package io.github.mobolajii.id3.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import io.github.mobolajii.id3.io.CSVReader;
import io.github.mobolajii.id3.io.attr.Builder;
import io.github.mobolajii.id3.io.attr.CSVAttribute;
import io.github.mobolajii.id3.preprocess.BinningDiscretizer;

@SuppressWarnings("rawtypes")
public class DatasetUtils {

	/**
	 * Reads the churn CSV and bins the continuous columns, the same steps as in Main.
	 *
	 * @param path               path to the CSV file
	 * @param binningDiscretizer the discretizer to bin with, it keeps the intervals for later
	 * @return the dataset, ready for the tree
	 */
	public static List<CSVAttribute[]> loadChurnDataset(String path, BinningDiscretizer binningDiscretizer) throws IOException {
		List<String[]> input = CSVReader.readCsvToArray(path, ";", false);

		ArrayList<Builder> builders = new ArrayList<>();
		for (int i = 0; i < input.get(0).length; i++) {
			builders.add(new Builder(input.get(0)[i]));
		}

		input.remove(0);

		List<CSVAttribute[]> dataset = new ArrayList<>();

		for (int i = 0; i < input.size(); i++) {
			// skip empty lines at the end of the file
			if (input.get(i).length < 11) {
				continue;
			}
			CSVAttribute[] row = new CSVAttribute[11];
			row[0] = builders.get(0).conAtt(input.get(i)[0]); // 1. CreditScore
			row[1] = builders.get(1).catAtt(input.get(i)[1]); // 2. Geography
			row[2] = builders.get(2).catAtt(input.get(i)[2]); // 3. Gender
			row[3] = builders.get(3).conAtt(input.get(i)[3]); // 4. Age
			row[4] = builders.get(4).conAtt(input.get(i)[4]); // 5. Tenure
			row[5] = builders.get(5).conAtt(input.get(i)[5]); // 6. Balance
			row[6] = builders.get(6).catAtt(input.get(i)[6]); // 7. NumOfProducts
			row[7] = builders.get(7).catAtt(input.get(i)[7]); // 8. HasCrCard
			row[8] = builders.get(8).catAtt(input.get(i)[8]); // 9. IsActiveMember
			row[9] = builders.get(9).conAtt(input.get(i)[9]); // 10. EstimatedSalary
			row[10] = builders.get(10).catAtt(input.get(i)[10]); // 11. Exited + Label

			dataset.add(row);
		}

		dataset = binningDiscretizer.discretize(4, dataset, 0); // CreditScore
		dataset = binningDiscretizer.discretize(4, dataset, 3); // Age
		dataset = binningDiscretizer.discretize(4, dataset, 4); // Tenure
		dataset = binningDiscretizer.discretize(4, dataset, 5); // Balance
		dataset = binningDiscretizer.discretize(4, dataset, 9); // EstimatedSalary

		return dataset;
	}
}
