from rest_framework import serializers
from django.contrib.auth.models import User
from rest_framework.validators import UniqueValidator

class RegisterSerializer(serializers.ModelSerializer):
    email = serializers.EmailField(
        required=True,
        validators=[UniqueValidator(queryset=User.objects.all())]
    )
    password = serializers.CharField(write_only=True, min_length=6)
    admin_code = serializers.CharField(write_only=True, required=False)  # 🔑 optional field

    class Meta:
        model = User
        fields = ('username', 'email', 'password', 'admin_code')  # include admin_code

    def create(self, validated_data):
        admin_code = validated_data.pop('admin_code', None)  # safely extract or default to None

        user = User.objects.create_user(
            username=validated_data['username'],
            email=validated_data['email'],
            password=validated_data['password']
        )

        if admin_code == "make_me_staff":  # your secret code
            user.is_staff = True
            user.save()

        return user
