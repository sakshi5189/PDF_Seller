package in.pdfseller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.*; import java.util.*; import java.security.SecureRandom;
import java.util.Base64; import java.io.ByteArrayOutputStream;
import com.google.zxing.*; import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
@Controller public class WebController {
private final ProductRepository products; private final PaymentRepository payments;
private final Path uploadDir=Paths.get("uploads").toAbsolutePath().normalize();
@Value("${seller.upi-id}") private String upiId;
@Value("${seller.name:PDF Store}") private String sellerName;
@Value("${seller.admin-password}") private String adminPassword;
@Value("${seller.base-url:http://localhost:8080}") private String baseUrl;
public WebController(ProductRepository p,PaymentRepository r){products=p;payments=r;try{Files.createDirectories(uploadDir);}catch(Exception e){throw new RuntimeException(e);}}
@GetMapping("/") public String home(Model m){m.addAttribute("products",products.findAll());return "index";}
@GetMapping("/p/{id}") public String product(@PathVariable Long id,Model m){Product p=products.findById(id).orElseThrow();m.addAttribute("p",p);m.addAttribute("upiId",upiId);m.addAttribute("qr",qr("upi://pay?pa="+upiId+"&pn="+sellerName.replace(" ","%20")+"&am="+p.price+"&cu=INR&tn=PDF%20purchase%20"+p.id));return "product";}
@PostMapping("/buy/{id}") public String buy(@PathVariable Long id,@RequestParam String customerName,@RequestParam String email,@RequestParam String transactionId,Model m){Product p=products.findById(id).orElseThrow();PaymentRequest r=new PaymentRequest();r.productId=id;r.customerName=customerName;r.email=email;r.transactionId=transactionId;payments.save(r);m.addAttribute("requestId",r.id);return "submitted";}
@GetMapping("/payment-status/{id}") @ResponseBody public Map<String,Object> paymentStatus(@PathVariable Long id){PaymentRequest r=payments.findById(id).orElseThrow();Map<String,Object>x=new HashMap<>();x.put("status",r.status);if("APPROVED".equals(r.status))x.put("accessUrl",baseUrl+"/access/"+r.accessToken);return x;}
@GetMapping("/admin") public String admin(@RequestParam(required=false) String key,Model m){if(!adminPassword.equals(key)){m.addAttribute("error","Invalid admin password");return "admin-login";}m.addAttribute("requests",payments.findAllByOrderByIdDesc());m.addAttribute("products",products.findAll());m.addAttribute("key",key);return "admin";}
@PostMapping("/admin/upload") public String upload(@RequestParam String key,@RequestParam String title,@RequestParam String description,@RequestParam double price,@RequestParam MultipartFile pdf){checkKey(key);try{if(pdf.isEmpty()||pdf.getOriginalFilename()==null||!pdf.getOriginalFilename().toLowerCase().endsWith(".pdf")||price<=0)throw new IllegalArgumentException("Select a PDF and enter a valid price.");String name=UUID.randomUUID()+".pdf";Files.copy(pdf.getInputStream(),uploadDir.resolve(name));products.save(new Product(title,description,price,name));}catch(Exception e){throw new RuntimeException(e);}return "redirect:/admin?key="+key;}
@PostMapping("/admin/approve/{id}") public String approve(@PathVariable Long id,@RequestParam String key){checkKey(key);PaymentRequest r=payments.findById(id).orElseThrow();if(!"APPROVED".equals(r.status)){r.status="APPROVED";byte[]b=new byte[24];new SecureRandom().nextBytes(b);r.accessToken=Base64.getUrlEncoder().withoutPadding().encodeToString(b);payments.save(r);}return "redirect:/admin?key="+key;}
@PostMapping("/admin/reject/{id}") public String reject(@PathVariable Long id,@RequestParam String key){checkKey(key);PaymentRequest r=payments.findById(id).orElseThrow();r.status="REJECTED";payments.save(r);return "redirect:/admin?key="+key;}
@GetMapping("/access/{token}") public String access(@PathVariable String token,Model m){PaymentRequest r=payments.findByAccessTokenAndStatus(token,"APPROVED").orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));Product p=products.findById(r.productId).orElseThrow();m.addAttribute("p",p);m.addAttribute("token",token);return "view";}
@GetMapping("/view-file/{token}") public ResponseEntity<byte[]> viewFile(@PathVariable String token){PaymentRequest r=payments.findByAccessTokenAndStatus(token,"APPROVED").orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));Product p=products.findById(r.productId).orElseThrow();try{byte[]d=Files.readAllBytes(uploadDir.resolve(p.storedFilename));return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,"inline; filename=\"document.pdf\"").body(d);}catch(Exception e){return ResponseEntity.notFound().build();}}
private void checkKey(String key){if(!adminPassword.equals(key))throw new ResponseStatusException(HttpStatus.FORBIDDEN);}
private String qr(String value){try{var matrix=new QRCodeWriter().encode(value,BarcodeFormat.QR_CODE,260,260);ByteArrayOutputStream out=new ByteArrayOutputStream();MatrixToImageWriter.writeToStream(matrix,"PNG",out);return "data:image/png;base64,"+Base64.getEncoder().encodeToString(out.toByteArray());}catch(Exception e){return "";}}
}