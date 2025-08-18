package com.demo.contoller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.demo.model.Category;
import com.demo.model.Product;
import com.demo.service.CartService;
import com.demo.service.CategoryService;
import com.demo.service.ProductService;
import com.demo.service.UserService;
import com.demo.model.UserDtls;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {
	
	@Autowired
	private ProductService productService;
	
	@Autowired
	private CategoryService categoryService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private CartService cartservice;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@GetMapping("/")
	public String index(Model m) {
		List<Category> categories = categoryService.getAllActiveCategory();
		m.addAttribute("categories",categories);
		return "homepage";
	}
	
	@GetMapping("/test")
	public String test() {
		return"test";
	}
	
	@GetMapping("/contactus")
	public String contactUs() {
		return "contact";
	}
	
	@GetMapping("/faqs")
	public String FAQs() {
		return "FAQs";
	}
	@GetMapping("/returnpolicy")
	public String returnpolicy() {
		return "returnpolicy";
	}
	@GetMapping("/termsandcondition")
	public String tandc() {
		return "tandc";
	}
	
	@GetMapping("/signin")
	public String login() {
		return "login";
	}
	
	
	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countCart = cartservice.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		}else {
			m.addAttribute("user",null);
		}

//		List<Category> allActiveCategory = categoryService.getAllActiveCategory();
//		m.addAttribute("categorys", allActiveCategory);
	}
	@GetMapping("/register")
	public String register() {
		return "signup";
	}
	
	@GetMapping("/products")
	public String products(Model m,@RequestParam(value="category",defaultValue="") String category) {
		List<Product> product= productService.getAllActiveProduct(category);
	
		m.addAttribute("products",product);
		return "products";
	}
	
	@GetMapping("/product/{id}")
	public String productDetail(@PathVariable int id,Model m) {
		Product productById=productService.getProductById(id);
		m.addAttribute("product",productById);
		return "productdetail";
	}
	

	@Autowired
	private AuthenticationManager authenticationManager;

	@PostMapping("/saveUser")
	public String saveUser(@ModelAttribute UserDtls user,
	                       HttpSession session,
	                       @RequestParam("imageFile") MultipartFile imageFile,
	                       HttpServletRequest request) throws IOException {

	    // Store raw password before encoding
	    String rawPassword = user.getPassword();

	    // Encode the password once
	    user.setPassword(passwordEncoder.encode(rawPassword));

	    // Handle image
	    String imageName = imageFile.isEmpty() ? "default.jpg" : imageFile.getOriginalFilename();
	    user.setImage(imageName);

	    UserDtls savedUser = userService.saveUser(user);

	    if (savedUser != null) {
	        // Save image file
	        String uploadDir = "src/main/resources/static/img/profile_img";
	        File saveFile = new File(uploadDir);
	        if (!saveFile.exists()) {
	            saveFile.mkdirs();
	        }

	        Path path = Paths.get(saveFile.getAbsolutePath(), imageFile.getOriginalFilename());
	        Files.copy(imageFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

	        // Authenticate user with raw password
	        Authentication authentication = new UsernamePasswordAuthenticationToken(savedUser.getEmail(), rawPassword);
	        try {
	            authentication = authenticationManager.authenticate(authentication);
	            SecurityContextHolder.getContext().setAuthentication(authentication);
	        } catch (Exception e) {
	            session.setAttribute("errorMsg", "Auto-login failed: " + e.getMessage());
	            return "redirect:/signin";
	        }

	        session.setAttribute("succMsg", "Registered and logged in successfully!");
	        return "redirect:/";

	    } else {
	        session.setAttribute("errorMsg", "Registration failed. Please try again.");
	        return "redirect:/register";
	    }
	}

	@GetMapping("/search")
	public String searchProduct(@RequestParam String ch, Model m) {
		List<Product> searchProducts = productService.searchProduct(ch);
		m.addAttribute("products", searchProducts);
		List<Category> categories = categoryService.getAllActiveCategory();
		m.addAttribute("categorys", categories);
		return "products";

	}

	
}
