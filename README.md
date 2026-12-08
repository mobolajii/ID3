# ID3 Decision Tree

My Java implementation of the ID3 decision tree algorithm. It reads a CSV file, bins the continuous attributes, builds a tree with information gain, tests it with cross-validation, prunes it and writes the tree to XML.

I built it for a uni course. Now I am expanding it. The comments are in English now, they were in German before.

## What it does
- Reads semicolon-separated CSV files
- Bins continuous attributes (4 bins)
- Builds the tree with entropy and information gain
- Splits the data into training (50 percent), pruning (20 percent) and test (30 percent)
- Cross-validation with accuracy, precision and recall
- Reduced error pruning, on accuracy, recall or F1
- Random forest on bootstrap samples with majority vote
- Writes the tree to XML with JDOM

## Data
I used a bank customer churn dataset with eleven columns (CreditScore, Geography, Gender, Age, Tenure, Balance, NumOfProducts, HasCrCard, IsActiveMember, EstimatedSalary, Exited). It came from the course, so it is not in this repo.

So you can still try it, there is a small made-up file in `src/main/resources/churn_sample.csv` with the same columns. It is random data with a few rules in it, so don't read anything into its numbers.

The program does not shuffle the rows. It splits the file in the order it is in, so shuffle your own data first.

## Run it
You need Java 11 and Maven 3.6 or newer.

    mvn compile exec:java -Dexec.args="src/main/resources/churn_sample.csv"

Without an argument it looks for `src/main/resources/churn_data.csv`. Run it from the project root, the path is relative.

## Tests
    mvn test

There are JUnit tests for the entropy and information gain, splitting the data, binning, building the tree, the performance numbers, the forest and the pruning metrics.

## Single tree vs random forest
`Comparison` trains a single tree and a random forest on the same data and prints both:

    mvn compile
    java -cp target/classes io.github.mobolajii.id3.Comparison src/main/resources/churn_sample.csv

The forest trains 25 trees on bootstrap samples (random rows with replacement) and lets them vote. On the made-up sample:

| | Accuracy | Precision | Recall |
|---|---|---|---|
| Single tree | 0.60 | 0.59 | 0.67 |
| Random forest (25 trees) | 0.68 | 0.65 | 0.78 |

One tree overfits fast, the vote calms that down a bit. Remember the sample is random data, so this only shows that it runs.

## Pruning on F1 instead of accuracy
The pruner only looked at accuracy before, now it can also prune on recall or F1:

    new ReducedErrorPruner().prune(tree, pruningData, 10, "f1", "1");

On the sample:

| | Accuracy | Precision | Recall | Nodes |
|---|---|---|---|---|
| Before pruning | 0.60 | 0.59 | 0.67 | 160 |
| Pruned on accuracy | 0.66 | 0.62 | 0.82 | 52 |
| Pruned on F1 | 0.64 | 0.60 | 0.82 | 56 |

## Result on the churn data
| | Accuracy | Precision | Recall | Nodes |
|---|---|---|---|---|
| Before pruning | 0.79 | 0.47 | 0.51 | 2338 |
| After pruning | 0.85 | 0.75 | 0.35 | 56 |

Pruning makes the tree a lot smaller and the accuracy better, but the recall drops from 0.51 to 0.35. The pruner only checks accuracy. In the churn data most customers stay, so cutting branches mostly costs the few customers who leave, and the tree catches fewer of them.

That is why the pruner can now prune on recall or F1 instead of accuracy. On the real churn data I would prune on F1, because accuracy alone costs exactly the customers who leave.

## Project layout
    src/main/java/io/github/mobolajii/id3/
        Main.java          entry point
        io/                CSV reading and XML writing
        preprocess/        binning
        tree/              decision tree node
        util/              entropy, ID3 and split helpers
        postprocess/       cross-validation and pruning
    src/test/java/         JUnit tests

`Comparison.java` sits next to Main and prints the single tree, forest and pruning numbers.

## Credits
The CSV reader and the CSVAttribute interface come from the course starter code. The tree, binning, cross-validation, pruning and XML export are mine.

## License
MIT, see [LICENSE](LICENSE).

