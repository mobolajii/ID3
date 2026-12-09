# ID3 Decision Tree

My Java implementation of the ID3 decision tree algorithm. It reads a CSV file, bins the continuous attributes, builds a tree with information gain, tests it with cross-validation, prunes it and writes the tree to XML.

I built it for a uni course in 2022, but now expanding it for fun. 

## What is ID3?
ID3 (Iterative Dichotomiser 3, Ross Quinlan, 1986) is an algorithm that learns a decision tree from example data. A decision tree is a chain of questions about the attributes of one row, like "Is the age above 46?", and every answer leads to the next question until a leaf gives the class, here "customer leaves" or "customer stays".

The algorithm builds the tree top down:

1. Take all training rows. If they all have the same class, make a leaf with that class and stop.
2. Otherwise pick the attribute that separates the classes best. "Best" is measured with entropy and information gain.
3. Make one branch for every value of that attribute and hand each branch the rows with that value.
4. Repeat from step 1 in every branch. If no attributes are left or a branch has no rows, make a leaf with the most common class.

**Entropy** says how mixed the classes are. A group with only one class has entropy 0, a 50/50 group has the highest entropy (1 for two classes). It is `-sum(p * log2(p))` over the class shares `p`.

**Information gain** is the entropy before a split minus the weighted entropy of the groups after it. The attribute with the highest gain removes the most uncertainty, so ID3 asks about that one first.

ID3 only works with categorical attributes, that is why the continuous columns are cut into 4 bins first. It also keeps splitting until the training rows are pure, so the tree fits the training data too closely (overfitting). Reduced error pruning cuts branches that do not help on separate pruning data, and the random forest uses many trees that vote.

## Tree printout
After training, `Main` prints the pruned tree as text, one line per branch. Every question is an attribute with a question mark, the lines below it are its values, and the leaves show the class (`Exited = 1` means the customer leaves). This is the start of the output on the sample file:

    Age?
    ├─ kleiner oder gleich 33.75 → CreditScore?
    │   ├─ kleiner oder gleich 512.5 → Exited = 0
    │   ├─ mehr als 737.5 → Balance?
    │   │   ├─ kleiner oder gleich 49967.46 → Geography?
    │   │   │   ├─ France → Exited = 1
    │   │   │   ├─ Germany → Exited = 0
    │   │   │   └─ Spain → Exited = 0
    │   │   ├─ mehr als 149902.37 → Exited = 1
    ...
    ├─ mehr als 59.25 → Exited = 1

The code is in `TreePrinter`. The bin labels are German like the rest of the output.

## What it does
- Reads semicolon-separated CSV files
- Bins continuous attributes (4 bins)
- Builds the tree with entropy and information gain
- Splits the data into training (50 percent), pruning (20 percent) and test (30 percent)
- Cross-validation with accuracy, precision and recall
- Reduced error pruning, on accuracy, recall or F1
- Random forest on bootstrap samples with majority vote
- Small REST service that predicts churn for one customer and shows the decision path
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

There are JUnit tests for the entropy and information gain, splitting the data, binning, building the tree, the performance numbers, the forest, the pruning metrics, loading the data and the decision path of the service.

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
        rest/              small churn REST service
    src/test/java/         JUnit tests
    compare_sklearn.py     comparison with the scikit-learn decision tree

## REST service
A small HTTP service (only the JDK, no framework) that answers if a customer churns and shows the path through the tree as the reason:

    mvn compile
    java -cp target/classes io.github.mobolajii.id3.rest.ChurnServer src/main/resources/churn_sample.csv 8080

    curl "http://localhost:8080/churn?CreditScore=631&Geography=Germany&Gender=Male&Age=49&Tenure=8&Balance=0&NumOfProducts=3&HasCrCard=1&IsActiveMember=0&EstimatedSalary=31471.6"

answers for example

    {"churn":"1","path":["Age = zwischen 46.5und 59.25","IsActiveMember = 0","NumOfProducts = 3","Tenure = mehr als 7.5","HasCrCard = 1"]}

The continuous values are binned with the same intervals as the training data, the bin labels are still in German like the rest of the output.

## Comparison with scikit-learn
`compare_sklearn.py` trains the decision tree from scikit-learn on the same sample data, with the same binning and the same split (needs `pip install pandas scikit-learn`):

| | Accuracy | Precision | Recall | Nodes |
|---|---|---|---|---|
| My ID3 (Java) | 0.60 | 0.59 | 0.67 | 160 |
| scikit-learn | 0.71 | 0.70 | 0.73 | 111 |

scikit-learn is clearly better on this data. Their tree has a stopping criterion, mine just splits until the information gain is gone, so mine gets big and specific to the training rows.

## Credits
The CSV reader and the CSVAttribute interface come from the course starter code. The tree, binning, cross-validation, pruning and XML export are mine.

## License
MIT, see [LICENSE](LICENSE).

