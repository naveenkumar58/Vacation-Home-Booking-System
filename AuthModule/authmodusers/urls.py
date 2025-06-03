from django.urls import path

from .views import delete_own_account
from .views import (
    RegisterView,
    LoginView,
    profile_view,
    GetAllUsersView,
    delete_user,
    delete_own_account  
)

urlpatterns = [
    path('register/', RegisterView.as_view(), name='register'),
    path('login/', LoginView.as_view(), name='login'),
    path('profile/', profile_view, name='profile'),
    path('users/', GetAllUsersView.as_view(), name='get_users'),
    path('delete-user/<int:user_id>/', delete_user, name='delete_user'),  # Admin only
    path('delete-self/', delete_own_account, name='delete_own_account'),  # For regular users
]