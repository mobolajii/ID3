# ID3 Decision Tree

A Java implementation of the ID3 decision tree algorithm. It reads a CSV dataset, discretises continuous attributes by binning, builds a tree using information gain, evaluates it with cross-validation, prunes it with reduced error pruning and writes the result to XML.

## Features
- CSV reader for semicolon-separated data
- Binning of continuous attributes (4 bins)
- ID3 tree construction using entropy and information gain
- Data split into training (50 percent), test (30 percent) and pruning (20 percent) sets
- Cross-validation with accuracy, precision and recall
- Reduced error pruning
- Export of the tree to XML using JDOM

## Dataset
The example uses a bank customer churn dataset with eleven columns (CreditScore, Geography, Gender, Age, Tenure, Balance, NumOfProducts, HasCrCard, IsActiveMember, EstimatedSalary, Exited). It was provided in a university course and is not included in this repository. To run the program, place a semicolon-separated CSV with the same columns at `src/main/resources/churn_data.csv`.

## Requirements
- Java 11 or newer
- Maven 3.6 or newer

## Build and run
    mvn compile exec:java

Run it from the project root: the dataset path is relative (`src/main/resources/churn_data.csv`).

## Example result
The data split is random, so results vary between runs. A typical run on the churn dataset:

| | Accuracy | Precision | Recall | Nodes |
|---|---|---|---|---|
| Before pruning | 0.79 | 0.47 | 0.51 | 2338 |
| After pruning | 0.85 | 0.75 | 0.35 | 56 |

## Project layout
    src/main/java/io/github/mobolajii/id3/
        Main.java          entry point
        io/                CSV reading and XML writing
        preprocess/        binning discretiser
        tree/              decision tree node
        util/              entropy, ID3 and split helpers
        postprocess/       cross-validation and pruning

## Credits
The CSV reader and the CSVAttribute interface come from the course starter code. The decision tree, discretisation, cross-validation, pruning and XML export are my own implementation.

## License
MIT, see [LICENSE](LICENSE).
