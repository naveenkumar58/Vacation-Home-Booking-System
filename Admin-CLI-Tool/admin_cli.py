import argparse
import requests

def real_api_call(endpoint, method="GET", data=None):
    url = f"http://localhost:9090{endpoint}"  # backend api
    response = requests.request(method, url, json=data)
    print(f"\n📡 {method} {url}")
    print(f"🧾 Status: {response.status_code}")
    print(f"📬 Response: {response.text}\n")

def list_users_func(args):
    print("Listing all users...")

def review_user_func(args):
    print(f"Reviewing activity for user {args.user_id}...")
    
# User actions
def suspend_user(args):
    real_api_call(f"/users/{args.user_id}/suspend", "POST")

def reinstate_user(args):
   real_api_call(f"/users/{args.user_id}/reinstate", "POST")

# Listing actions
def approve_listing(args):
    real_api_call(f"/listings/{args.listing_id}/approve", "POST")

def reject_listing(args):
    real_api_call(f"/listings/{args.listing_id}/reject", "POST", {"reason": args.reason})

# Review actions
def flag_review(args):
    real_api_call(f"/reviews/{args.review_id}/flag", "POST", {"reason": args.reason})

def delete_review(args):
    real_api_call(f"/listings/review-id/{args.review_id}", "DELETE")

# API testing
def test_api(args):
    import json
    data = json.loads(args.data) if args.data else None
    real_api_call(args.endpoint, args.method.upper(), data)

def main():
    parser = argparse.ArgumentParser(description="🛠 Admin CLI Tool")
    subparsers = parser.add_subparsers(dest="command", required=True)

    user_parser = subparsers.add_parser("user", help="User moderation")
    user_subparsers = user_parser.add_subparsers(dest="action", required=True)

    # suspend user
    suspend = user_subparsers.add_parser("suspend")
    suspend.add_argument("user_id")
    suspend.set_defaults(func=suspend_user)

    # reinstate user
    reinstate = user_subparsers.add_parser("reinstate")
    reinstate.add_argument("user_id")
    reinstate.set_defaults(func=reinstate_user)

     # list users
    list_users = user_subparsers.add_parser("list", help="List all users")
    list_users.set_defaults(func=list_users_func)

     # review user
    review = user_subparsers.add_parser("review", help="Review user activity")
    review.add_argument("user_id", help="ID of the user to review")
    review.set_defaults(func=review_user_func)

    test_parser = subparsers.add_parser("test", help="Test API endpoints")
    test_parser.add_argument("method", choices=["GET", "POST", "PUT", "DELETE"])
    test_parser.add_argument("endpoint")
    test_parser.add_argument("--data", help='JSON string like \'{"key": "value"}\'')
    test_parser.set_defaults(func=test_api)
    
    # Top-level "review" command
    review_parser = subparsers.add_parser("review", help="Review moderation")
    review_subparsers = review_parser.add_subparsers(dest="action", required=True)

    # review delete
    delete_parser = review_subparsers.add_parser("delete", help="Delete a review")
    delete_parser.add_argument("review_id")
    delete_parser.set_defaults(func=delete_review)

    # review flag 
    flag_parser = review_subparsers.add_parser("flag", help="Flag a review")
    flag_parser.add_argument("review_id")
    flag_parser.add_argument("reason")
    flag_parser.set_defaults(func=flag_review)

    args = parser.parse_args()
    args.func(args)

if __name__ == "__main__":
    main()
