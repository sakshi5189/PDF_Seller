package in.pdfseller;
import jakarta.persistence.*;
@Entity public class PaymentRequest {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
public Long productId; public String customerName,email,transactionId;
public String status="PENDING"; @Column(length=100) public String accessToken;
public PaymentRequest(){}
}