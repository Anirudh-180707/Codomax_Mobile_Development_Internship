from pydantic import BaseModel, Field
from typing import Optional

class JobIn(BaseModel):
    title: str = Field(min_length=2, max_length=120)
    company: str = Field(min_length=2, max_length=120)
    location: str = Field(min_length=2, max_length=120)
    type: str = Field(pattern="^(Internship|Full Time|Part Time)$")
    category: str = Field(min_length=2, max_length=60)
    description: str = Field(min_length=10, max_length=5000)
    salary: Optional[str] = Field(default="", max_length=120)
    requirements: list[str] = []

class ProfileIn(BaseModel):
    name: str = Field(default="", max_length=120)
    email: str = Field(default="", max_length=254)
    phone: str = Field(default="", max_length=40)
    skills: str = Field(default="", max_length=1000)
    about: str = Field(default="", max_length=2000)

class ApplicationIn(BaseModel):
    job_id: str = Field(min_length=1, max_length=150)
