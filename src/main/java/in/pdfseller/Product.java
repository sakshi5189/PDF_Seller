package in.pdfseller;
import jakarta.persistence.*;
@Entity public class Product {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
public String title,description,storedFilename; public double price;
public Product(){}
public Product(String title,String description,double price,String storedFilename){this.title=title;this.description=description;this.price=price;this.storedFilename=storedFilename;}
}