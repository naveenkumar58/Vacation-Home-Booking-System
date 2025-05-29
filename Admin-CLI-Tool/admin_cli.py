import requests
import json

# Microservice Base URLs
AUTH_BASE_URL = "http://localhost:8000"
LISTINGS_BASE_URL = "http://localhost:9090/listings"

def make_api_call(base_url, endpoint, method="GET", data=None):
    url = f"{base_url}{endpoint}"
    try:
        response = requests.request(method, url, json=data)
        print(f"\n{method} {url}")
        print(f"Status: {response.status_code}")
        print(f"Response: {response.text}\n")
        return response
    except requests.exceptions.RequestException as e:
        print(f"Request failed: {e}")
        return None

def auth_flow():
    while True:
        print("\nWelcome to Admin CLI")
        print("1  Login")
        print("2  Register as Admin")
        print("0  Exit")

        choice = input("Pick an option: ").strip()

        if choice == "1":
            username = input("Username: ")
            password = input("Password: ")

            data = {
                "username": username,
                "password": password
            }

            response = make_api_call(AUTH_BASE_URL, "/auth/login/", "POST", data)
            if response and response.status_code == 200:
                data = response.json()
                if data.get("is_staff"):
                    print("Login successful.")
                    return True
                else:
                    print("Access Denied: You are not an admin.")
            else:
                print("Login failed. Try again.")

        elif choice == "2":
            print("Registering a new Admin")
            username = input("Username: ")
            email = input("Email: ")
            password = input("Password: ")
            admin_code = input("Admin Code (Hint: 'make_me_staff'): ")

            data = {
                "username": username,
                "email": email,
                "password": password,
                "admin_code": admin_code
            }

            response = make_api_call(AUTH_BASE_URL, "/auth/register/", "POST", data)
            if response and response.status_code in [200, 201]:
                print("Registered successfully. Please login now.")
            else:
                print("Registration failed.")

        elif choice == "0":
            return None

        else:
            print("Invalid choice. Try again.")

def show_menu():
    print("""
Admin Panel
Choose an action:

1  Delete a user (AUTH)
2  Add a user (AUTH)
3  List all users (AUTH)
4  Remove a review (LISTINGS)
5  Test custom API endpoint
6  Add a listing (LISTINGS)
7  Delete a listing by ID (LISTINGS)
0  Exit
""")

def main():
    logged_in = auth_flow()
    if not logged_in:
        print("Exiting CLI. Goodbye.")
        return

    while True:
        show_menu()
        choice = input("Enter your choice (0-7): ").strip()

        if choice == "1":
            user_id = input("Enter the user ID to DELETE: ")
            make_api_call(AUTH_BASE_URL, f"/auth/delete-user/{user_id}/", "DELETE")

        elif choice == "2":
            print("Adding a new user")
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
            endpoint = input("Enter API endpoint (start with /): ")
            data_input = input("Enter JSON data (or leave blank): ").strip()
            data = json.loads(data_input) if data_input else None
            make_api_call(base_url, endpoint, method, data)

        elif choice == "6":
            print("Adding a new listing...")
            file_path = input("Enter the path to the listing JSON file: ").strip()
            try:
                with open(file_path, "r") as f:
                    listing_data = json.load(f)
                    make_api_call(LISTINGS_BASE_URL, "/add-listing", "POST", listing_data)
            except Exception as e:
                print(f"Failed to read listing data: {e}")

        elif choice == "7":
            listing_id = input("Enter the listing ID to DELETE: ")
            make_api_call(LISTINGS_BASE_URL, f"/delete-listing/{listing_id}", "DELETE")

        elif choice == "0":
            print("Exiting Admin Panel. Bye.")
            break

        else:
            print("Invalid option. Try again.")

if __name__ == "__main__":
    main()
