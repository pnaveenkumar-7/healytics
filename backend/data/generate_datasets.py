"""
Healytrix Dataset Generator
Generates injury_nlp_dataset.csv (200+ rows) and recovery_metrics_dataset.csv (500+ rows)
"""
import csv
import random
import os

random.seed(42)
OUT = os.path.dirname(__file__)

# ---------------------------------------------------------------------------
# NLP Dataset (200+ rows)
# ---------------------------------------------------------------------------
NLP_DATA = []

INJURIES = {
    "acl_knee": {
        "queries": [
            "My knee hurts when I bend it after my ACL surgery",
            "How long will my ACL reconstruction take to heal?",
            "I have swelling in my knee after PT session",
            "Can I run after ACL reconstruction?",
            "My knee locks up sometimes after the ACL tear",
            "When can I return to sport after ACL surgery?",
            "I feel instability in my knee when walking",
            "My knee clicks after ACL reconstruction is that normal?",
            "How do I reduce knee swelling after ACL surgery?",
            "My quad feels weak after ACL reconstruction",
            "How should I ice my knee after ACL surgery?",
            "My knee is stiff in the morning after ACL reconstruction",
            "What exercises should I do for ACL rehabilitation?",
            "I feel pain behind my kneecap after ACL surgery",
            "Can I climb stairs after ACL reconstruction?",
            "My knee gives way sometimes is that ACL related?",
            "How much flexion should I have at week 4 after ACL surgery?",
            "My hamstring graft site is sore after ACL reconstruction",
            "I have swelling at week 2 post ACL surgery is that normal?",
            "When can I drive after ACL knee reconstruction?",
            "What is the RICE protocol for knee injury?",
            "How do I know if my ACL graft is healing?",
            "I feel pulling in my knee during quad sets",
            "My knee feels unstable on uneven ground after ACL tear",
            "Can I swim after ACL reconstruction?",
            "What is the typical ACL recovery timeline?",
            "My kneecap is tracking to the side after ACL surgery",
            "How do I activate my quad after ACL surgery?",
            "I have numbness around my knee incision site",
            "When can I do lunges after ACL reconstruction?",
            "My knee is very stiff 3 weeks after ACL surgery",
            "How do I know if I re-tore my ACL?",
            "What is knee extension lag after ACL surgery?",
            "I have a bruise spreading down my leg after ACL surgery",
            "My physical therapist says I have quad inhibition after ACL surgery",
            "How long should I use crutches after ACL reconstruction?",
            "My knee feels warm and puffy after ACL exercises",
            "I cannot fully straighten my knee after ACL surgery",
            "What is the limb symmetry index for ACL return to sport?",
            "My knee crepitus is worrying me after ACL reconstruction",
            "I have anterior knee pain after ACL surgery",
            "Can I do squats after ACL reconstruction?",
            "What is the best brace to use after ACL surgery?",
            "I am scared to go back to sport after ACL reconstruction",
            "My knee is 6 weeks post op and still swollen",
            "How do I do a proper quad set for knee rehab?",
            "My surgical incision is red around the edges after ACL surgery",
            "My knee hurts when going down stairs after ACL reconstruction",
            "What muscles weaken after ACL surgery and how do I rebuild?",
            "I feel a pop in my knee is it normal after ACL surgery?",
        ],
        "response": (
            "🦵 **ACL Recovery Guidance**: Focus on restoring full 0° extension first—use prone towel props for 10 mins twice daily. "
            "Target 90° flexion by Week 2 and 115–120° by Week 6. Apply cold compression (15–20 min) after every session to control effusion. "
            "Complete Quad Sets (3×12) and Straight Leg Raises daily to prevent quad atrophy. "
            "Return-to-sport criteria: LSI >85%, single-leg hop test symmetry, zero effusion for 72 hours. "
            "Typical reconstruction timeline: 9–12 months. If instability or sharp locking occurs, contact your surgeon immediately."
        )
    },
    "rotator_cuff": {
        "queries": [
            "My shoulder hurts when I raise my arm",
            "I have pain in my rotator cuff when lifting",
            "My shoulder clicks when I rotate it",
            "How long does rotator cuff strain take to heal?",
            "I feel pinching in my shoulder when reaching overhead",
            "My shoulder is weak and I can't lift my arm above my head",
            "What exercises help with shoulder impingement?",
            "I have night pain in my shoulder that wakes me up",
            "My shoulder feels tight after physical therapy for rotator cuff",
            "Can I go back to swimming with a rotator cuff strain?",
            "My shoulder hurts at the front when I push doors",
            "How do I do pendulum swings for shoulder rehab?",
            "My rotator cuff was torn and I had surgery last month",
            "I have swelling in my shoulder after rotator cuff exercises",
            "What is shoulder impingement syndrome?",
            "My shoulder cracks when I do arm circles",
            "I cannot sleep on my injured shoulder",
            "How do I strengthen my rotator cuff without weights?",
            "My physiotherapist says I have supraspinatus impingement",
            "When can I return to throwing after rotator cuff injury?",
            "I feel a dull ache in my shoulder blade area",
            "My shoulder feels like it will pop out when I reach back",
            "What are the best rotator cuff exercises for home?",
            "I have a Grade II rotator cuff strain how long to recover?",
            "My shoulder loses strength mid-range during arm raises",
            "Should I use heat or ice for rotator cuff impingement?",
            "My shoulder impingement is worse in the morning",
            "Can I do bench press with a rotator cuff tear?",
            "I feel burning pain in my shoulder during overhead activities",
            "My rotator cuff is inflamed from overuse at work",
            "How do I tape my shoulder for rotator cuff support?",
            "My shoulder shrugs up when I raise it due to weakness",
            "I need a home exercise program for shoulder rehabilitation",
            "My shoulder MRI shows a partial thickness rotator cuff tear",
            "My shoulder is stiff after sleeping on it wrong",
            "What is scapular dyskinesis in shoulder rehab?",
            "My shoulder impingement pain is 7 out of 10",
            "I have referred pain from my shoulder down my arm",
            "How long should I rest my rotator cuff before exercising?",
            "My shoulder apprehension test was positive what does it mean?",
            "I'm an overhead athlete with rotator cuff impingement",
            "My shoulder hurts when I do the empty can test",
            "What is the painful arc in shoulder impingement?",
            "I have a SLAP lesion combined with rotator cuff impingement",
            "My shoulder loses strength after 10 repetitions",
            "I have AC joint pain combined with rotator cuff issues",
            "My shoulder physiotherapy is not improving the pain",
            "Can I do yoga with a rotator cuff strain?",
            "My shoulder gives me trouble with behind the neck exercises",
            "I want to know about shoulder bursitis vs rotator cuff tear",
        ],
        "response": (
            "💪 **Rotator Cuff & Shoulder Protocol**: Avoid any overhead reaching past 90° during the acute phase. "
            "Start with Pendulum Swings (lean forward, dangle arm, small circles 2×10) and scapular retraction pinches. "
            "Progress to resistance-band external rotations with elbow pinned to side (3×15). "
            "Apply ice after exercise (15–20 min); use moist heat before mobility drills to increase tissue pliability. "
            "Full rotator cuff healing: 6–8 weeks for strain, 4–6 months post-surgery. "
            "Red flags: worsening night pain, gross weakness, or feeling the shoulder 'slip out'—consult your surgeon."
        )
    },
    "lumbar_spine": {
        "queries": [
            "I have lower back pain from a herniated disc",
            "My back spasms when I stand up from a chair",
            "I have shooting pain from my lower back down my leg",
            "How long does lumbar disc herniation take to heal?",
            "My lower back is very stiff in the morning",
            "I have numbness in my right leg from a lumbar disc",
            "What exercises help with herniated disc in L4 L5?",
            "My back pain is worse when I sit for long periods",
            "I feel electric shock sensation down my leg from my back",
            "Can I exercise with a herniated lumbar disc?",
            "My physiotherapist says I have lumbar disc protrusion",
            "I have grade 2 spondylolisthesis and back pain",
            "How do I do pelvic tilts for back pain relief?",
            "My back pain radiates to my buttock and hip",
            "I have chronic lower back muscle spasm",
            "My MRI shows lumbar disc herniation at L5 S1",
            "What is the McKenzie method for disc herniation?",
            "I have low back pain from deadlifts at the gym",
            "My back hurts when I cough or sneeze is that disc related?",
            "How do I sleep with a herniated lumbar disc?",
            "I have sciatica pain from L4 L5 disc herniation",
            "My back pain is worse with forward bending",
            "What are the red flags in lower back pain I should watch for?",
            "I have lower back pain from prolonged sitting at my desk",
            "My core is very weak and I keep getting back pain",
            "How do I strengthen my core for lower back pain?",
            "My back muscles keep going into spasm during rehab",
            "I have facet joint pain in my lumbar spine",
            "Can I swim for lower back pain rehabilitation?",
            "My lower back cracks when I twist is that normal?",
            "I had a lumbar microdiscectomy 3 weeks ago",
            "My physiotherapist gave me Bird Dog exercises for my back",
            "My back pain is 8 out of 10 after standing for 2 hours",
            "I have weakness in my foot from lumbar disc compression",
            "My back pain is better lying down but worse standing",
            "What is the difference between a disc bulge and herniation?",
            "I have lumbar canal stenosis with back and leg pain",
            "My TENS machine helps my back pain temporarily",
            "I have inflammatory back pain not disc related",
            "How do I modify my workstation for lower back pain?",
            "My back hurts when I first wake up and then improves",
            "I have referred pain from my lumbar facet joints",
            "My physiotherapist is using dry needling for my back pain",
            "I have pregnancy-related lower back pain",
            "My back pain improved with an epidural steroid injection",
            "What is the centralization phenomenon in disc herniation?",
            "My back pain is worse going down hills than up",
            "I have bilateral leg pain from central lumbar disc herniation",
            "My lower back feels unstable after disc surgery",
            "How do I return to lifting weights after lumbar disc herniation?",
        ],
        "response": (
            "🧘 **Lumbar Spine & Disc Protocol**: Maintain a neutral spine at all times—avoid heavy forward bending or rotational loading. "
            "Begin with Pelvic Tilts (10 reps, 5-second hold), Cat-Camel spinal mobilization (10 reps, rhythmic), and Knee-to-Chest stretches. "
            "Progress to Bird-Dog (3×10 per side) and Dead Bug holds to build deep stabilizer activation. "
            "For sciatica: nerve flossing exercises (ankle pumps with straight-leg raise) can relieve neural tension. "
            "Typical disc herniation recovery: 6–12 weeks conservative, 3–6 months post-surgery. "
            "Red flags requiring urgent care: bladder/bowel dysfunction, bilateral leg weakness, or saddle area numbness."
        )
    },
    "ankle_sprain": {
        "queries": [
            "I rolled my ankle during football practice",
            "My ankle is swollen and bruised after an inversion sprain",
            "How long does a Grade II ankle sprain take to heal?",
            "I feel instability in my ankle when walking on uneven ground",
            "My ankle was sprained 3 weeks ago and still hurts",
            "What is the RICE protocol for ankle sprain?",
            "I have swelling on the outside of my ankle",
            "Can I walk on a Grade II ankle sprain?",
            "My ankle cracks when I rotate it after the sprain",
            "How do I do ankle alphabet exercises?",
            "My ankle proprioception is poor after the sprain",
            "I want to know when I can return to running after ankle sprain",
            "My ankle lateral ligament was torn on ultrasound",
            "I have chronic ankle instability from repeated sprains",
            "What ankle brace should I use after a Grade 2 sprain?",
            "My ankle is stiff in the morning from the sprain",
            "I have peroneal muscle weakness after ankle sprain",
            "How do I retrain my ankle balance after a sprain?",
            "My ankle feels like it will give way during sport",
            "I have anterior talofibular ligament tear on MRI",
            "My ankle is still swollen after 4 weeks",
            "Should I tape my ankle or use a brace for sport?",
            "I am limping after my ankle sprain",
            "How do I do calf raises for ankle rehabilitation?",
            "My ankle sprain is not healing as fast as expected",
            "I have bruising below my ankle bone after the sprain",
            "Can I cycle with a Grade II ankle sprain?",
            "My physiotherapist says I have poor ankle dorsiflexion",
            "I have pain at the front of my ankle when I walk uphill",
            "My ankle feels tight and I cannot fully flex it",
            "What are the Ottawa ankle rules?",
            "I am a runner and I keep spraining the same ankle",
            "My ankle gave way on stairs and I re-sprained it",
            "How do I progress from walking to jogging after ankle sprain?",
            "I have mild peroneal tendon irritation from the sprain",
            "My ankle was immobilized in a boot for 3 weeks",
            "What is the agility ladder drill for ankle rehab?",
            "My ankle sprain happened during basketball 10 days ago",
            "I have shooting pain from my ankle into my foot",
            "My physiotherapist is doing ultrasound for my ankle sprain",
            "I am an athlete and want the fastest ankle sprain recovery",
            "My ankle swells after I stand for more than 30 minutes",
            "Can I swim for ankle sprain rehabilitation?",
            "I feel clicking in my ankle during ankle circles",
            "What is high ankle sprain and how is it different?",
            "My ankle sprain is grade 2 and I have a competition in 6 weeks",
            "I have been using ice and elevation but my ankle is still puffy",
            "My ankle is numb after the sprain is that normal?",
            "How do I know if my ankle is healed after a sprain?",
            "I have recurrent ankle sprains what can I do to prevent them?",
        ],
        "response": (
            "🦶 **Ankle Sprain Protocol**: Immediately apply the RICE protocol—Rest, Ice (15–20 min, 3× daily), Compression bandage, Elevation above heart level. "
            "Begin active Ankle Alphabet tracing (A–Z twice daily) within 48 hours to maintain range of motion. "
            "Advance to Single-Leg Balance (30-second holds near a wall) and slow eccentric Calf Raises on a step. "
            "Grade II sprain recovery timeline: 3–6 weeks for return to sport. "
            "Use a lace-up brace for sport return; peroneal muscle strengthening is essential to prevent recurrence. "
            "Red flags: inability to bear weight on day 2, bony tenderness on the fibula tip, or severe instability—X-ray to rule out fracture."
        )
    }
}

for tag, data in INJURIES.items():
    for query in data["queries"]:
        NLP_DATA.append({"query": query, "injury_tag": tag, "clinical_response": data["response"]})

# Shuffle for variety
random.shuffle(NLP_DATA)

nlp_path = os.path.join(OUT, "injury_nlp_dataset.csv")
with open(nlp_path, "w", newline="", encoding="utf-8") as f:
    writer = csv.DictWriter(f, fieldnames=["query", "injury_tag", "clinical_response"])
    writer.writeheader()
    writer.writerows(NLP_DATA)
print(f"✅ NLP dataset: {len(NLP_DATA)} rows → {nlp_path}")

# ---------------------------------------------------------------------------
# Recovery Metrics Dataset (500+ rows)
# ---------------------------------------------------------------------------
INJURY_CONFIGS = {
    "acl_knee":       {"base_days": 84,  "age_range": (16, 50), "pain_range": (3, 9), "swelling_range": (1, 3), "mobility_range": (10, 85)},
    "rotator_cuff":   {"base_days": 56,  "age_range": (20, 65), "pain_range": (2, 8), "swelling_range": (1, 3), "mobility_range": (20, 90)},
    "lumbar_spine":   {"base_days": 70,  "age_range": (25, 70), "pain_range": (3, 9), "swelling_range": (1, 2), "mobility_range": (15, 80)},
    "ankle_sprain":   {"base_days": 42,  "age_range": (14, 55), "pain_range": (1, 8), "swelling_range": (1, 3), "mobility_range": (25, 95)},
}

METRICS_DATA = []
for _ in range(540):
    tag = random.choice(list(INJURY_CONFIGS.keys()))
    cfg = INJURY_CONFIGS[tag]
    age = random.randint(*cfg["age_range"])
    pain = random.randint(*cfg["pain_range"])
    swelling = random.randint(*cfg["swelling_range"])
    mobility = random.randint(*cfg["mobility_range"])
    days_elapsed = random.randint(1, cfg["base_days"] + 14)

    # Model realistic recovery: more days + lower pain + higher mobility = less remaining time
    pain_factor = pain / 10.0        # 0–1
    mobility_factor = 1 - (mobility / 100.0)  # 0–1
    swelling_factor = (swelling - 1) / 2.0    # 0–1
    age_factor = (age - 16) / 60.0           # 0–1 (older = slower)
    progress_pct = min(days_elapsed / cfg["base_days"], 0.95)

    expected = int(
        cfg["base_days"] * (0.5 + 0.2 * pain_factor + 0.15 * mobility_factor + 0.1 * swelling_factor + 0.05 * age_factor)
        * (1 - progress_pct * 0.4)
        + days_elapsed
    )
    expected = max(days_elapsed + 2, min(expected, cfg["base_days"] * 2))

    METRICS_DATA.append({
        "injury_tag": tag,
        "age": age,
        "pain_level_0_10": pain,
        "swelling_level_1_3": swelling,
        "mobility_score_0_100": mobility,
        "days_elapsed": days_elapsed,
        "expected_recovery_days": expected
    })

metrics_path = os.path.join(OUT, "recovery_metrics_dataset.csv")
with open(metrics_path, "w", newline="", encoding="utf-8") as f:
    writer = csv.DictWriter(f, fieldnames=["injury_tag","age","pain_level_0_10","swelling_level_1_3","mobility_score_0_100","days_elapsed","expected_recovery_days"])
    writer.writeheader()
    writer.writerows(METRICS_DATA)
print(f"✅ Metrics dataset: {len(METRICS_DATA)} rows → {metrics_path}")
