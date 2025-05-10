from django.urls import path
from .views import RegisterView, LoginView, profile_view

urlpatterns = [
    path('api/auth/register/', RegisterView.as_view(), name='register'),
    path('api/auth/login/', LoginView.as_view(), name='login'),
    path('api/auth/profile/', profile_view, name='profile'),
]
