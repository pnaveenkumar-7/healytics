"""
Healytrix Scikit-Learn 3-in-1 Model Training Script
Trains and saves:
  1. trained_injury_nlp.joblib      – TF-IDF + Logistic Regression NLP classifier
  2. trained_recovery_regressor.joblib – OneHotEncoder + RandomForestRegressor
  3. trained_safety_classifier.joblib  – Pain/Swelling → Exercise Safety level
"""
import os
import sys
import csv
import random

# Ensure parent directory is importable
sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))

import numpy as np
from sklearn.pipeline import Pipeline
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.ensemble import RandomForestRegressor, RandomForestClassifier
from sklearn.preprocessing import OneHotEncoder, LabelEncoder
from sklearn.compose import ColumnTransformer
from sklearn.metrics import classification_report, mean_absolute_error
from sklearn.model_selection import train_test_split
import joblib

MODELS_DIR = os.path.dirname(__file__)
DATA_DIR = os.path.join(os.path.dirname(MODELS_DIR), "data")

SUPPORTED_INJURIES = ["acl_knee", "rotator_cuff", "lumbar_spine", "ankle_sprain"]

# ---------------------------------------------------------------------------
# Step 0: Generate datasets if missing
# ---------------------------------------------------------------------------
nlp_csv = os.path.join(DATA_DIR, "injury_nlp_dataset.csv")
metrics_csv = os.path.join(DATA_DIR, "recovery_metrics_dataset.csv")

if not os.path.exists(nlp_csv) or not os.path.exists(metrics_csv):
    print("Generating datasets first...")
    gen_script = os.path.join(DATA_DIR, "generate_datasets.py")
    exec(open(gen_script).read())

# ---------------------------------------------------------------------------
# Model 1: Injury & Intent NLP Matcher
# ---------------------------------------------------------------------------
print("\n--- Training Model 1: Injury NLP Matcher ---")

queries, labels = [], []
with open(nlp_csv, encoding="utf-8") as f:
    for row in csv.DictReader(f):
        queries.append(row["query"])
        labels.append(row["injury_tag"])

X_train, X_test, y_train, y_test = train_test_split(queries, labels, test_size=0.2, random_state=42)

nlp_pipeline = Pipeline([
    ("tfidf", TfidfVectorizer(ngram_range=(1, 2), min_df=1, max_features=5000)),
    ("clf", LogisticRegression(C=5.0, max_iter=500, random_state=42))
])
nlp_pipeline.fit(X_train, y_train)
y_pred = nlp_pipeline.predict(X_test)
print(classification_report(y_test, y_pred, labels=SUPPORTED_INJURIES, zero_division=0))

nlp_model_path = os.path.join(MODELS_DIR, "trained_injury_nlp.joblib")
joblib.dump(nlp_pipeline, nlp_model_path)
print(f"✅ Saved: {nlp_model_path}")

# ---------------------------------------------------------------------------
# Model 2: Recovery Timeline Regressor
# ---------------------------------------------------------------------------
print("\n--- Training Model 2: Recovery Timeline Regressor ---")

rows = []
with open(metrics_csv, encoding="utf-8") as f:
    for row in csv.DictReader(f):
        rows.append({
            "injury_tag": row["injury_tag"],
            "age": float(row["age"]),
            "pain": float(row["pain_level_0_10"]),
            "swelling": float(row["swelling_level_1_3"]),
            "mobility": float(row["mobility_score_0_100"]),
            "days_elapsed": float(row["days_elapsed"]),
            "expected_recovery_days": float(row["expected_recovery_days"])
        })

random.shuffle(rows)
X_reg = [[r["injury_tag"], r["age"], r["pain"], r["swelling"], r["mobility"], r["days_elapsed"]] for r in rows]
y_reg = [r["expected_recovery_days"] for r in rows]

X_train_r, X_test_r, y_train_r, y_test_r = train_test_split(X_reg, y_reg, test_size=0.2, random_state=42)

# Encode injury_tag with OneHotEncoder, rest are numeric
preprocessor = ColumnTransformer(transformers=[
    ("injury_ohe", OneHotEncoder(handle_unknown="ignore", sparse_output=False), [0]),
], remainder="passthrough")

regressor_pipeline = Pipeline([
    ("pre", preprocessor),
    ("rfr", RandomForestRegressor(n_estimators=100, random_state=42, n_jobs=-1))
])
regressor_pipeline.fit(X_train_r, y_train_r)
y_pred_r = regressor_pipeline.predict(X_test_r)
mae = mean_absolute_error(y_test_r, y_pred_r)
print(f"MAE on test set: {mae:.1f} days")

reg_model_path = os.path.join(MODELS_DIR, "trained_recovery_regressor.joblib")
joblib.dump(regressor_pipeline, reg_model_path)
print(f"✅ Saved: {reg_model_path}")

# ---------------------------------------------------------------------------
# Model 3: Exercise Safety Classifier
# ---------------------------------------------------------------------------
print("\n--- Training Model 3: Exercise Safety Classifier ---")

SAFETY_LABELS = ["Rest/Ice", "Gentle Mobility", "Active Strengthening"]

# Generate synthetic safety training data from medical rules
random.seed(42)
safety_X, safety_y = [], []

for _ in range(1500):
    pain = random.randint(0, 10)
    swelling = random.randint(1, 3)
    mobility = random.randint(0, 100)
    days = random.randint(0, 90)

    # Clinically grounded safety rules
    if pain >= 7 or swelling == 3 or days <= 2:
        label = "Rest/Ice"
    elif pain >= 4 or swelling == 2 or mobility < 40:
        label = "Gentle Mobility"
    else:
        label = "Active Strengthening"

    # Add slight noise for realism
    if random.random() < 0.05:
        label = random.choice(SAFETY_LABELS)

    safety_X.append([pain, swelling, mobility, days])
    safety_y.append(label)

Xs_train, Xs_test, ys_train, ys_test = train_test_split(safety_X, safety_y, test_size=0.2, random_state=42)

safety_clf = RandomForestClassifier(n_estimators=100, random_state=42, n_jobs=-1)
safety_clf.fit(Xs_train, ys_train)
ys_pred = safety_clf.predict(Xs_test)
print(classification_report(ys_test, ys_pred, labels=SAFETY_LABELS, zero_division=0))

safety_model_path = os.path.join(MODELS_DIR, "trained_safety_classifier.joblib")
joblib.dump(safety_clf, safety_model_path)
print(f"✅ Saved: {safety_model_path}")

print("\n🎉 All 3 models trained and saved to backend/ml/")
print(f"  • {nlp_model_path}")
print(f"  • {reg_model_path}")
print(f"  • {safety_model_path}")
