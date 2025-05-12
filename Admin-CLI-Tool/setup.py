from setuptools import setup
from rich import print

print("[bold green]✅ User suspended successfully![/bold green]")
print("[yellow]Calling API...[/yellow]")

setup(
    name='admin-cli',
    version='0.1',
    py_modules=['admin_cli'],
    install_requires=[
        'requests',
    ],
    entry_points='''
        [console_scripts]
        admin-cli=admin_cli:main
    ''',
)
