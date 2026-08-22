# AquaTrack Backend 🌊

AquaTrack is a role-based digital platform built to streamline and modernize traditional water delivery networks. It replaces manual, error-prone paper logs with automated delivery scheduling, precise billing structures, and data-driven monthly insights.

This repository hosts the **Backend API** built using Spring Boot.

## 🚀 Project Overview
In many urban residential sectors, water supply delivery depends entirely on paper slips, word-of-mouth plant discovery, and manual counting at the end of the month. AquaTrack eliminates paper loss, delivery disputes, and opaque scheduling by mapping three primary user workflows into a single system:
1. **Customers:** Browse verified local water plants, manage subscriptions, track delivery calendars, and view digital invoices.
2. **Plant Owners:** Register operational areas, monitor active queues, log daily deliveries, and view automated business metrics.
3. **Administrators:** Approve or reject plant entries, manage platform regions, and view city-wide utility reports.

## 🛠️ Tech Stack & Architecture
* **Framework:** Spring Boot (REST API architecture)
* **Security:** Spring Security + JSON Web Tokens (JWT) for secure, stateless role-based authorization
* **Database:** MySQL (Relational schema modeling complex foreign-key associations across logs, users, and billing metrics)
* **AI Integration:** Spring AI (`ChatClient`) utilized to safely generate personalized, human-readable narrative summaries over calculated invoice records
* **Reporting:** iText engine for converting programmatic summaries and tabular data into clean monthly report PDFs
* **Automation:** Automated scheduler (`@Scheduled`) to compile delivery records and issue end-of-month client statements without manual computation

## 📊 Relational Database Design
The core business engine routes relationships among several foundational database models:
* `User` & `Plant` (Owner registration status management)
* `Subscription` vs `OneOffOrder` (Divergent customer purchase paths)
* `DeliveryLog` (A dynamic calendar tracking daily delivery anomalies, extra requests, or skipped stops)
* `Invoice` (Calculated using exact operational logs: `Invoice.amount = Σ(DeliveryLog.cans_delivered) × price_per_can`)

## 📈 Core Business Logic & Rules
Unlike static SaaS applications, invoices are derived strictly from *what actually happened* rather than fixed subscription plans. If a customer skips a day or calls in extra cans, the `DeliveryLog` updates the database state directly, ensuring complete transparency and zero disputes at the month-end automated job run.
