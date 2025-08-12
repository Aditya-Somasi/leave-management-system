# 📅 Mini Leave Management System

A **Spring Boot + MySQL** based Leave Management System for a startup with 50 employees (scalable to 500).  
It allows HR to add employees, manage leave requests, and track leave balances.  
Built as part of an assignment with a focus on **edge case handling** and **clean API design**.

---

## 🚀 Features

### Employee Management
- Add new employees with details:
  - Name
  - Email (unique)
  - Department
  - Joining Date
  - Default leave balance (20 days/year)

### Leave Management
- Employees can apply for leave (start date, end date, reason).
- HR can approve or reject leave requests.
- Leave balance auto-updates on approval.
- View leave balance for any employee.
- View all leave requests or filter by employee.

### Validations & Edge Cases
- Cannot apply for leave before joining date.
- Cannot apply for more days than available balance.
- Cannot apply if overlapping with another approved or pending leave.
- End date must be on/after start date.
- Employee must exist before applying or approving leave.
- Prevents approving/rejecting already processed requests.

---

## 🛠 Tech Stack

- **Backend:** Spring Boot 3.x
- **Database:** MySQL 8.x
- **ORM:** Spring Data JPA (Hibernate)
- **Validation:** Jakarta Bean Validation
- **Build Tool:** Maven
- **Testing:** Postman (manual API testing)

---

## 📂 Project Structure

src/main/java/com/symplora/employeeportal

│── controller 

│── dto 

│── exception

│── model 

│── repository 

│── service 


---

## ⚙️ Setup & Installation

### 1. Clone the repository
```bash
git clone https://github.com/Aditya-Somasi/leave-management-system.git
cd leave-management-system
```
## Configure MYSQL
### 2. Create database


CREATE DATABASE leave_management;


### Update src/main/resources/application.properties with your MySQL username/password:


```bash
spring.datasource.username=root
spring.datasource.password=your_password
```

## API Endpoints

| Method | Endpoint                      | Description          |
| ------ | ----------------------------- | -------------------- |
| POST   | `/api/employees`              | Add new employee     |
| GET    | `/api/employees/{id}/balance` | Get leave balance    |
| GET    | `/api/employees/{id}`         | Get employee details |

### Example Request
```bash
POST /api/employees
{
  "name": "John Doe",
  "email": "john@example.com",
  "department": "Engineering",
  "joiningDate": "2025-08-01"
}
```

## Leaves

| Method | Endpoint                                    | Description             |
| ------ | ------------------------------------------- | ----------------------- |
| POST   | `/api/leaves`                               | Apply for leave         |
| PUT    | `/api/leaves/{leaveId}/approve?hrId={hrId}` | Approve leave           |
| PUT    | `/api/leaves/{leaveId}/reject?hrId={hrId}`  | Reject leave            |
| GET    | `/api/leaves`                               | Get all leave requests  |
| GET    | `/api/leaves/employee/{employeeId}`         | Get leaves for employee |

### Example Request

``` bash
POST /api/leaves
{
  "employeeId": 1,
  "startDate": "2025-08-10",
  "endDate": "2025-08-12",
  "reason": "Family event"
}
```

## Testing

A Postman collection is provided in leave-management.postman_collection.json with:

Add Employee

Get Employee Balance

Apply Leave

Approve Leave

Reject Leave

Get All Leaves

Get Leaves by Employee

## Edge Cases Handled



Applying before joining date

Applying for more than available balance

Overlapping leave requests

End date before start date

Non-existent employee or leave request

Preventing double approval/rejection

## Potential Improvements

Role-based access control (HR/Admin vs Employee).

Authentication & authorization (Spring Security + JWT).

Email notifications for approvals/rejections.

Frontend UI (React/Angular).

Leave accrual system (monthly/annual refresh).

Public holiday calendar integration.

