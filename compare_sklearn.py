# Compares my Java ID3 with the decision tree from scikit-learn on the same data.
# Uses the same 50/50 split as the Java program, without shuffling.
import pandas as pd
from sklearn.tree import DecisionTreeClassifier
from sklearn.metrics import accuracy_score, precision_score, recall_score

df = pd.read_csv("src/main/resources/churn_sample.csv", sep=";").dropna()

# same binning as the Java program: 4 bins on the continuous columns
for column in ["CreditScore", "Age", "Tenure", "Balance", "EstimatedSalary"]:
    df[column] = pd.cut(df[column], bins=4).astype(str)

# trees need numbers, so the categories get codes
for column in ["Geography", "Gender", "NumOfProducts", "HasCrCard", "IsActiveMember"]:
    df[column] = df[column].astype("category").cat.codes
for column in ["CreditScore", "Age", "Tenure", "Balance", "EstimatedSalary"]:
    df[column] = df[column].astype("category").cat.codes

X = df.drop("Exited", axis=1)
y = df["Exited"]

# same split as the Java program: first half for training, last 30 percent for testing
half = len(df) // 2
test_start = half + int((len(df) - half) * 0.4)
X_train, X_test = X[:half], X[test_start:]
y_train, y_test = y[:half], y[test_start:]

tree = DecisionTreeClassifier(criterion="entropy", random_state=42)
tree.fit(X_train, y_train)
predicted = tree.predict(X_test)

print("scikit-learn DecisionTree:")
print("Accuracy:", round(accuracy_score(y_test, predicted), 4))
print("Precision:", round(precision_score(y_test, predicted), 4))
print("Recall:", round(recall_score(y_test, predicted), 4))
print("Nodes:", tree.tree_.node_count)
