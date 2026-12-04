PDF SELLER — WEBSITE-ONLY DELIVERY

1. Backup your old project folder. Extract this ZIP and open the extracted folder in VS Code.
2. Open src/main/resources/application.properties and set:
   - spring.datasource.username and spring.datasource.password to your MySQL credentials
   - seller.upi-id to your UPI ID
   - seller.name to your store name
   - seller.admin-password to a NEW strong password
   - seller.base-url=http://localhost:8080 for local testing
3. Existing MySQL database name remains pdf_seller. Hibernate ddl-auto=update updates tables; it does not intentionally drop them. Copy your old uploads folder into this new project folder to retain already uploaded PDFs.
4. Run in VS Code PowerShell:
   & "C:\Users\HP\.pdfseller-tools\apache-maven-3.9.11\bin\mvn.cmd" spring-boot:run
5. Store: http://localhost:8080/
   Admin: http://localhost:8080/admin?key=YOUR_NEW_ADMIN_PASSWORD
6. Upload a PDF. Customer pays using UPI QR, enters name/email/reference ID and submits.
7. You manually verify actual payment in your UPI/bank app, then click Approve.
8. The customer's submitted page polls every 3 seconds. Once approved, a View PDF now button appears automatically. No email is sent.
9. localhost is accessible only on your computer. To serve real customers remotely, deploy to a public HTTPS host and change seller.base-url to that public URL.
10. The PDF viewer is not DRM; customers may still save/capture content. Protect the private access link.
