package org.example

import org.example.model.User
import org.example.model.UserCreate
import org.example.model.UserUpdate
import org.example.repository.UserRepository
import org.example.repository.UserRepositoryImpl
import org.http4k.core.*
import org.http4k.core.Method.*
import org.http4k.core.Status.Companion.BAD_REQUEST
import org.http4k.core.Status.Companion.NOT_FOUND
import org.http4k.core.Status.Companion.OK
import org.http4k.format.Jackson.auto
import org.http4k.lens.Path
import org.http4k.routing.bind
import org.http4k.routing.routes
import org.http4k.routing.static
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.example.persistence.UsersTable

fun main() {
    // Database connection
    Database.connect("jdbc:sqlite:data.db", "org.sqlite.JDBC")

    // Create table
    transaction {
        SchemaUtils.create(UsersTable)
    }

    val userRepository: UserRepository = UserRepositoryImpl()

    // Lenses
    val userLens = Body.auto<User>().toLens()
    val userCreateLens = Body.auto<UserCreate>().toLens()
    val userUpdateLens = Body.auto<UserUpdate>().toLens()
    val usersLens = Body.auto<List<User>>().toLens()

    // Routes
    val app = routes(
        "/" bind GET to { request: Request ->
            val html = """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>CRUD con http4k y Kotlin</title>
                    <style>
                        body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }
                        .container { max-width: 800px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
                        h1 { color: #333; text-align: center; }
                        .form-group { margin-bottom: 15px; }
                        label { display: block; margin-bottom: 5px; font-weight: bold; }
                        input[type="text"], input[type="email"] { width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px; }
                        button { background: #007bff; color: white; padding: 10px 15px; border: none; border-radius: 4px; cursor: pointer; }
                        button:hover { background: #0056b3; }
                        .user-list { margin-top: 20px; }
                        .user-item { border: 1px solid #ddd; padding: 10px; margin-bottom: 10px; border-radius: 4px; display: flex; justify-content: space-between; align-items: center; }
                        .user-info { flex-grow: 1; }
                        .user-actions button { margin-left: 5px; }
                        .edit-form { display: none; margin-top: 10px; padding: 10px; background: #f9f9f9; border-radius: 4px; }
                        .success { color: green; }
                        .error { color: red; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h1>CRUD con http4k y Kotlin</h1>

                        <div id="message"></div>

                        <h2>Crear Usuario</h2>
                        <div class="form-group">
                            <label for="name">Nombre:</label>
                            <input type="text" id="name" required>
                        </div>
                        <div class="form-group">
                            <label for="email">Email:</label>
                            <input type="email" id="email" required>
                        </div>
                        <button onclick="createUser()">Crear Usuario</button>

                        <h2>Lista de Usuarios</h2>
                        <button onclick="loadUsers()">Cargar Usuarios</button>
                        <div id="userList" class="user-list"></div>
                    </div>

                    <script>
                        const API_BASE = '';

                        function showMessage(text, type = 'success') {
                            const messageDiv = document.getElementById('message');
                            messageDiv.innerHTML = '<div class="' + type + '">' + text + '</div>';
                            setTimeout(() => { messageDiv.innerHTML = ''; }, 3000);
                        }

                        async function createUser() {
                            const name = document.getElementById('name').value;
                            const email = document.getElementById('email').value;

                            if (!name || !email) {
                                showMessage('Por favor complete todos los campos', 'error');
                                return;
                            }

                            try {
                                const response = await fetch(API_BASE + '/users', {
                                    method: 'POST',
                                    headers: { 'Content-Type': 'application/json' },
                                    body: JSON.stringify({ name: name, email: email })
                                });

                                if (response.ok) {
                                    showMessage('Usuario creado exitosamente');
                                    document.getElementById('name').value = '';
                                    document.getElementById('email').value = '';
                                    loadUsers();
                                } else {
                                    showMessage('Error al crear usuario', 'error');
                                }
                            } catch (error) {
                                showMessage('Error de conexión', 'error');
                            }
                        }

                        async function loadUsers() {
                            try {
                                const response = await fetch(API_BASE + '/users');
                                const users = await response.json();
                                displayUsers(users);
                            } catch (error) {
                                showMessage('Error al cargar usuarios', 'error');
                            }
                        }

                        function displayUsers(users) {
                            const userList = document.getElementById('userList');
                            userList.innerHTML = '';

                            users.forEach(function(user) {
                                const userDiv = document.createElement('div');
                                userDiv.className = 'user-item';
                                userDiv.innerHTML =
                                    '<div class="user-info">' +
                                        '<strong>ID: ' + user.id + '</strong><br>' +
                                        'Nombre: ' + user.name + '<br>' +
                                        'Email: ' + user.email +
                                    '</div>' +
                                    '<div class="user-actions">' +
                                        '<button onclick="editUser(' + user.id + ')">Editar</button>' +
                                        '<button onclick="deleteUser(' + user.id + ')" style="background: #dc3545;">Eliminar</button>' +
                                    '</div>' +
                                    '<div id="editForm' + user.id + '" class="edit-form">' +
                                        '<input type="text" id="editName' + user.id + '" value="' + user.name + '" required>' +
                                        '<input type="email" id="editEmail' + user.id + '" value="' + user.email + '" required>' +
                                        '<button onclick="updateUser(' + user.id + ')">Actualizar</button>' +
                                        '<button onclick="cancelEdit(' + user.id + ')">Cancelar</button>' +
                                    '</div>';
                                userList.appendChild(userDiv);
                            });
                        }

                        function editUser(id) {
                            document.getElementById('editForm' + id).style.display = 'block';
                        }

                        function cancelEdit(id) {
                            document.getElementById('editForm' + id).style.display = 'none';
                        }

                        async function updateUser(id) {
                            const name = document.getElementById('editName' + id).value;
                            const email = document.getElementById('editEmail' + id).value;

                            try {
                                const response = await fetch(API_BASE + '/users/' + id, {
                                    method: 'PUT',
                                    headers: { 'Content-Type': 'application/json' },
                                    body: JSON.stringify({ name: name, email: email })
                                });

                                if (response.ok) {
                                    showMessage('Usuario actualizado');
                                    cancelEdit(id);
                                    loadUsers();
                                } else {
                                    showMessage('Error al actualizar usuario', 'error');
                                }
                            } catch (error) {
                                showMessage('Error de conexión', 'error');
                            }
                        }

                        async function deleteUser(id) {
                            if (!confirm('¿Está seguro de que desea eliminar este usuario?')) return;

                            try {
                                const response = await fetch(API_BASE + '/users/' + id, {
                                    method: 'DELETE'
                                });

                                if (response.ok) {
                                    showMessage('Usuario eliminado');
                                    loadUsers();
                                } else {
                                    showMessage('Error al eliminar usuario', 'error');
                                }
                            } catch (error) {
                                showMessage('Error de conexión', 'error');
                            }
                        }

                        // Load users on page load
                        loadUsers();
                    </script>
                </body>
                </html>
            """.trimIndent()
            Response(OK).header("Content-Type", "text/html").body(html)
        },

        "/users" bind GET to { request: Request ->
            val users = userRepository.readAll()
            usersLens.inject(users, Response(OK))
        },

        "/users" bind POST to { request: Request ->
            val userCreate = userCreateLens.extract(request)
            val user = User(0, userCreate.name, userCreate.email) // ID will be auto-generated
            userRepository.create(user)
            Response(OK).body("User created")
        },

        "/users/{id}" bind GET to { request: Request ->
            val id = request.uri.path.split("/").getOrNull(2)?.toIntOrNull()
            if (id == null) {
                Response(BAD_REQUEST).body("Invalid ID")
            } else {
                val user = userRepository.read(id)
                if (user != null) {
                    userLens.inject(user, Response(OK))
                } else {
                    Response(NOT_FOUND).body("User not found")
                }
            }
        },

        "/users/{id}" bind PUT to { request: Request ->
            val id = request.uri.path.split("/").getOrNull(2)?.toIntOrNull()
            if (id == null) {
                Response(BAD_REQUEST).body("Invalid ID")
            } else {
                try {
                    val userUpdate = userUpdateLens.extract(request)
                    val user = User(id, userUpdate.name, userUpdate.email)
                    userRepository.update(id, user)
                    Response(OK).body("User updated")
                } catch (e: Exception) {
                    Response(BAD_REQUEST).body("Invalid request body")
                }
            }
        },

        "/users/{id}" bind DELETE to { request: Request ->
            val id = request.uri.path.split("/").getOrNull(2)?.toIntOrNull()
            if (id == null) {
                Response(BAD_REQUEST).body("Invalid ID")
            } else {
                userRepository.delete(id)
                Response(OK).body("User deleted")
            }
        }
    )

    // Start server
    val server = app.asServer(Jetty(8080)).start()
    println("Server started on http://localhost:8080")
    println("Available endpoints:")
    println("GET /users - List all users")
    println("POST /users - Create user (JSON body: {\"name\":\"Name\",\"email\":\"email@example.com\"})")
    println("GET /users/{id} - Get user by ID")
    println("PUT /users/{id} - Update user (JSON body: {\"name\":\"Name\",\"email\":\"email@example.com\"})")
    println("DELETE /users/{id} - Delete user")

    // Keep server running
    server.block()
}
