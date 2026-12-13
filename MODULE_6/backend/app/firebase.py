
import os
from pathlib import Path

import firebase_admin
from firebase_admin import credentials, firestore
from dotenv import load_dotenv

BASE_DIR = Path(__file__).resolve().parents[1]

# Load backend environment variables before Firebase initialization.
load_dotenv(BASE_DIR / ".env")

def initialize_firebase():
    try:
        return firebase_admin.get_app()
    except ValueError:
        key_path = BASE_DIR / "serviceAccountKey.json"

        if key_path.exists():
            cred = credentials.Certificate(str(key_path))
            return firebase_admin.initialize_app(
                cred,
                {
                    "projectId": os.getenv("FIREBASE_PROJECT_ID")
                }
            )

        # Fall back to Google Application Default Credentials.
        return firebase_admin.initialize_app(
            options={
                "projectId": os.getenv("FIREBASE_PROJECT_ID")
            }
        )

firebase_app = initialize_firebase()
db = firestore.client(app=firebase_app)
