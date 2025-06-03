import requests
import json
from tabulate import tabulate
from colorama import Fore, Style, init

# Initialize colorama for automatic reset after printing colored text
init(autoreset=True)

# Base URLs for authentication and listings services
AUTH_BASE_URL = "http://localhost:8000"
LISTINGS_BASE_URL = "http://localhost:9090/listings"

# ========== Utility Function ==========

def make_api_call(base_url, endpoint, method="GET", data=None, headers=None):
    """
    Generic helper to make API calls to given service endpoints.
    """
    url = f"{base_url}{endpoint}"
    try:
        response = requests.request(method, url, json=data, headers=headers)

        # Debug output for requests
        print(f"\n{method} {url}")
        print(f"Status: {response.status_code}")
        print(f"Response: {response.text}\n")
        return response
    except requests.exceptions.RequestException as e:
        # Handle failed requests gracefully
        print(Fore.RED + f"Request failed: {e}")
        return None

# ========== Command Table Display ==========

def show_command_table():
    """
    Displays a styled menu of all available admin CLI commands.
    """
    print(Fore.LIGHTCYAN_EX + "\nAdmin Commands\n")
    headers = ["Option", "Action", "Description"]
    table = [
        [1, "Delete a user", "Remove a user by ID"],
        [2, "Add a user", "Create a new user account"],
        [3, "List all users", "See all registered users"],
        [4, "Remove a review", "Delete a review by ID"],
        [5, "Test custom API", "Make a manual API request"],
        [6, "Add a listing", "Upload a new listing"],
        [7, "Delete listing", "Remove a listing by ID"],
        [8, "Help", "Get guidance on commands"],
        [0, "Exit", "Close the Admin CLI"],
    ]
    print(tabulate(table, headers=headers, tablefmt="fancy_grid"))

# ========== Help Menu ==========

def help_menu():
    """
    Show detailed help instructions for each command.
    """
    help_options = {
        "1": ("Delete a user", "Choose option 1 from main menu. Enter user ID to delete that user."),
        "2": ("Add a user", "Choose option 2 from main menu. Enter username, email, and password."),
        "3": ("List all users", "Choose option 3 from main menu. It will display all registered users."),
        "4": ("Remove a review", "Choose option 4 from main menu. Enter review ID to delete it."),
        "5": ("Test custom API", "Choose option 5 to manually test any API endpoint with method and data."),
        "6": ("Add a listing", "Choose option 6 and follow prompts to enter listing details step-by-step."),
        "7": ("Delete listing", "Choose option 7 and enter listing ID to delete it."),
        "8": ("Help", "You're already here! Choose a command to get help."),
        "0": ("Exit Help", "Return to the main menu."),
    }

    while True:
        # Show options
        print("\nWhat do you want help with? Choose an option:")
        for key in sorted(help_options.keys(), key=int):
            print(f"{key}) {help_options[key][0]}")

        choice = input("Enter your choice: ").strip()
        if choice in help_options:
            if choice == "0":
                break
            title, desc = help_options[choice]
            print(f"\n{title}:\n- {desc}\n")
        else:
            print("Invalid choice. Please pick a valid option.")

# ========== Auth Flow ==========

def auth_flow():
    """
    Handles admin login and registration. Validates if user is staff.
    """
    while True:
        print("\nWelcome to Admin CLI")
        print("1  Login")
        print("2  Register as Admin")
        print("0  Exit")

        choice = input("Pick an option: ").strip()

        # Login block
        if choice == "1":
            username = input("Username: ")
            password = input("Password: ")
            data = {"username": username, "password": password}

            response = make_api_call(AUTH_BASE_URL, "/auth/login/", "POST", data)
            if response and response.status_code == 200:
                data = response.json()
                if data.get("is_staff"):
                    print(Fore.GREEN + "Login successful. Welcome Admin!")
                    show_command_table()
                    return True
                else:
                    print(Fore.RED + "Access Denied: You are not an admin.")
            else:
                print(Fore.RED + "Login failed. Try again.")

        # Admin registration block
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
                print(Fore.GREEN + "Registered successfully. Please login now.")
            else:
                print(Fore.RED + "Registration failed.")

        elif choice == "0":
            return None
        else:
            print("Invalid choice. Try again.")

# ========== Main Program Loop ==========

def main():
    """
    Entry point for the CLI. Loops through admin commands after login.
    """
    logged_in = auth_flow()
    if not logged_in:
        print("Exiting CLI. Goodbye.")
        return

    while True:
        choice = input("\nEnter your choice (0-8): ").strip()

        # Delete user'
        if choice == "1":
            user_id = input("Enter the user ID to delete: ")
            make_api_call(AUTH_BASE_URL, f"/auth/delete-user/{user_id}/", "DELETE")

        # Add user
        elif choice == "2":
            print("Adding a new user")
            username = input("Username: ")
            email = input("Email: ")
            password = input("Password: ")
            data = {"username": username, "email": email, "password": password}
            make_api_call(AUTH_BASE_URL, "/auth/register/", "POST", data)

        # List users
        elif choice == "3":
            print("Fetching all users...")
            make_api_call(AUTH_BASE_URL, "/auth/users/", "GET")

        # Delete review
        elif choice == "4":
            review_id = input("Enter the review ID to remove: ")
            make_api_call(LISTINGS_BASE_URL, f"/review-id/{review_id}", "DELETE")

        # Custom API test mode
        elif choice == "5":
            print("\n=== Custom API Tester ===")
            method = input("Enter HTTP method (GET, POST, PUT, DELETE): ").strip().upper()
            service = input("Which service? (auth/listings): ").strip().lower()
            base_url = AUTH_BASE_URL if service == "auth" else LISTINGS_BASE_URL
            endpoint = input("Enter API endpoint (start with /): ").strip()

            headers = {}
            use_headers = input("Add custom headers? (y/n): ").strip().lower()
            if use_headers == "y":
                while True:
                    key = input("Header Key (or press enter to stop): ").strip()
                    if not key:
                        break
                    value = input(f"Value for '{key}': ").strip()
                    headers[key] = value

            data = None
            if method in ["POST", "PUT", "PATCH"]:
                print("\nEnter request data:")
                data_mode = input("1 = raw JSON, 2 = key-value pairs: ").strip()

                if data_mode == "1":
                    raw_json = input("Enter JSON data: ").strip()
                    try:
                        data = json.loads(raw_json)
                    except json.JSONDecodeError:
                        print(Fore.RED + "Invalid JSON.")
                elif data_mode == "2":
                    data = {}
                    while True:
                        key = input("Key: ").strip()
                        if not key:
                            break
                        value = input("Value: ").strip()
                        try:
                            parsed_value = json.loads(value)
                        except json.JSONDecodeError:
                            parsed_value = value
                        data[key] = parsed_value

            print("\n📤 Sending Request...")
            try:
                response = requests.request(method, f"{base_url}{endpoint}", json=data, headers=headers)
                print(f"\n✅ Status: {response.status_code}")
                try:
                    print("Response JSON:")
                    print(json.dumps(response.json(), indent=2))
                except ValueError:
                    print("Response Text:")
                    print(response.text)
            except requests.exceptions.RequestException as e:
                print(Fore.RED + f"Request failed: {e}")

        # Add listing
        elif choice == "6":
            print("Adding a new listing...")
            name = input("Name: ").strip()
            description = input("Description: ").strip()
            neighborhood_overview = input("Neighborhood Overview: ").strip()

            while True:
                try:
                    price = float(input("Price: ").strip())
                    break
                except ValueError:
                    print("Please enter a valid number for price.")

            while True:
                try:
                    security_deposit = float(input("Security Deposit: ").strip())
                    break
                except ValueError:
                    print("Please enter a valid number for security deposit.")

            print("Address details:")
            city = input("  City: ").strip()
            suburb = input("  Suburb: ").strip()
            country = input("  Country: ").strip()

            listing_data = {
                "name": name,
                "description": description,
                "neighborhood_overview": neighborhood_overview,
                "price": price,
                "security_deposit": security_deposit,
                "address": {
                    "city": city,
                    "suburb": suburb,
                    "country": country
                }
            }

            make_api_call(LISTINGS_BASE_URL, "", "POST", listing_data)

        # Delete listing
        elif choice == "7":
            listing_id = input("Enter the listing ID to delete: ")
            make_api_call(LISTINGS_BASE_URL, f"/id/{listing_id}", "DELETE")

        # Help screen
        elif choice == "8":
            help_menu()

        # Exit program
        elif choice == "0":
            print("Exiting Admin CLI. Goodbye.")
            break

        else:
            print("Invalid option. Try again.")

# ========== Run ==========

if __name__ == "__main__":
    main()

