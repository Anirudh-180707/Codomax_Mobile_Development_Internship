import os
from datetime import datetime, timezone
from uuid import uuid4
from contextlib import asynccontextmanager
from dotenv import load_dotenv
from fastapi import FastAPI, Depends, HTTPException, status
from fastapi.middleware.cors import CORSMiddleware
from firebase_admin import firestore
from .firebase import db
from .auth import current_user, require_admin
from .schemas import JobIn, ProfileIn, ApplicationIn

load_dotenv()
origins = [x.strip() for x in os.getenv("FRONTEND_ORIGINS", "http://localhost:5173").split(",") if x.strip()]

@asynccontextmanager
async def lifespan(app: FastAPI):
    seed_sample_jobs()
    yield

app = FastAPI(title="CareerConnect API", version="1.0.0", lifespan=lifespan)
app.add_middleware(CORSMiddleware, allow_origins=origins, allow_credentials=True, allow_methods=["*"], allow_headers=["*"])

def serialize(doc):
    data = doc.to_dict() or {}
    data["id"] = doc.id
    for key, value in list(data.items()):
        if isinstance(value, datetime):
            data[key] = value.isoformat()
    return data

def seed_sample_jobs():
    samples = [
      {"id":"sample-1","title":"Frontend Developer Intern","company":"PixelWorks","location":"Remote","type":"Internship","category":"Technology","description":"Build responsive user interfaces with React and collaborate with designers.","requirements":["HTML, CSS and JavaScript fundamentals","React basics","Git familiarity"],"salary":"₹12,000–₹18,000 / month"},
      {"id":"sample-2","title":"Python Developer Intern","company":"DataNest","location":"Coimbatore, India","type":"Internship","category":"Technology","description":"Assist with Python APIs, automation and data processing tasks.","requirements":["Python fundamentals","REST API basics","Problem-solving"],"salary":"₹10,000–₹15,000 / month"},
      {"id":"sample-3","title":"Junior Data Analyst","company":"Insight Labs","location":"Bengaluru, India","type":"Full Time","category":"Data Science","description":"Prepare datasets, build reports and communicate insights to stakeholders.","requirements":["SQL","Excel or spreadsheets","Python is a plus"],"salary":"₹4–6 LPA"},
      {"id":"sample-4","title":"UI/UX Design Intern","company":"Northstar Studio","location":"Remote","type":"Internship","category":"Design","description":"Support wireframing, prototyping and usability reviews.","requirements":["Figma","Visual design fundamentals","Portfolio"],"salary":"₹8,000–₹12,000 / month"},
      {"id":"sample-5","title":"Backend Developer","company":"CloudBridge","location":"Chennai, India","type":"Full Time","category":"Technology","description":"Develop and maintain backend services and APIs.","requirements":["Python or Java","Databases","API development"],"salary":"₹5–8 LPA"},
      {"id":"sample-6","title":"Marketing Associate","company":"BrightReach","location":"Hybrid","type":"Part Time","category":"Marketing","description":"Help coordinate campaigns, content and performance reporting.","requirements":["Communication","Content writing","Basic analytics"],"salary":"₹8,000–₹12,000 / month"},
    ]
    for item in samples:
        ref = db.collection("jobs").document(item["id"])
        if not ref.get().exists:
            ref.set({k:v for k,v in item.items() if k != "id"} | {"created_at": firestore.SERVER_TIMESTAMP, "sample": True})

@app.get("/api/health")
def health():
    return {"status":"ok","service":"CareerConnect API"}

@app.get("/api/jobs")
def list_jobs():
    docs = db.collection("jobs").stream()
    return [serialize(d) for d in docs]

@app.get("/api/jobs/{job_id}")
def get_job(job_id: str):
    doc = db.collection("jobs").document(job_id).get()
    if not doc.exists:
        raise HTTPException(404, "Job not found.")
    return serialize(doc)

@app.post("/api/jobs", status_code=201)
def create_job(payload: JobIn, user=Depends(require_admin)):
    data = payload.model_dump()
    data["created_at"] = firestore.SERVER_TIMESTAMP
    data["created_by"] = user["uid"]
    ref = db.collection("jobs").document()
    ref.set(data)
    return serialize(ref.get())

@app.put("/api/jobs/{job_id}")
def update_job(job_id: str, payload: JobIn, user=Depends(require_admin)):
    ref = db.collection("jobs").document(job_id)
    if not ref.get().exists:
        raise HTTPException(404, "Job not found.")
    ref.update(payload.model_dump())
    return serialize(ref.get())

@app.delete("/api/jobs/{job_id}", status_code=204)
def delete_job(job_id: str, user=Depends(require_admin)):
    ref = db.collection("jobs").document(job_id)
    if not ref.get().exists:
        raise HTTPException(404, "Job not found.")
    ref.delete()

@app.get("/api/me")
def get_profile(user=Depends(current_user)):
    ref = db.collection("users").document(user["uid"])
    doc = ref.get()
    if doc.exists:
        return serialize(doc)
    return {"id":user["uid"],"name":user.get("name",""),"email":user.get("email",""),"phone":"","skills":"","about":""}

@app.put("/api/me")
def update_profile(payload: ProfileIn, user=Depends(current_user)):
    ref = db.collection("users").document(user["uid"])
    data = payload.model_dump()
    data["updated_at"] = firestore.SERVER_TIMESTAMP
    ref.set(data, merge=True)
    return serialize(ref.get())

@app.get("/api/bookmarks")
def get_bookmarks(user=Depends(current_user)):
    docs = db.collection("users").document(user["uid"]).collection("bookmarks").stream()
    return [{"job_id":d.id} for d in docs]

@app.post("/api/bookmarks/{job_id}", status_code=201)
def add_bookmark(job_id: str, user=Depends(current_user)):
    job = db.collection("jobs").document(job_id).get()
    if not job.exists:
        raise HTTPException(404, "Job not found.")
    db.collection("users").document(user["uid"]).collection("bookmarks").document(job_id).set({"created_at":firestore.SERVER_TIMESTAMP})
    return {"job_id":job_id,"saved":True}

@app.delete("/api/bookmarks/{job_id}", status_code=204)
def remove_bookmark(job_id: str, user=Depends(current_user)):
    db.collection("users").document(user["uid"]).collection("bookmarks").document(job_id).delete()

@app.get("/api/applications")
def list_applications(user=Depends(current_user)):
    docs = db.collection("applications").where("user_id","==",user["uid"]).stream()
    return [serialize(d) for d in docs]

@app.post("/api/applications", status_code=201)
def create_application(payload: ApplicationIn, user=Depends(current_user)):
    job = db.collection("jobs").document(payload.job_id).get()
    if not job.exists:
        raise HTTPException(404, "Job not found.")
    existing = list(db.collection("applications").where("user_id","==",user["uid"]).where("job_id","==",payload.job_id).limit(1).stream())
    if existing:
        raise HTTPException(409, "You have already applied for this job.")
    job_data = job.to_dict()
    ref = db.collection("applications").document()
    ref.set({"user_id":user["uid"],"job_id":payload.job_id,"job_title":job_data.get("title",""),"company":job_data.get("company",""),"status":"Submitted","applied_at":datetime.now(timezone.utc)})
    return serialize(ref.get())
