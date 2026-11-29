# BloodCare: Inherited Blood Disorder Risk Screening for Odisha

BloodCare is an Android app, with a small Python server behind it, that estimates a person's risk of three inherited blood disorders: sickle cell disease or trait, thalassemia, and G6PD deficiency. The person fills in a short questionnaire about their family and health history, the server runs a trained model on the answers, and the app shows a risk level for each condition along with suggested next steps.

The project is aimed at Odisha, where sickle cell disease is common in the western and tribal districts, malaria has been widespread, and marriage within communities can raise the chance that two carriers have a child with a serious form of these disorders. The goal is to help flag people who should get a proper blood test, not to replace the test.

## Important: read this first

- The model in this repository is trained on **simulated data**. No public dataset with genetic status, demographics and location for people in Odisha is available, so the training data is generated from district-level prevalence values that I entered as placeholders.
- Because of that, the risk percentages do not reflect real clinical risk. Good accuracy numbers on simulated data only show that the pipeline works.
- The app shows a "demo mode" banner whenever it is using the simulated model.
- This is a screening aid, not a diagnosis. Only laboratory tests (CBC, HPLC, solubility test, G6PD enzyme assay, DNA analysis) can confirm one of these conditions.
- Do not use this app to make real health decisions until the model has been retrained on real, ethically approved data and reviewed by a hematologist.

## What the app does

1. A person creates a basic profile on the phone (name, mobile number, district, age, sex).
2. They answer questions about family and medical history, such as consanguinity, family history of these disorders, past anaemia, transfusions, bone pain crises, jaundice episodes, past malaria, and reactions to drugs or fava beans.
3. They can optionally enter haemoglobin and MCV values from a CBC report.
4. The app sends the health answers and district to the server.
5. The server returns a probability and a risk level (Low, Moderate or High) for each of the three conditions, the main factors behind each result, and suggested next steps.
6. The app shows an overall result, the detailed cards for each condition, and a hospital warning box with signs that need urgent care. The user can save the report on the phone and look at it later from the History tab.

The advice changes with age. For someone under 18 the report talks about seeing a paediatrician and testing the parents and siblings. For adults it talks about partner testing and genetic counselling before pregnancy.

## How it works

```
Android app (Kotlin, Jetpack Compose)
        |
        |  HTTPS / JSON  (POST /v1/predict)
        v
FastAPI server (Python)
        |
        v
risk_engine.py  ->  trained model bundle (.joblib)
```

The model stays on the server. This keeps the model file out of the APK, makes it easy to update without releasing a new app version, and avoids running scikit-learn on the phone.

### The model

- Three separate binary classifiers, one each for sickle, thalassemia and G6PD. Each one is a gradient boosting classifier (scikit-learn `HistGradientBoostingClassifier`) wrapped in probability calibration, so a predicted value of 20 percent is meant to correspond to about 20 percent in the training data.
- Inputs: age, sex, family and medical history answers, malaria history, optional Hb and MCV, and two district-level values (relative malaria burden and Scheduled Tribe share) looked up from the chosen district.
- The community factor is used by the model but is never shown to the user as a reason. The report does not label families by community.
- Hb and MCV are optional. When they are missing the model treats them as unknown values and still gives an estimate.
- The screening threshold for each condition is chosen so that about 90 percent of true cases are flagged on a held-out test set. This favours catching cases over avoiding false alarms, which means many healthy people will also be flagged.
- Validation uses held-out districts, so the test set contains districts the model has not seen.
- G6PD is X-linked, so the simulated data gives females a lower probability than males.

### Explaining a result

For each condition the server re-runs the model with one factor at a time set back to a neutral value and measures how much the probability drops. The factors that cause the largest drops are shown as the "main contributing factors". This is simple and does not need extra libraries on the server.

### The training data (current state)

A simulated cohort of 30,000 people is generated from placeholder prevalence values for all 30 districts of Odisha. Individuals get consanguinity, family history, symptoms and lab values drawn from rules I wrote, so the model mostly learns those rules back. The notebook has a switch to load a real CSV instead. The expected columns are documented in the notebook.

## Repository layout

```
backend/
  main.py                 FastAPI app, request validation, response building
  risk_engine.py          prediction, explanation, advice text, report logic
  blood_risk_bundle.joblib  trained model bundle (simulated data)
  requirements.txt
  Dockerfile
android/
  app/src/main/java/com/odisha/bloodrisk/
    MainActivity.kt
    data/                 API client, models, local history storage, config
    ui/                   Compose screens and the view model
notebook/
  odisha_blood_disorder_risk.ipynb   data generation, training, evaluation, export
```

Adjust this to match how you organise the repository.

## Running the backend

Requirements: Python 3.10 or newer.

```
cd backend
python -m venv venv
venv\Scripts\activate          (Windows)
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000
```

Check it at `http://localhost:8000/health`. Interactive API documentation is at `http://localhost:8000/docs`.

The versions of scikit-learn and pandas in `requirements.txt` are pinned on purpose. A saved `.joblib` model can fail to load, or behave differently, if it is opened with a different scikit-learn version than the one that created it. If you retrain the model, keep the training and server environments on the same versions.

Set the `API_KEY` environment variable to require an `X-API-Key` header on requests. If it is not set, the server accepts all requests, which is fine only for local testing.

### Example request

```
POST /v1/predict
{
  "district": "Sambalpur",
  "age": 9,
  "sex_male": 1,
  "family_history": true,
  "history_anaemia": true,
  "bone_pain_crises": true,
  "jaundice_episodes": 1,
  "past_malaria_episodes": 2
}
```

The response contains the date, a demo-mode flag, whether screening is recommended, and a list of conditions, each with its probability, level, contributing factors, next steps and urgent warning signs.

## Running the Android app

Requirements: Android Studio, Android SDK platform 35, a phone or emulator running Android 7.0 (API 24) or newer.

1. Open the `android` folder in Android Studio and let Gradle sync.
2. In `data/Config.kt`, set the server address:
   - Emulator: `http://10.0.2.2:8000/`
   - Real phone on the same Wi-Fi: `http://<your PC IP>:8000/`
3. Make sure the backend is running, then press Run.

On a real phone, Windows Firewall must allow incoming connections on port 8000. The debug setup allows plain HTTP to make local testing easy. A production build should use HTTPS only.

## Privacy

- Name and mobile number are stored only on the phone and are never sent to the server.
- The server receives the health answers, district and age, uses them to compute the result, and does not store them. Check that your hosting setup does not log request bodies.
- Saved reports and the profile are kept in the app's local storage on the phone. This storage is not encrypted in the current version.
- If you plan to deploy this for real users in India, you need consent handling, a privacy policy and compliance with the Digital Personal Data Protection Act, 2023. Health data needs extra care.

## Known limitations

- The model is trained on simulated data (see the top of this file).
- District prevalence values are placeholders and need to be replaced with figures from published studies or screening programmes.
- The three models are independent, so the app can report a high risk for more than one condition at the same time, which is not always clinically plausible.
- The report is generated from fixed rules plus the model output. It has not been reviewed by a clinician.
- There is no user login. The "account" is a local profile on the phone.
- Only English is supported. Odia and Hindi are planned.

## Roadmap

- Replace the simulated data with real, ethically approved screening data and retrain.
- Compare the model against the simple Mentzer index as a baseline.
- Clinical review of questions, thresholds, advice and warning signs.
- Odia and Hindi language support.
- Encrypted local storage and proper user authentication.
- PDF export of reports.
- Reading Hb and MCV from an uploaded CBC report.

## Data sources and references

Prevalence and background information come from published studies and public sources, including PubMed literature on sickle cell, G6PD deficiency and thalassemia in Odisha, NFHS-5, the Census of India, and the NCVBDC and Malaria Atlas Project for malaria burden. Check each source before relying on it.

## Disclaimer

This project is for learning and research. It is not a medical device and must not be used to diagnose, treat or rule out any condition. If you or someone in your family may have a blood disorder, see a doctor and ask about confirmatory testing.

## License

[Add your license here, for example MIT.]

## Author

[Your name]
