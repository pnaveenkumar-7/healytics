import random
import re
from datetime import datetime
from fastapi import APIRouter
from pydantic import BaseModel
try:
    from ..db import get_connection
except (ImportError, ValueError):
    from db import get_connection

router = APIRouter()

class VoiceEmotionLog(BaseModel):
    user_id: int = 1
    file_url: str = "voice_recording_001.wav"
    emotion_result: str = "Okay"  # Good | Okay | Bad | Happy | Tired

class AICoachChatMessage(BaseModel):
    user_id: int = 1
    message: str
    voice_tone: str | None = None

MOTIVATION_QUOTES = [
    "💙 Pain is temporary, strength is forever. Every repetition repairs your biomechanical chain.",
    "🌙 Rest is an active component of neuromuscular recovery. Deep sleep drives tissue collagen synthesis.",
    "🌟 Celebrate every degree of mobility gained today. Consistent micro-progress leads to macro-recovery.",
    "💪 You are stronger than your setback. Show up for your joint stability drills with patience.",
    "🎯 Rebuilding ligament and tendon confidence takes biological time—trust your structured timeline.",
    "🌈 Neuroplastic adaptation happens through repetition. Keep your form strict and controlled!"
]

def generate_clinical_coach_response(message: str, voice_tone: str | None = None) -> str:
    txt = message.lower()
    voice = (voice_tone or "").lower()

    # 1. Ice vs Heat protocols
    if any(k in txt for k in ["ice", "heat", "cold compression", "heating pad", "warm"]):
        if "when" in txt or "should i" in txt or "vs" in txt or "or" in txt or "better" in txt:
            return (
                "❄️ vs 🔥 **Cryotherapy vs. Thermotherapy Protocol**:\n\n"
                "• **Use ICE (15–20 mins)**: For acute soreness, post-exercise inflammation, or noticeable swelling. "
                "Always wrap ice in a thin towel—never apply directly to bare skin.\n"
                "• **Use HEAT (15–20 mins)**: Before mobility drills or when dealing with chronic muscular stiffness. "
                "Heat increases tissue pliability and micro-vascular perfusion.\n"
                "• *Clinical Rule*: If the joint is warm, red, or visibly puffy, choose **ICE**, not heat."
            )
        elif "ice" in txt:
            return "❄️ **Cold Compression Guidance**: Apply ice for 15-20 minutes every 2-3 hours during active flare-ups. Pair with limb elevation above heart level to assist lymphatic clearance."
        else:
            return "🔥 **Thermotherapy Guidance**: Apply moist heat for 15 minutes before your mobility routine to relax tight peri-articular musculature. Avoid heat if the joint is actively swollen."

    # 2. Swelling, Effusion, Puffy Joint
    if any(k in txt for k in ["swell", "swollen", "effusion", "puffy", "fluid"]):
        return (
            "🧊 **Joint Effusion & Swelling Management**:\n\n"
            "1. **P.O.L.I.C.E. Framework**: Protect, Optimal Loading, Ice, Compression, Elevation.\n"
            "2. **Lymphatic Muscle Pump**: Perform 20 gentle ankle pumps or quad sets while elevating the leg 30° above heart level.\n"
            "3. **Compression Sleeve**: Use mild graduated compression to prevent pooling fluid.\n"
            "4. *Clinical Alert*: If swelling is accompanied by calf tenderness, warmth, or fever, contact your doctor immediately to rule out deep vein thrombosis (DVT)."
        )

    # 3. Knee Clicking, Popping, Crepitus
    if any(k in txt for k in ["click", "pop", "crack", "sound", "noise", "crepitus"]):
        return (
            "👂 **Joint Clicking & Popping (Crepitus)**:\n\n"
            "• **Painless Clicking**: Very common and usually harmless! It is typically caused by harmless gas bubbles shifting in synovial fluid or slight patellar tracking friction as quad balance restores.\n"
            "• **Warning Signs**: If clicking is paired with **sharp pain**, sudden **giving way/instability**, or **mechanical locking** (unable to bend or straighten), pause drills and notify your physiotherapist."
        )

    # 4. ACL, Meniscus, Knee Extension / Flexion
    if any(k in txt for k in ["acl", "meniscus", "extension", "flexion", "bend", "straighten"]):
        return (
            "🦵 **Knee & ACL Recovery Priorities**:\n\n"
            "• **Extension is King**: Achieving 0° terminal knee extension is critical in early phases to restore normal gait mechanics. Perform passive prone hangs or towel heel props.\n"
            "• **Quad Reactivation**: Complete 3 sets of 10-12 Quad Sets and Straight Leg Raises daily to counteract arthrogenic muscle inhibition.\n"
            "• **Flexion Milestones**: Progress flexion smoothly: 90° by Week 2, 110°-120° by Week 6. Never force terminal flexion through sharp joint pinching."
        )

    # 5. Return to Running / Sport / Jumps
    if any(k in txt for k in ["run", "running", "jog", "sprint", "sport", "jump", "return"]):
        return (
            "🏃 **Return to Running & Sport Clearance Criteria**:\n\n"
            "Before clearing straight-line jogging or agility, clinical guidelines recommend:\n"
            "1. **Full Extension & Symmetrical Flexion** (within 5° of uninjured side).\n"
            "2. **Zero Effusion** (no swelling for at least 72 hours under baseline load).\n"
            "3. **Limb Symmetry Index (LSI) > 80%** on single-leg press and leg extensions.\n"
            "4. **Single-Leg Balance**: 30 seconds with eyes closed without hip drop.\n"
            "5. *Guidance*: Begin with a Walk/Jog interval program (e.g., 2 min walk, 1 min easy jog on treadmill or turf)."
        )

    # 6. Pain Thresholds & Soreness
    if any(k in txt for k in ["pain", "hurt", "ache", "sore", "sharp", "burn"]):
        return (
            "💙 **Clinical Pain Monitoring (The 2-Hour Rule)**:\n\n"
            "• **Acceptable (0–3/10)**: Mild muscular discomfort or stretch tightness is normal during remodeling.\n"
            "• **The 2-Hour Rule**: If post-workout soreness subsides within 2 hours, your joint handled the load well.\n"
            "• **Flare-up (>4/10 or lasting into next morning)**: Reduce sets by 30%, focus on isometric holds (quad sets), and apply cold compression for 15 mins.\n"
            "• *Caution*: If pain is sharp, stabbing, or causes limping, stop that exercise immediately."
        )

    # 7. Shoulder / Rotator Cuff
    if any(k in txt for k in ["shoulder", "rotator", "cuff", "arm", "impingement"]):
        return (
            "💪 **Shoulder & Rotator Cuff Guidelines**:\n\n"
            "• In early rehabilitation, avoid active overhead reaches past 90° to prevent subacromial impingement.\n"
            "• Focus on **Pendulum Swings** (allowing gravity to distract the joint) and gentle **scapular retractions** (pinching shoulder blades down and back).\n"
            "• Transition gradually to light resistance band external and internal rotations with the elbow tucked to your ribcage."
        )

    # 8. Lower Back / Spine
    if any(k in txt for k in ["back", "lumbar", "spine", "disc", "sciatica"]):
        return (
            "🧘 **Lower Back & Spine Stabilization**:\n\n"
            "• Prioritize neutral spine mechanics: avoid sudden forward bending with straight legs or rapid twisting under load.\n"
            "• Perform **Pelvic Tilts** and **Cat-Camel** stretches to maintain facet joint hydration.\n"
            "• Strengthen deep transverse abdominis with dead-bugs and bird-dog exercises while maintaining steady breathing."
        )

    # 9. Ankle Sprain / Achilles
    if any(k in txt for k in ["ankle", "achilles", "sprain", "calf"]):
        return (
            "🦶 **Ankle Rehabilitation & Proprioception**:\n\n"
            "• **Active Range of Motion**: Trace the full alphabet (A-Z) in the air twice daily to engage peroneals and tibialis anterior.\n"
            "• **Proprioception Training**: Practice single-leg stance near a wall (3 sets of 30 seconds) to re-educate balance mechanoreceptors.\n"
            "• **Eccentric Calf Drops**: Once pain-free, perform slow controlled lowering on a step to rebuild tendon tensile capacity."
        )

    # 10. Medication, Dosing & Schedule
    if any(k in txt for k in ["medication", "medicine", "pill", "ibuprofen", "nsaid", "dose"]):
        return (
            "💊 **Medication & Anti-inflammatory Support**:\n\n"
            "• Adhere strictly to the dosing schedule prescribed by your orthopedic physician.\n"
            "• Take oral NSAIDs (like Ibuprofen 400mg) with meals or milk to protect gastric lining.\n"
            "• Remember: Pain medication relieves symptoms to permit safe mobility drills, but do not push into sharp pain just because medication masks the signal."
        )

    # 11. Tired, Exhausted, Sleep
    if any(k in txt for k in ["tired", "exhaust", "sleep", "fatigue", "drained"]) or "tired" in voice:
        return (
            "🌙 **Neuro-Muscular Recovery & Sleep Protocol**:\n\n"
            "• Human Growth Hormone (HGH) release and myofibril repair peak during deep Stage 3/4 slow-wave sleep.\n"
            "• If your central nervous system feels depleted today, replace heavy resistance with 10 minutes of gentle range of motion, hydration, and 8 hours of restorative sleep.\n"
            "• Rest days are not setbacks—they are when actual tissue synthesis occurs!"
        )

    # 12. Great, Happy, Motivated
    if any(k in txt for k in ["great", "happy", "good", "amazing", "awesome", "better", "excited"]) or "happy" in voice:
        return (
            "🌟 **Phenomenal Energy!** High mental resilience releases dopamine and endorphins that modulate pain receptors and promote faster motor-unit recovery. "
            "Channel this positive momentum into your prescribed sets with pristine biomechanical form!"
        )

    # 13. How many sets / reps / routine
    if any(k in txt for k in ["rep", "set", "how many", "how long", "routine", "exercise", "drill"]):
        return (
            "⏱️ **Daily Training & Repetition Structure**:\n\n"
            "• **Mobility & Activation**: 2–3 times per day (e.g., Quad Sets, Ankle Alphabet, Pendulum Swings) for 10–15 mins each.\n"
            "• **Strength & Stability**: 3 sets of 10–12 controlled repetitions. Focus on a 3-second eccentric (lowering) tempo.\n"
            "• **Form over Volume**: Quality of joint alignment always trumps total repetitions. Never sacrifice clean mechanics for extra reps."
        )

    # Fallback to smart motivational coach reply
    return random.choice(MOTIVATION_QUOTES)

@router.post("/chat")
async def chat_with_coach(req: AICoachChatMessage):
    reply = generate_clinical_coach_response(req.message, req.voice_tone)
    sentiment = "Clinical Guidance"
    txt = req.message.lower()
    if any(k in txt for k in ["pain", "hurt", "swollen"]):
        sentiment = "Protective Caution"
    elif any(k in txt for k in ["great", "good", "happy"]):
        sentiment = "High Resilience"

    return {
        "reply": reply,
        "sentiment": sentiment,
        "timestamp": datetime.now().strftime("%I:%M %p")
    }

@router.post("/log")
async def log_emotion_voice(log: VoiceEmotionLog):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("""
            INSERT INTO voice_logs (user_id, file_url, emotion_result)
            VALUES (%s, %s, %s);
        """, (log.user_id, log.file_url, log.emotion_result))
        conn.commit()
        vid = cur.lastrowid
        return {"id": vid, "voice_log_id": vid, "status": "recorded"}
    finally:
        cur.close()
        conn.close()

@router.get("/history/{user_id}")
async def get_emotion_history(user_id: int):
    conn = get_connection()
    cur = conn.cursor()
    try:
        cur.execute("SELECT voice_log_id, emotion_result, recorded_on FROM voice_logs WHERE user_id = %s ORDER BY voice_log_id DESC LIMIT 20;", (user_id,))
        rows = cur.fetchall()
        history = []
        for r in rows:
            history.append({
                "id": r[0],
                "mood": r[1],
                "time": r[2].strftime("%b %d, %I:%M %p") if isinstance(r[2], datetime) else str(r[2])
            })
        return {"history": history}
    finally:
        cur.close()
        conn.close()
