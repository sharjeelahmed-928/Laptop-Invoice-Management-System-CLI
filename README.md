<div align="center">

# 💻 Laptop Invoice Management System

### A role-based, command-line laptop sales and invoice management application

**Java · Data Structures & Algorithms · Supabase REST API**

[![Java](https://img.shields.io/badge/Java-JDK%2011%2B-orange?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Supabase](https://img.shields.io/badge/Database-Supabase-3ECF8E?logo=supabase&logoColor=white)](https://supabase.com/)
[![Interface](https://img.shields.io/badge/Interface-CLI-24292f?logo=windows-terminal&logoColor=white)](#)
[![Course](https://img.shields.io/badge/Course-CS--201-blue)](#)

*A semester project for the Data Structures and Algorithms course*  
**BS (CS-AI) · Semester III · Section C · Fall 2026**  
**Sukkur IBA University — Department of Computer Science**

</div>

---

## 📌 Overview

The **Laptop Invoice Management System** is a Java-based application designed to demonstrate how core Data Structures and Algorithms concepts can support a practical business workflow.

The system connects administrators, distributors, and shopkeepers through separate role-based command-line workspaces. It supports laptop catalogue management, warehouse stock handling, order processing, invoice generation, delivery tracking, and partial invoice payments.

The application runs entirely in the terminal. It uses Java's built-in `HttpClient` to communicate with Supabase through its REST API, so no GUI framework, Maven, or third-party Java library is required.

## ✨ Features

| Module | Capabilities |
|---|---|
| **Admin Control** | View, add, update, and deactivate laptop catalogue records; review orders, invoices, and payment records |
| **Distributor Workspace** | Manage warehouse stock; review incoming orders; approve or reject orders; update delivery status |
| **Shopkeeper Desk** | Browse available laptops; place normal or urgent orders; view personal orders, invoices, and shop inventory; make partial invoice payments |
| **Order & Stock Flow** | Reserve stock when an order is placed; release reserved quantity when an order is rejected; transfer reserved stock to shopkeeper inventory after approval |
| **Invoices & Payments** | Generate invoices after order approval; track pending delivery; record payment receipts and remaining invoice balances |
| **Account Registration** | Shopkeepers and distributors can sign up; administrator self-registration is disabled |

### 🔄 Order lifecycle

```text
Shopkeeper places an order
          │
          ▼
Stock quantity is reserved
          │
          ▼
Distributor reviews the order
       ┌──┴──┐
       │     │
    Reject  Approve
       │     │
       ▼     ▼
Reserved   Reserved stock moves
stock is   to shopkeeper inventory
released          │
                  ▼
           Invoice is generated
                  │
                  ▼
          Payment(s) are recorded
```

## 🧠 Data Structures & Algorithms

The project includes dedicated Java classes illustrating the following data structures:

| Data structure | Project class | Demonstration |
|---|---|---|
| Array | `InvoiceArray` | Stores invoice amounts and calculates their total |
| Linked List | `TransactionList` | Keeps a recent transaction list |
| Queue | `NormalOrderQueue` | First-in, first-out order handling example |
| Priority Queue | `UrgentOrderQueue` | Priority-based order handling example |
| Stack | `DraftActionStack` | Last-in, first-out draft action / undo example |
| Binary Search Tree | `LaptopBST` | Inserts and searches laptop IDs |
| Graph | `BusinessGraph` | Represents distributor-to-shopkeeper connections |
| HashMap | `LaptopMap` | Maps laptop IDs to model names |

> **Note:** These classes are educational DSA demonstrations included in the source code. The main application workflows also use Supabase for persistent business records.

## 🛠️ Technology Stack

- **Language:** Java (JDK 11 or newer)
- **Database:** Supabase (PostgreSQL)
- **Connectivity:** Java built-in `HttpClient` and Supabase REST API
- **Interface:** Command-Line Interface (CLI)
- **Build / Run:** Windows batch script (`run.bat`) using `javac` and `java`

## 📁 Project Structure

```text
Laptop Invoice Management System/
│
├── database/
│   └── schema.sql
│
├── src/
│   └── main/
│       └── java/
│           ├── app/
│           │   └── Main.java
│           ├── database/
│           │   └── Database.java
│           ├── dsa/
│           │   ├── BusinessGraph.java
│           │   ├── DraftActionStack.java
│           │   ├── InvoiceArray.java
│           │   ├── LaptopBST.java
│           │   ├── LaptopMap.java
│           │   ├── NormalOrderQueue.java
│           │   ├── TransactionList.java
│           │   └── UrgentOrderQueue.java
│           ├── menu/
│           │   ├── AdminMenu.java
│           │   ├── DistributorMenu.java
│           │   ├── MenuHelper.java
│           │   └── ShopkeeperMenu.java
│           ├── model/
│           │   └── OrderLine.java
│           └── util/
│               ├── ConsoleUI.java
│               └── Input.java
│
├── config.properties.example
├── config.properties
├── run.bat
└── README.md
```

## ⚙️ Getting Started

### 1. Requirements

Before running the application, make sure you have:

- Windows operating system
- JDK 11 or newer installed
- A Supabase project with the Data API enabled
- An active internet connection

Verify your Java installation:

```powershell
java -version
javac -version
```

Both commands should report a working Java installation.

### 2. Set up the Supabase database

1. Create or open your Supabase project.
2. Navigate to **SQL Editor** in the Supabase dashboard.
3. Open `database/schema.sql` from this repository.
4. Copy the complete SQL script into the SQL Editor.
5. Run the script and confirm that it completes successfully.

For a fresh project, the script creates the database objects and demo data required by the application, including the account-registration function.

**Using an existing database?** Review the SQL script and your existing records before applying schema or stock-reservation changes. Do not perform a destructive reset on data you need.

### 3. Configure the application

1. Copy `config.properties.example`.
2. Rename the copy to `config.properties`.
3. Add your Supabase Project URL and Publishable key (or legacy anon key):

```properties
supabase.url=https://YOUR-PROJECT-REF.supabase.co
supabase.key=YOUR-PUBLISHABLE-OR-ANON-KEY
```

Find these values in your Supabase project settings.

⚠️ **Important:** Use only the public Publishable key or legacy anon key in this desktop application. Never put a `service_role` key or another secret key in the project. Keep your local `config.properties` private.

### 4. Compile and run

Make sure `config.properties` is present in the project root, then double-click:

```text
run.bat
```

Or open PowerShell in the project folder and run:

```powershell
.\run.bat
```

The script will:

1. Check that the configuration file exists.
2. Create a fresh `out` directory.
3. Compile all Java source files using `javac`.
4. Launch the application using `java`.

No Maven installation or external Java libraries are required.

## 🔐 Demo Login Accounts

The database schema includes the following demo accounts:

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Distributor | `distributor` | `dist123` |
| Shopkeeper | `shopkeeper` | `shop123` |

Use these accounts to explore the role-specific menus after setting up the database.

**Before sharing a database:** Change or replace the demo credentials. Do not use the demo accounts for real business operations.

## 📝 Account Registration

From the opening screen:

- Choose **Shopkeeper** or **Distributor** to access that role's login and sign-up options.
- Sign-up collects the user's name, shop/business name, username, password, and password confirmation.
- Choose **Admin** to open the administrator login.
- Administrator self-registration is intentionally unavailable.
- Choose **Exit** to close the application.

Run the complete updated `database/schema.sql` before using sign-up. The script defines the `register_business_account` database function used to create the login record and corresponding business profile together.

## ⚠️ Security & Usage Notice

This project is developed for **academic demonstration and learning purposes**. Its current authentication and database configuration are not suitable for production or real customer information.

The application uses a public Supabase key and a custom `app_users` table with demo credentials. The current broad anonymous database policies do not provide secure role-based authorization, and the desktop client cannot securely establish a user's identity merely by sending a user ID.

**Do not use this version to store real customer, payment, or business data.**

A production deployment would require a trusted backend, Supabase Auth, restrictive Row Level Security policies, and secure credential handling. Do not expose service-role or secret keys in a client application.

## 👥 Project Team

**BS (CS-AI) — Semester III, Section C**  
**Course:** CS-201 — Data Structures  
**Semester:** Fall 2026

| Name | CMS ID |
|---|---|
| Sharjeel Ahmed | `023-25-0184` |
| Muhammad Naeem | `023-25-0168` |
| Owais Ali | `023-25-0175` |

**Submitted to:** Dr. Faheem Akhtar Rajput  
**Department of Computer Science**  
**Sukkur IBA University**

## 🎥 Project Demonstration

**Video Presentation:** https://youtu.be/IEOrcTe6APQ

The project presentation should demonstrate the application running, explain the design and key implementation choices, and introduce the major workflows and DSA concepts.

---

<div align="center">

**Built as a Data Structures & Algorithms semester project**

*Sukkur IBA University · Fall 2026*

</div>
