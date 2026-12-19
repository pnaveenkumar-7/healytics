"""
Healytrix Real-Data Training Pipeline
======================================
Uses the 3 extracted datasets from data/ folder:

Dataset 1: medical_injury/Orthopedic.csv      (1,844 rows) — Orthopedic patient records
Dataset 2: medical_injury/Cleaned_Dataset.csv (3,419 rows) — Full medical dataset (orthopedic + neuro)
Dataset 3: medical_injury/Neurological.csv    (1,575 rows) — Neurological subset
Dataset 4: athlete_recovery/Athlete_Training_Recovery_Tracker_Dataset.csv (1,000 rows)
           → has: Injury_Risk, Recovery_Index, Fatigue_Level, Training_Intensity, Sleep_Hours

What this trains:
  Model 1 → NLP Injury Matcher      (still uses clinical query dataset — no NLP text in CSVs)
  Model 2 → Recovery Regressor      ← uses Athlete dataset (Recovery_Index as target proxy)
  Model 3 → Safety Classifier       ← uses Athlete dataset (Injury_Risk as class label)
  Model 4 → NEW: Patient Health Risk← uses Orthopedic+Cleaned dataset (COD pain/mobility scores)
"""

import os, sys, csv, random
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))

from sklearn.pipeline import Pipeline
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.ensemble import RandomForestRegressor, RandomForestClassifier, GradientBoostingClassifier
from sklearn.preprocessing import LabelEncoder, StandardScaler
from sklearn.compose import ColumnTransformer
from sklearn.impute import SimpleImputer
from sklearn.metrics import classification_report, mean_absolute_error, r2_score
from sklearn.model_selection import train_test_split, cross_val_score
import joblib

# ─────────────────────────────────────────────────────────
# Paths
# ─────────────────────────────────────────────────────────
ROOT         = os.path.dirname(os.path.dirname(os.path.dirname(__file__)))
# NLP training data lives in backend/data/; real datasets in project-root/data/
BACKEND_DATA = os.path.join(os.path.dirname(os.path.dirname(__file__)), "data")
REAL_DATA    = os.path.join(ROOT, "data")
ML_DIR       = os.path.dirname(__file__)
NLP_CSV      = os.path.join(BACKEND_DATA, "injury_nlp_dataset.csv")
ORTHOPEDIC   = os.path.join(REAL_DATA, "medical_injury", "Orthopedic.csv")
CLEANED      = os.path.join(REAL_DATA, "medical_injury", "Cleaned_Dataset.csv")
NEUROLOGICAL = os.path.join(REAL_DATA, "medical_injury", "Neurological.csv")
ATHLETE      = os.path.join(REAL_DATA, "athlete_recovery", "Athlete_Training_Recovery_Tracker_Dataset.csv")

random.seed(42)
np.random.seed(42)


def load_csv(path):
    """Load a CSV into list-of-dicts, stripping BOM and spaces from headers."""
    with open(path, encoding="utf-8-sig", errors="replace") as f:
        reader = csv.DictReader(f)
        # Strip whitespace from fieldnames
        reader.fieldnames = [h.strip() for h in reader.fieldnames]
        return list(reader)


def safe_float(val, default=0.0):
    try:
        return float(str(val).strip())
    except (ValueError, TypeError):
        return default


# ═════════════════════════════════════════════════════════
# MODEL 1: NLP Injury Intent Matcher (unchanged — NLP CSVs)
# ═════════════════════════════════════════════════════════
print("\n" + "="*60)
print("MODEL 1: Injury NLP Intent Matcher (TF-IDF + LogReg)")
print("="*60)

queries, labels = [], []
with open(NLP_CSV, encoding="utf-8") as f:
    for row in csv.DictReader(f):
        queries.append(row["query"])
        labels.append(row["injury_tag"])

X_train, X_test, y_train, y_test = train_test_split(queries, labels, test_size=0.2, random_state=42)

nlp_pipeline = Pipeline([
    ("tfidf", TfidfVectorizer(ngram_range=(1, 2), min_df=1, max_features=8000)),
    ("clf",   LogisticRegression(C=5.0, max_iter=1000, random_state=42, solver="lbfgs"))
])
nlp_pipeline.fit(X_train, y_train)
print(classification_report(y_test, nlp_pipeline.predict(X_test), zero_division=0))

nlp_path = os.path.join(ML_DIR, "trained_injury_nlp.joblib")
joblib.dump(nlp_pipeline, nlp_path)
print(f"✅ Saved → {nlp_path}")


# ═════════════════════════════════════════════════════════
# LOAD ATHLETE DATASET
# ═════════════════════════════════════════════════════════
print("\nLoading athlete recovery dataset...")
athlete_rows = load_csv(ATHLETE)
print(f"  → {len(athlete_rows)} rows loaded")
print(f"  Columns: {list(athlete_rows[0].keys())}")

# Verify columns
# Athlete_ID, Sport_Type, Training_Hours, Training_Intensity, Sleep_Hours,
# Nutrition_Score, Fatigue_Level, Recovery_Index, Performance_Score, Injury_Risk, Date

SPORT_MAP = {
    "Badminton": 0, "Athletics": 1, "Football": 2, "Basketball": 3,
    "Swimming": 4, "Cricket": 5, "Tennis": 6, "Cycling": 7,
    "Volleyball": 8, "Hockey": 9, "Rugby": 10, "Boxing": 11
}


def athlete_features(row):
    sport = SPORT_MAP.get(str(row.get("Sport_Type", "")).strip(), -1)
    return [
        sport,
        safe_float(row.get("Training_Hours")),
        safe_float(row.get("Training_Intensity")),
        safe_float(row.get("Sleep_Hours")),
        safe_float(row.get("Nutrition_Score")),
        safe_float(row.get("Fatigue_Level")),
        safe_float(row.get("Performance_Score")),
    ]


# ═════════════════════════════════════════════════════════
# MODEL 2: Recovery Index Regressor (from Athlete dataset)
# ═════════════════════════════════════════════════════════
print("\n" + "="*60)
print("MODEL 2: Recovery Timeline Regressor (Real Athlete Data)")
print("="*60)

Xr, yr = [], []
for row in athlete_rows:
    ri = safe_float(row.get("Recovery_Index"), None)
    if ri is None:
        continue
    feats = athlete_features(row)
    Xr.append(feats)
    yr.append(ri)

print(f"  Samples used: {len(Xr)}")
Xr_train, Xr_test, yr_train, yr_test = train_test_split(Xr, yr, test_size=0.2, random_state=42)

reg_pipe = Pipeline([
    ("imp",   SimpleImputer(strategy="mean")),
    ("scale", StandardScaler()),
    ("rfr",   RandomForestRegressor(n_estimators=200, max_depth=10, random_state=42, n_jobs=-1))
])
reg_pipe.fit(Xr_train, yr_train)
yr_pred = reg_pipe.predict(Xr_test)

print(f"  MAE : {mean_absolute_error(yr_test, yr_pred):.2f} recovery index points")
print(f"  R²  : {r2_score(yr_test, yr_pred):.3f}")
print(f"  CV R² (5-fold): {cross_val_score(reg_pipe, Xr, yr, cv=5, scoring='r2').mean():.3f}")

reg_path = os.path.join(ML_DIR, "trained_recovery_regressor.joblib")
joblib.dump(reg_pipe, reg_path)
print(f"✅ Saved → {reg_path}")


# ═════════════════════════════════════════════════════════
# MODEL 3: Injury Risk Safety Classifier (Athlete dataset)
# ═════════════════════════════════════════════════════════
print("\n" + "="*60)
print("MODEL 3: Exercise Safety / Injury Risk Classifier")
print("="*60)

Xs, ys_raw = [], []
for row in athlete_rows:
    risk = str(row.get("Injury_Risk", "")).strip()
    if not risk:
        continue
    feats = athlete_features(row)
    Xs.append(feats)
    ys_raw.append(risk)

# Map Injury_Risk values to Healytrix safety levels
RISK_TO_SAFETY = {
    "High":   "Rest/Ice",
    "Medium": "Gentle Mobility",
    "Low":    "Active Strengthening",
}
ys = [RISK_TO_SAFETY.get(r, "Gentle Mobility") for r in ys_raw]

print(f"  Samples used: {len(Xs)}")
print(f"  Class distribution: { {k: ys.count(k) for k in set(ys)} }")

Xs_train, Xs_test, ys_train, ys_test = train_test_split(Xs, ys, test_size=0.2, random_state=42, stratify=ys)

safety_pipe = Pipeline([
    ("imp",   SimpleImputer(strategy="mean")),
    ("scale", StandardScaler()),
    ("clf",   GradientBoostingClassifier(n_estimators=200, max_depth=4, learning_rate=0.1, random_state=42))
])
safety_pipe.fit(Xs_train, ys_train)
print(classification_report(ys_test, safety_pipe.predict(Xs_test), zero_division=0))

safety_path = os.path.join(ML_DIR, "trained_safety_classifier.joblib")
joblib.dump(safety_pipe, safety_path)
print(f"✅ Saved → {safety_path}")


# ═════════════════════════════════════════════════════════
# MODEL 4 (BONUS): Patient Health Risk from Real Clinical Data
#   Uses COD_26 (mobility/function score) + COD_25 (pain days)
#   + Age + Sex + Orthopedic disease flags
#   Target: predict COD_26_1 (overall function %) as regression
# ═════════════════════════════════════════════════════════
print("\n" + "="*60)
print("MODEL 4 (BONUS): Patient Recovery Score (Clinical CSV Data)")
print("="*60)

# Use Cleaned_Dataset.csv (3,419 rows — largest cleaned dataset)
cleaned_rows = load_csv(CLEANED)
print(f"  Loaded Cleaned_Dataset.csv: {len(cleaned_rows)} rows")

# Features: Age, Sex, disease flags (COD_11..COD_23 health/sick), pain level (COD_25_1..11)
# Target:   COD_26_1 = function/mobility score after treatment (0–100)

Xc, yc = [], []
for row in cleaned_rows:
    target = safe_float(row.get("COD_26_1"), None)
    if target is None or str(row.get("COD_26_1","")).strip() == "":
        continue
    feats = [
        safe_float(row.get("Sex")),
        safe_float(row.get("Age")),
        # Comorbidity flags (COD_11 to COD_23)
        safe_float(row.get("COD_11_healthy_sick")),
        safe_float(row.get("COD_12_healthy_sick")),
        safe_float(row.get("COD_13_healthy_sick")),
        safe_float(row.get("COD_14_healthy_sick")),
        safe_float(row.get("COD_15_healthy_sick")),
        safe_float(row.get("COD_16_healthy_sick")),
        safe_float(row.get("COD_17_healthy_sick")),
        safe_float(row.get("COD_18_healthy_sick")),
        safe_float(row.get("COD_19_healthy_sick")),
        safe_float(row.get("COD_20_healthy_sick")),
        safe_float(row.get("COD_21_healthy_sick")),
        safe_float(row.get("COD_22_healthy_sick")),
        safe_float(row.get("COD_23_healthy_sick")),
        # Pain/symptom scores at admission
        safe_float(row.get("COD_25_1")),   # Pain score
        safe_float(row.get("COD_25_2")),
        safe_float(row.get("COD_25_3")),
        safe_float(row.get("COD_25_4")),
        safe_float(row.get("COD_25_5")),
        safe_float(row.get("COD_25")),     # Total days hospitalized/rehab
        # Marital/education (psychosocial)
        safe_float(row.get("MaritalStatus_alone")),
        safe_float(row.get("LevelOfEducation_high")),
    ]
    Xc.append(feats)
    yc.append(target)

print(f"  Usable rows: {len(Xc)}  |  Target range: {min(yc):.1f}–{max(yc):.1f}")

Xc_train, Xc_test, yc_train, yc_test = train_test_split(Xc, yc, test_size=0.2, random_state=42)

clinical_pipe = Pipeline([
    ("imp",   SimpleImputer(strategy="median")),
    ("scale", StandardScaler()),
    ("rfr",   RandomForestRegressor(n_estimators=300, max_depth=12, min_samples_leaf=5, random_state=42, n_jobs=-1))
])
clinical_pipe.fit(Xc_train, yc_train)
yc_pred = clinical_pipe.predict(Xc_test)
print(f"  MAE : {mean_absolute_error(yc_test, yc_pred):.2f} function score points")
print(f"  R²  : {r2_score(yc_test, yc_pred):.3f}")

clinical_path = os.path.join(ML_DIR, "trained_clinical_health_model.joblib")
joblib.dump(clinical_pipe, clinical_path)
print(f"✅ Saved → {clinical_path}")


# ═════════════════════════════════════════════════════════
# Summary
# ═════════════════════════════════════════════════════════
print("\n" + "="*60)
print("🎉 ALL MODELS TRAINED ON REAL DATA")
print("="*60)
print(f"  1. {os.path.basename(nlp_path):<45} ← 200-row clinical NLP queries")
print(f"  2. {os.path.basename(reg_path):<45} ← 1,000-row athlete Recovery_Index")
print(f"  3. {os.path.basename(safety_path):<45} ← 1,000-row athlete Injury_Risk")
print(f"  4. {os.path.basename(clinical_path):<45} ← 3,419-row patient clinical outcomes")
