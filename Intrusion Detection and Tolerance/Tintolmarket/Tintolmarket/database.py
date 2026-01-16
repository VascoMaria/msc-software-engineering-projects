import sqlite3

# Conectar ao banco de dados SQLite (se não existir, será criado automaticamente)
conn = sqlite3.connect('database.db')


# Fechar a conexão com o banco de dados

def check_user_password(username):
    # Conectar ao banco de dados SQLite
    conn = sqlite3.connect('database.db')
    cursor = conn.cursor()

    # Executar a consulta SQL
    cursor.execute("SELECT password FROM users WHERE username = ?", (username,))
    
    # Obter o resultado da consulta
    result = cursor.fetchone()

    # Fechar a conexão com o banco de dados
    conn.close()

    # Retornar a senha se o usuário existir, caso contrário, retornar None
    if result:
        return result[0]  # Retorna a senha
    else:
        return None  # Usuário não encontrado

# Verificar se o usuário 'v' existe e obter sua senha
username = 'v'
password = check_user_password(username)

if password:
    print(f"A senha do usuário {username} é: {password}")
else:
    print(f"O usuário {username} não foi encontrado.")


conn.close()
