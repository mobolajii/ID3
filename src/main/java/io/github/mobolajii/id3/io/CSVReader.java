package io.github.mobolajii.id3.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Is used to read in CSV files.
 */
public class CSVReader {

    /**
     * Read a CSV file and return a list of string arrays.
     *
     * @param relativePath the path where the CSV file is located (has to be relative path!)
     * @param delimiter    the delimiter symbol which is used in the CSV
     * @param ignoreHeader A boolean that indicates whether to ignore the header line or not, i.e., whether to include the first line into the list or not
     * @return A list that contains string arrays. Each string array stands for one parsed line of the CSV file
     * @throws IOException if something goes wrong. Exception should be handled at the calling function.
     */
    public static List<String[]> readCsvToArray(String relativePath, String delimiter, boolean ignoreHeader) throws IOException {
		// check the validity of the read file, create new list for the output

		if (relativePath != null && delimiter != null) {
    		File csvInput = new File(relativePath);
    		List<String[]> output = new ArrayList<>();

			// use BufferedReader to read the data line by line
    		if (csvInput.exists()) {
    			BufferedReader bReader = new BufferedReader(new FileReader(csvInput));
    			String line;

				// ignore header, because it is not necessary
    			if (ignoreHeader) {
    				bReader.readLine();
    			}

				// as long as there are lines left, the StringTokenizer splits into single elements (by delimiter)
				// data is then stored in a string array
				// and added to the output list
    			while ((line = bReader.readLine()) != null) {
    				StringTokenizer stringToken = new StringTokenizer(line, delimiter);
    				ArrayList<String> temp = new ArrayList<>();

					// as long as there are lines left to read,
    				while (stringToken.hasMoreTokens()) {
    					temp.add(stringToken.nextToken());
    				}
    				output.add(Arrays.copyOf(temp.toArray(), temp.toArray().length, String[].class));
    			}
    			bReader.close(); // BufferedReader has to be closed
    		} 
    		return output;
    	}
        return null;
    }
}

