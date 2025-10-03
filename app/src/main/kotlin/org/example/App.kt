package org.example

import io.javalin.Javalin
import io.javalin.json.JavalinJackson
import org.example.model.User
import org.example.repository.UserRepositoryImpl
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

    val app = Javalin.create { config ->
        config.jsonMapper(JavalinJackson())
    }.start(8080)

    val repo = UserRepositoryImpl()

    app.get("/") { ctx ->
        val content = ClassLoader.getSystemClassLoader().getResource("static/index.html")?.readText()
        if (content != null) {
            ctx.html(content)
        } else {
            ctx.status(404).result("HTML file not found")
        }
    }

    app.get("/static/styles.css") { ctx ->
        val content = ClassLoader.getSystemClassLoader().getResource("static/styles.css")?.readText()
        if (content != null) {
            ctx.contentType("text/css").result(content)
        } else {
            ctx.status(404).result("CSS file not found")
        }
    }

    app.get("/users") { ctx ->
        val users = repo.readAll()
        ctx.json(users)
    }

    app.get("/users/{id}") { ctx ->
        val id = ctx.pathParam("id").toIntOrNull()
        if (id == null) {
            ctx.status(400)
            return@get
        }
        val user = repo.read(id)
        if (user == null) {
            ctx.status(404)
        } else {
            ctx.json(user)
        }
    }

    app.post("/users") { ctx ->
        val user = ctx.bodyAsClass(User::class.java)
        repo.create(user)
        ctx.status(201)
    }

    app.put("/users/{id}") { ctx ->
        val id = ctx.pathParam("id").toIntOrNull()
        if (id == null) {
            ctx.status(400)
            return@put
        }
        val user = ctx.bodyAsClass(User::class.java)
        repo.update(id, user)
        ctx.status(200)
    }

    app.delete("/users/{id}") { ctx ->
        val id = ctx.pathParam("id").toIntOrNull()
        if (id == null) {
            ctx.status(400)
            return@delete
        }
        repo.delete(id)
        ctx.status(200)
    }
}
