This is the backend of an e-commerce application built using **Spring Boot**. 
It provides REST APIs for user authentication, product management, and order management. 
JWT (JSON Web Token) is used for authentication and authorization. 

feature::
**User Authentication & Authorization**
  - Login and Logout
  - JWT-based authentication
  - Role-based access (`USER` and `ADMIN`)
- **User Management**
  - Register new users
  - Fetch user details (Admin can fetch all users)
  - Role-based data access
- **Product Management**
  - Add, delete, and fetch products (Admin restricted)
  - Fetch product by ID
- **Order Management**
  - Place orders
  - Fetch orders by user
  - Fetch all orders (Admin only)
- **Secure APIs**
  - Spring Security integration
  - Role-based access for sensitive operations
