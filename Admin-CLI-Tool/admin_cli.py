import requests
import json

BASE_URL = "http://localhost:9090"

def make_api_call(endpoint, method="GET", data=None):
    url = f"{BASE_URL}{endpoint}"
    response = requests.request(method, url, json=data)
    print(f"\n📡 {method} {url}")
    print(f"🧾 Status: {response.status_code}")
    print(f"📬 Response: {response.text}\n")

def show_menu():
    print("""
👋 Hello! Welcome to the Admin Panel.
What would you like to do?

1️⃣  Block a user
2️⃣  Unblock a user
3️⃣  List all users
4️⃣  View user activity
5️⃣  Remove a review
6️⃣  Report a review
7️⃣  Test an API endpoint
0️⃣  Exit
""")

def main():
    while True:
        show_menu()
        choice = input("Enter your choice (0-7): ").strip()

        if choice == "1":
            user_id = input("Enter the user ID to block: ")
            make_api_call(f"/users/{user_id}/block", "POST")

        elif choice == "2":
            user_id = input("Enter the user ID to unblock: ")
            make_api_call(f"/users/{user_id}/unblock", "POST")

        elif choice == "3":
            print("Fetching and listing all users...")
            make_api_call("/users", "GET")

        elif choice == "4":
            user_id = input("Enter the user ID to view activity: ")
            print(f"Viewing activity for user {user_id}...")
            make_api_call(f"/users/{user_id}/activity", "GET")

        elif choice == "5":
            review_id = input("Enter the review ID to remove: ")
            make_api_call(f"/listings/review-id/{review_id}", "DELETE")

        elif choice == "6":
            review_id = input("Enter the review ID to report: ")
            reason = input("Enter the reason for reporting: ")
            make_api_call(f"/reviews/{review_id}/report", "POST", {"reason": reason})

        elif choice == "7":
            method = input("Enter HTTP method (GET, POST, PUT, DELETE): ").upper()
            endpoint = input("Enter API endpoint (e.g., /users): ")
            data_input = input("Enter JSON data (or leave blank): ").strip()
            data = json.loads(data_input) if data_input else None
            make_api_call(endpoint, method, data)

        elif choice == "0":
            print("👋 Exiting Admin Panel. Goodbye!")
            break

        else:
            print("❌ Invalid choice. Please enter a number from 0 to 7.")

if __name__ == "__main__":
    main()
