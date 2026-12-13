from fastapi import Header, HTTPException
from firebase_admin import auth

async def current_user(authorization: str | None = Header(default=None)):
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Sign in is required.")
    token = authorization.split(" ", 1)[1]
    try:
        return auth.verify_id_token(token)
    except Exception:
        raise HTTPException(status_code=401, detail="Invalid or expired sign-in token.")

async def admin_user(user= None):
    # This dependency is not used directly; use require_admin below.
    return user

async def require_admin(authorization: str | None = Header(default=None)):
    user = await current_user(authorization)
    if not user.get("admin", False):
        raise HTTPException(status_code=403, detail="Administrator access required.")
    return user
