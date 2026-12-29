# 🏋️ IRON GYM – Gym Management System

A second-year team project at **Damanhour National University** (Faculty of Computers and Information) that combines three courses in one system:

- **Web Development** – a responsive Arabic gym website (HTML, CSS, JavaScript, PHP)
- **Database Systems** – a MySQL database that stores member registrations, plus a password-protected admin panel
- **Data Structures** – a Java backend built on **9 data structures written from scratch** (no `java.util` collections), with a live web dashboard and performance benchmarks

![Website home page](docs/screenshots/website-home.jpg)

---

## ✨ Features

### Website (`iron_gym/`)
- Home, Programs & Schedule, Pricing, BMI Calculator, About and Contact pages
- Registration form that saves members to MySQL through a PHP API (`api/register.php`)
- Admin panel (`admin/`) with login to review registrations
- Responsive design for desktop and mobile

### Data Structures (`ds-java/`)
Every structure is implemented by hand, each with its own `Node` class:

| Structure | Used for in the system |
|---|---|
| Singly Linked List (with tail) | Members in registration order |
| Doubly Linked List (with tail) | Members sorted by name (A→Z from head, Z→A from tail) |
| Singly Linked List | Operations log, newest first |
| Doubly Linked List | Today's attendance with Previous / Next navigation |
| Array Stack / Linked Stack | Undo (10 steps or unlimited) |
| Circular Array Queue / Linked Queue | Registration review queue |
| Fixed Array | The gym's 4 membership plans (O(1) index access) |

- **Live dashboard** served by a small Java HTTP server on `localhost:8080` – new registrations from the website appear within seconds and enter the review queue automatically
- **Benchmarks** comparing the structures on 100, 1,000 and 10,000 elements

![Data structures dashboard](docs/screenshots/ds-dashboard.jpg)

![Benchmarks](docs/screenshots/benchmarks.jpg)

---

## 🛠️ Tech Stack

`Java 17` · `HTML5` · `CSS3` · `JavaScript` · `PHP` · `MySQL / MariaDB` · `JDBC` · `XAMPP`

## 📁 Project Structure

```
iron-gym/
├── iron_gym/            # Website (HTML / CSS / JS / PHP)
│   ├── api/             # register.php – saves registrations
│   ├── admin/           # admin login + registrations panel
│   ├── database.sql     # creates the iron_gym database
│   └── config.php       # database + admin settings
├── ds-java/             # Data structures part (Java)
│   ├── src/gym/ds/      # the 9 hand-written data structures
│   ├── src/gym/db/      # MySQL connection (same iron_gym database)
│   ├── src/gym/service/ # GymService (all operations) + Benchmark
│   ├── src/gym/web/     # mini HTTP server for the dashboard
│   ├── web/             # dashboard.html
│   └── run.bat / run.sh
└── docs/                # screenshots + Arabic setup guide
```

## 🚀 How to Run

**Requirements:** [XAMPP](https://www.apachefriends.org/) (Apache + MySQL + PHP) and Java JDK 17+.

1. Copy the `iron_gym` folder into `C:\xampp\htdocs\`.
2. Start **Apache** and **MySQL** from the XAMPP Control Panel.
3. Open `http://localhost/phpmyadmin` → **Import** → choose `iron_gym/database.sql`.
4. Open the website: `http://localhost/iron_gym/`
5. Run the data structures dashboard: double-click `ds-java/run.bat` (Windows) or run `sh ds-java/run.sh` (Mac/Linux), then open `http://localhost:8080`.

> If MySQL is not running, the Java part starts in **demo mode** with sample data.
>
> The demo admin password is `ChangeMe123!` – generate your own hash before deploying (see the comment in `config.php`).

A detailed setup guide in Arabic is in [`docs/SETUP_AR.txt`](docs/SETUP_AR.txt).

## 👥 Team

- Yosef Magdy
- Ahmed Nashaat
- Samy Mahmoud
- Fouad Mohamed
- Mohamed Abdelrahman

---

*Built as a course project for Data Structures, Database Systems and Web Development – Damanhour National University, 2026.*
