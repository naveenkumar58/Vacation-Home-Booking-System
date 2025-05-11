import requests

# ▶ Register
print("▶ Registering user...")
register_response = requests.post(
    "http://127.0.0.1:8000/api/auth/register/",
    json={
        "username": "AarijJan",
        "email": "aarijmohdjan@gmail.com",
        "password": "strongpassword123"
    }
)
print("🟢 Register Response:", register_response.status_code)
print(register_response.json())

# ▶ Login
print("\n▶ Logging in...")
login_response = requests.post(
    "http://127.0.0.1:8000/api/auth/login/",
    json={
        "username": "AarijJan",
        "password": "strongpassword123"
    }
)
print("🟢 Login Response:", login_response.status_code)
print(login_response.json())
