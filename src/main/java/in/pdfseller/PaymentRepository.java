package in.pdfseller;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PaymentRepository extends JpaRepository<PaymentRequest,Long>{
List<PaymentRequest> findAllByOrderByIdDesc();
Optional<PaymentRequest> findByAccessTokenAndStatus(String token,String status);
}