import requests
import json

# Microservice Base URLs
AUTH_BASE_URL = "http://localhost:8000"       # Authentication microservice (Django)
LISTINGS_BASE_URL = "http://localhost:9090/listings"   # Listings microservice (Flask/FastAPI/etc.)

def make_api_call(base_url, endpoint, method="GET", data=None):
    url = f"{base_url}{endpoint}"
    try:
        response = requests.request(method, url, json=data)
        print(f"\n📡 {method} {url}")
        print(f"🧾 Status: {response.status_code}")
        print(f"📬 Response: {response.text}\n")
    except requests.exceptions.RequestException as e:
        print(f"❌ Request failed: {e}")

def show_menu():
    print("""
 Welcome to the Admin Panel 🛠️
 What would you like to do?

1️⃣  🚫 Delete a user (AUTH)
2️⃣  🆕 Add a user (AUTH)
3️⃣  📋 List all users (AUTH)
4️⃣  ❌ Remove a review (LISTINGS) 
5️⃣  🧪 Test custom API endpoint 
0️⃣  🚪 Exit
""")

def main():
    while True:
        show_menu()
        choice = input("Enter your choice (0-7): ").strip()

        if choice == "1":
            user_id = input("Enter the user ID to DELETE: ")
            make_api_call(AUTH_BASE_URL, f"/auth/delete-user/{user_id}/", "DELETE")

        elif choice == "2":
            print("Adding a new user...")
            username = input("Username: ")
            email = input("Email: ")
            password = input("Password: ")
            data = {
                "username": username,
                "email": email,
                "password": password
            }
            make_api_call(AUTH_BASE_URL, "/auth/register/", "POST", data)

        elif choice == "3":
            print("Fetching all users...")
            make_api_call(AUTH_BASE_URL, "/auth/users/", "GET")

        elif choice == "4":
              review_id = input("Enter the review ID to remove: ")
              make_api_call(LISTINGS_BASE_URL, f"/review-id/{review_id}", "DELETE")

        elif choice == "5":
            method = input("Enter HTTP method (GET, POST, PUT, DELETE): ").upper()
            service = input("Which service? (auth/listings): ").strip().lower()
            base_url = AUTH_BASE_URL if service == "auth" else LISTINGS_BASE_URL
            endpoint = input("Enter API endpoint (start with /, e.g. /auth/usershybgb): ")
            data_input = input("Enter JSON data (or leave blank): ").strip()
            data = json.loads(data_input) if data_input else None
            make_api_call(base_url, endpoint, method, data)

        elif choice == "0":
            print("👋 Exiting Admin Panel. Goodbye!")
            break

        else:
            print("❌ Invalid option. Let's try that again.")

if __name__ == "__main__":
    main()

