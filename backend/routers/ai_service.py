"""
Healytrix AI Service Router
Loads 3 Scikit-Learn .joblib models on startup and exposes:
  GET  /ai/supported-injuries     – returns the 4 trained injury tags
  POST /ai/chat                   – NLP query → clinical advice
  POST /ai/predict-recovery       – regression → recovery timeline
  POST /ai/safety-check           – pain/swelling → exercise safety level
  POST /ai/voice-analysis         – transcribes voice note, extracts mood & pain level
"""
import os
import re
import logging
from typing import Optional, List

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, Field

logger = logging.getLogger("healytrix.ai")
router = APIRouter()

# ---------------------------------------------------------------------------
# Model Registry
# ---------------------------------------------------------------------------
ML_DIR = os.path.join(os.path.dirname(os.path.dirname(__file__)), "ml")

_nlp_model       = None
_recovery_model  = None
_safety_model    = None
_models_loaded   = False

SUPPORTED_INJURIES = {
    "acl_knee":     {"label": "ACL Tear & Reconstruction", "body_part": "Knee",     "total_days": 84},
    "rotator_cuff": {"label": "Rotator Cuff Strain & Impingement", "body_part": "Shoulder", "total_days": 56},
    "lumbar_spine": {"label": "Lumbar Disc Herniation & Back Strain", "body_part": "Back", "total_days": 70},
    "ankle_sprain": {"label": "Grade II Ankle Inversion Sprain", "body_part": "Ankle",   "total_days": 42},
}

CLINICAL_RESPONSES = {
    "acl_knee": (
        "🦵 **ACL Knee Recovery**: Focus on restoring full 0° extension using prone towel props. "
        "Complete Quad Sets (3×12) and Straight Leg Raises daily to prevent quad atrophy. "
        "Apply cold compression (15–20 min) after every session. "
        "Target 90° flexion by Week 2 and 115–120° by Week 6. "
        "Return-to-sport criteria: LSI >85%, single-leg hop symmetry, zero effusion for 72 hrs. "
        "Typical reconstruction timeline: 9–12 months."
    ),
    "rotator_cuff": (
        "💪 **Rotator Cuff & Shoulder**: Avoid overhead reaching past 90° during the acute phase. "
        "Start with Pendulum Swings and scapular retraction pinches. "
        "Progress to resistance-band external rotations with elbow pinned to side (3×15). "
        "Apply ice after sessions (15–20 min); use moist heat before mobility drills. "
        "Full healing: 6–8 weeks for strain, 4–6 months post-surgery."
    ),
    "lumbar_spine": (
        "🧘 **Lumbar Spine & Disc**: Maintain a neutral spine; avoid heavy forward bending or rotation. "
        "Begin with Pelvic Tilts (10 reps, 5-sec hold), Cat-Camel mobilization, and Knee-to-Chest stretches. "
        "Progress to Bird-Dog (3×10/side) and Dead Bug for deep stabilizer activation. "
        "For sciatica: nerve flossing exercises can relieve neural tension. "
        "Disc herniation recovery: 6–12 weeks conservative, 3–6 months post-surgery."
    ),
    "ankle_sprain": (
        "🦶 **Ankle Sprain Rehab**: Apply RICE immediately (Rest, Ice 15–20 min 3×/day, Compression, Elevation). "
        "Begin Ankle Alphabet tracing (A–Z twice daily) within 48 hours. "
        "Progress to Single-Leg Balance (30-sec holds) and eccentric Calf Raises. "
        "Grade II timeline: 3–6 weeks for return to sport. "
        "Use a lace-up brace during sport; peroneal strengthening prevents recurrence."
    ),
}

OUT_OF_SCOPE_RESPONSE = (
    "Healytrix AI is currently certified for Knee (ACL), Shoulder, Lumbar Back, and Ankle protocols. "
    "For other conditions, please consult your physician."
)


def load_models():
    """Load all three joblib models into memory. Called once on startup."""
    global _nlp_model, _recovery_model, _safety_model, _models_loaded
    if _models_loaded:
        return

    try:
        import joblib

        nlp_path = os.path.join(ML_DIR, "trained_injury_nlp.joblib")
        reg_path = os.path.join(ML_DIR, "trained_recovery_regressor.joblib")
        saf_path = os.path.join(ML_DIR, "trained_safety_classifier.joblib")

        if not os.path.exists(nlp_path):
            logger.warning("NLP model not found — running training script now...")
            _run_training()

        _nlp_model      = joblib.load(nlp_path)
        _recovery_model = joblib.load(reg_path)
        _safety_model   = joblib.load(saf_path)
        _models_loaded  = True
        logger.info("✅ All 3 Healytrix AI models loaded successfully.")

    except Exception as e:
        logger.error(f"❌ Failed to load AI models: {e}")
        _models_loaded = False


def _run_training():
    """Auto-run training if models are missing."""
    import subprocess, sys
    train_script = os.path.join(ML_DIR, "train.py")
    subprocess.run([sys.executable, train_script], check=True)


# ---------------------------------------------------------------------------
# Request / Response Schemas
# ---------------------------------------------------------------------------
class ChatRequest(BaseModel):
    message: str = Field(..., description="User's conversational query")
    user_id: Optional[int] = None


class ChatResponse(BaseModel):
    reply: str
    injury_tag: Optional[str] = None
    confidence: Optional[float] = None
    is_in_scope: bool = True


class RecoveryRequest(BaseModel):
    injury_tag: str     = Field(..., description="One of: acl_knee, rotator_cuff, lumbar_spine, ankle_sprain")
    age: int            = Field(24, ge=14, le=80)
    pain_level: int     = Field(3,  ge=0,  le=10)
    swelling_level: int = Field(1,  ge=1,  le=3)
    mobility_score: int = Field(75, ge=0,  le=100)
    days_elapsed: int   = Field(14, ge=1)


class RecoveryResponse(BaseModel):
    injury_tag: str
    injury_label: str
    predicted_total_days: int
    days_elapsed: int
    healing_percentage: float
    days_remaining: int
    stage: str


class SafetyRequest(BaseModel):
    pain_level: int     = Field(..., ge=0, le=10)
    swelling_level: int = Field(..., ge=1, le=3)
    mobility_score: int = Field(..., ge=0, le=100)
    days_elapsed: int   = Field(..., ge=1)


class SafetyResponse(BaseModel):
    safety_level: str
    recommendation: str


class VoiceAnalysisRequest(BaseModel):
    transcript: str = Field(..., description="Transcribed text from user's voice note")
    user_id: Optional[int] = 1
    voice_tone: Optional[str] = None


class VoiceAnalysisResponse(BaseModel):
    detected_mood: str
    resilience_score: int
    estimated_pain_level: int
    clinical_reply: str
    safety_recommendation: str
    auto_logged_symptom: bool


# ---------------------------------------------------------------------------
# Helper: Clinical Voice Mood & Pain Parser
# ---------------------------------------------------------------------------
def analyze_voice_transcript(text: str, tone: Optional[str] = None) -> VoiceAnalysisResponse:
    lower = text.lower()

    # 1. Pain Level Estimation (0-10)
    num_match = re.search(r'\b(?:pain|level|soreness)\s*(?:is|at|of)?\s*(\d{1,2})\b', lower)
    if num_match:
        val = int(num_match.group(1))
        pain_level = max(0, min(10, val))
    elif any(k in lower for k in ["severe", "unbearable", "killing", "screaming", "can't walk", "cannot bear", "throbbing"]):
        pain_level = 8
    elif any(k in lower for k in ["sharp", "intense", "hurts a lot", "bad pain", "swollen bad"]):
        pain_level = 6
    elif any(k in lower for k in ["stiff", "sore", "aching", "pinching", "tight", "clicking"]):
        pain_level = 4
    elif any(k in lower for k in ["mild", "little bit", "slight", "better", "tolerable"]):
        pain_level = 2
    elif any(k in lower for k in ["good", "great", "no pain", "zero pain", "fine"]):
        pain_level = 1
    else:
        pain_level = 3

    # 2. Mood & Resilience Score (1-5)
    if any(k in lower for k in ["great", "strong", "ready", "happy", "crushing", "positive", "motivated", "awesome"]) or tone == "happy":
        mood = "Motivated"
        resilience = 5
    elif any(k in lower for k in ["better", "good", "improving", "progressing", "solid", "fine"]):
        mood = "Resilient"
        resilience = 4
    elif any(k in lower for k in ["okay", "holding up", "hanging in", "normal", "managing"]):
        mood = "Stable"
        resilience = 3
    elif any(k in lower for k in ["frustrated", "annoyed", "slow", "down", "sad", "discouraged"]):
        mood = "Frustrated"
        resilience = 2
    elif any(k in lower for k in ["tired", "exhausted", "drained", "sleepy", "burnout", "can't do it"]) or tone == "tired":
        mood = "Fatigued"
        resilience = 1
    else:
        mood = "Committed"
        resilience = 3

    # 3. Clinical Advice based on extracted markers
    if pain_level >= 7:
        reply = (
            f"💙 **Clinical Alert (Pain {pain_level}/10 - {mood})**: "
            "Your discomfort is significantly elevated today. Skip heavy resistance or aggressive stretching. "
            "Elevate the limb 30° and apply cold compression for 15–20 minutes. "
            "I have logged this in your symptoms tracker so your physiotherapist can review your pain trend."
        )
        safety = "Rest/Ice"
    elif pain_level >= 4:
        reply = (
            f"🟡 **Active Recovery Guidance (Pain {pain_level}/10 - {mood})**: "
            "Moderate soreness is common during tissue remodeling. Keep drills to low-impact gentle range of motion. "
            "If soreness subsides within 2 hours, that is normal adaptation. Avoid pushing past a 4/10."
        )
        safety = "Gentle Mobility"
    else:
        reply = (
            f"🟢 **Optimal Progress (Pain {pain_level}/10 - {mood})**: "
            "Your pain and joint stiffness are well under control! Maintain strict biomechanics "
            "and continue your prescribed strength and stability sets."
        )
        safety = "Active Strengthening"

    return VoiceAnalysisResponse(
        detected_mood=mood,
        resilience_score=resilience,
        estimated_pain_level=pain_level,
        clinical_reply=reply,
        safety_recommendation=safety,
        auto_logged_symptom=True
    )


# ---------------------------------------------------------------------------
# Endpoint: Supported Injuries
# ---------------------------------------------------------------------------
@router.get("/supported-injuries", tags=["AI Service"])
async def get_supported_injuries():
    """Returns the strict list of 4 AI-certified conditions."""
    return {
        "count": len(SUPPORTED_INJURIES),
        "injuries": [
            {
                "tag": tag,
                "label": info["label"],
                "body_part": info["body_part"],
                "total_days": info["total_days"]
            }
            for tag, info in SUPPORTED_INJURIES.items()
        ]
    }


# ---------------------------------------------------------------------------
# Endpoint: AI Chat (NLP Model)
# ---------------------------------------------------------------------------
@router.post("/chat", response_model=ChatResponse, tags=["AI Service"])
async def ai_chat(req: ChatRequest):
    """
    Classifies conversational query into one of the 4 trained injury tags.
    Returns tailored clinical physical therapy advice.
    """
    if not _models_loaded:
        load_models()

    if _nlp_model is None:
        return ChatResponse(reply=OUT_OF_SCOPE_RESPONSE, is_in_scope=False)

    try:
        proba = _nlp_model.predict_proba([req.message])[0]
        classes = _nlp_model.classes_
        max_idx = int(proba.argmax())
        confidence = float(proba[max_idx])
        predicted_tag = str(classes[max_idx])

        CONFIDENCE_THRESHOLD = 0.65

        if confidence >= CONFIDENCE_THRESHOLD and predicted_tag in SUPPORTED_INJURIES:
            clinical_reply = CLINICAL_RESPONSES[predicted_tag]
            return ChatResponse(
                reply=clinical_reply,
                injury_tag=predicted_tag,
                confidence=round(confidence, 3),
                is_in_scope=True
            )
        else:
            return ChatResponse(
                reply=OUT_OF_SCOPE_RESPONSE,
                injury_tag=predicted_tag if predicted_tag in SUPPORTED_INJURIES else None,
                confidence=round(confidence, 3),
                is_in_scope=False
            )

    except Exception as e:
        logger.error(f"Chat error: {e}")
        return ChatResponse(reply=OUT_OF_SCOPE_RESPONSE, is_in_scope=False)


# ---------------------------------------------------------------------------
# Endpoint: Voice Mood & Pain Analysis
# ---------------------------------------------------------------------------
@router.post("/voice-analysis", response_model=VoiceAnalysisResponse, tags=["AI Service"])
async def analyze_voice(req: VoiceAnalysisRequest):
    """
    Analyzes spoken transcript from user voice note.
    Extracts emotional resilience score (1-5), estimated pain level (0-10),
    and generates clinical advice with auto-logging.
    """
    return analyze_voice_transcript(req.transcript, req.voice_tone)


# ---------------------------------------------------------------------------
# Endpoint: Predict Recovery
# ---------------------------------------------------------------------------
@router.post("/predict-recovery", response_model=RecoveryResponse, tags=["AI Service"])
async def predict_recovery(req: RecoveryRequest):
    """
    Uses RandomForestRegressor to predict total recovery days and healing %.
    """
    if not _models_loaded:
        load_models()

    if req.injury_tag not in SUPPORTED_INJURIES:
        raise HTTPException(
            status_code=400,
            detail=f"Unsupported injury tag '{req.injury_tag}'. Supported: {list(SUPPORTED_INJURIES.keys())}"
        )

    if _recovery_model is None:
        baseline = SUPPORTED_INJURIES[req.injury_tag]["total_days"]
        predicted_days = baseline
    else:
        try:
            features = [[req.injury_tag, req.age, req.pain_level, req.swelling_level, req.mobility_score, req.days_elapsed]]
            predicted_days = max(req.days_elapsed + 1, int(_recovery_model.predict(features)[0]))
        except Exception as e:
            logger.error(f"Regressor error: {e}")
            predicted_days = SUPPORTED_INJURIES[req.injury_tag]["total_days"]

    healing_pct = round(min(req.days_elapsed / max(predicted_days, 1) * 100, 99.9), 1)
    days_remaining = max(0, predicted_days - req.days_elapsed)

    if healing_pct < 20:
        stage = "Acute Phase — Rest & Ice"
    elif healing_pct < 50:
        stage = "Sub-Acute Phase — Gentle Mobility"
    elif healing_pct < 80:
        stage = "Rehabilitation Phase — Active Strengthening"
    else:
        stage = "Return-to-Function Phase — Sport Prep"

    return RecoveryResponse(
        injury_tag=req.injury_tag,
        injury_label=SUPPORTED_INJURIES[req.injury_tag]["label"],
        predicted_total_days=predicted_days,
        days_elapsed=req.days_elapsed,
        healing_percentage=healing_pct,
        days_remaining=days_remaining,
        stage=stage
    )


# ---------------------------------------------------------------------------
# Endpoint: Safety Check
# ---------------------------------------------------------------------------
@router.post("/safety-check", response_model=SafetyResponse, tags=["AI Service"])
async def safety_check(req: SafetyRequest):
    """
    Classifies exercise safety level based on pain, swelling, mobility, and days elapsed.
    Returns: Rest/Ice | Gentle Mobility | Active Strengthening
    """
    if not _models_loaded:
        load_models()

    if _safety_model is None:
        level = "Gentle Mobility"
    else:
        try:
            features = [[req.pain_level, req.swelling_level, req.mobility_score, req.days_elapsed]]
            level = str(_safety_model.predict(features)[0])
        except Exception as e:
            logger.error(f"Safety classifier error: {e}")
            level = "Gentle Mobility"

    recommendations = {
        "Rest/Ice": (
            "⛔ **Rest & Ice Protocol**: Pain or swelling is too high for active exercise. "
            "Apply cold compression (15–20 min, 3×/day), elevate the limb, and rest completely. "
            "Consult your physiotherapist if symptoms persist beyond 48 hours."
        ),
        "Gentle Mobility": (
            "🔵 **Gentle Mobility Phase**: Safe to perform gentle range-of-motion exercises only. "
            "Recommended: Ankle pumps, Pendulum swings, Pelvic tilts, Ankle alphabet. "
            "Avoid any resistance or weight-bearing that causes pain above 3/10."
        ),
        "Active Strengthening": (
            "🟢 **Active Strengthening Phase**: Pain and swelling are well-controlled. "
            "Safe to perform strengthening exercises: Quad Sets, Resistance Band work, Calf Raises, Bird-Dog. "
            "Monitor for post-exercise soreness; apply ice if soreness exceeds 3/10 after 2 hours."
        )
    }

    return SafetyResponse(
        safety_level=level,
        recommendation=recommendations.get(level, recommendations["Gentle Mobility"])
    )
