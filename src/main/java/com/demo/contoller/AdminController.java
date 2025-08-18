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
import com.demo.model.UserDtls;
import com.demo.service.CartService;
import com.demo.service.CategoryService;
import com.demo.service.ProductService;
import com.demo.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private CategoryService categoryService;
	
	@Autowired
	private ProductService productService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private CartService cartservice;
	
	@GetMapping("/")
	public String home() {
		return "admin/home";
	}
	
	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countCart = cartservice.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		}else{
			m.addAttribute("user",null);
		}

//		List<Category> allActiveCategory = categoryService.getAllActiveCategory();
//		m.addAttribute("categorys", allActiveCategory);
	}
	
	@GetMapping("/category")
	public String category(Model m) {
		m.addAttribute("categorys",categoryService.getAllCategory());
		return "admin/category";
	}
	
	@PostMapping("/savecategory")
	public String saveCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file, HttpSession session) throws IOException {
		
		String imageName=file != null ? file.getOriginalFilename() : "default.jpg";
		category.setImageName(imageName);
		
		Boolean existCategory=categoryService.existCategory(category.getName());
		 
		if(existCategory) {
			session.setAttribute("errorMsg", "Category name already exist");
		} else {
			Category saveCategory=categoryService.saveCategory(category);
			
			if(ObjectUtils.isEmpty(saveCategory)) {
				session.setAttribute("errorMsg", "not saved! internal error");
			}else {
				String uploadDir = "src/main/resources/static/img/category_img";
				File saveFile = new File(uploadDir);
				if (!saveFile.exists()) {
				    saveFile.mkdirs(); // Create directory if it doesn't exist
				}

				Path path = Paths.get(saveFile.getAbsolutePath(), file.getOriginalFilename());
				
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				session.setAttribute("succMsg", "Saved successfully");
			}
		}
		
		categoryService.saveCategory(category);
		return "redirect:/admin/category";
	}
	
	@GetMapping("/deleteCategory/{id}")
	public String deleteCategory(@PathVariable int id, HttpSession session) {
		Boolean deleteCategory=categoryService.deleteCategory(id);
		
		if(deleteCategory) {
			session.setAttribute("succMsg", "Delete Category Successfully");
		}else {
			session.setAttribute("errorMsg", "server error");
		}
		
		return "redirect:/admin/category";
	}
	
	@GetMapping("/loadEditCategory/{id}")
	public String loadEditCategory(@PathVariable int id,Model m) {
		m.addAttribute("category",categoryService.getCategoryById(id));
		return "admin/edit_category";
	}
	
	@PostMapping("/updateCategory")
	public String updateCategory(@ModelAttribute Category category,@RequestParam("file") MultipartFile file,HttpSession session) throws IOException {
		
		Category oldCategory=categoryService.getCategoryById(category.getId());
		
		String imageName = file.isEmpty() ? oldCategory.getImageName() : file.getOriginalFilename();
		
		if(!ObjectUtils.isEmpty(category)) {
		
			oldCategory.setName(category.getName());
			oldCategory.setIsActive(category.getIsActive());
			oldCategory.setImageName(imageName);
		}
		
		Category updateCategory = categoryService.saveCategory(oldCategory);
		
		if(!ObjectUtils.isEmpty(updateCategory)) {
			
			if(!file.isEmpty()) {
				String uploadDir = "src/main/resources/static/img/category_img";
				File saveFile = new File(uploadDir);
				if (!saveFile.exists()) {
				    saveFile.mkdirs(); // Create directory if it doesn't exist
				}

				Path path = Paths.get(saveFile.getAbsolutePath(), file.getOriginalFilename());
				
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				session.setAttribute("succMsg", "Saved successfully");
			}
			session.setAttribute("succMsg", "category update success");
		}else {
			session.setAttribute("errorMsg", "not update server error");
		}
		return "redirect:/admin/loadEditCategory/" + category.getId();
	}
	
	@GetMapping("/product")
	public String product(Model m) {
		List<Category> categories=categoryService.getAllCategory();
		m.addAttribute("categories",categories);
		return "admin/product";
	}
	
	@PostMapping("/saveProduct")
	public String saveProduct(@ModelAttribute Product product, HttpSession session, @RequestParam("file") MultipartFile image) throws IOException {
		
		String imageName = image.isEmpty() ? "default.jpg" : image.getOriginalFilename();
		
		product.setImage(imageName);
		product.setDiscount(0);
		product.setDiscountprice(product.getPrice());
		Product saveProduct=productService.saveProduct(product);
		
		if(!ObjectUtils.isEmpty(saveProduct)) {
			String uploadDir = "src/main/resources/static/img/product_img";
			File saveFile = new File(uploadDir);
			if (!saveFile.exists()) {
			    saveFile.mkdirs(); // Create directory if it doesn't exist
			}

			Path path = Paths.get(saveFile.getAbsolutePath(), image.getOriginalFilename());
			
			Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			
			session.setAttribute("succMsg", "Product saved success");
		}else {
			session.setAttribute("errorMsg", "Something error please try again because i am tired");
		}
		return "redirect:/admin/product" ;
		
	}
	
	@GetMapping("/viewproduct")
	public String viewProduct(Model m) {
		m.addAttribute("products",productService.getAllProduct());
		return "admin/viewproduct";
	}
	
	@GetMapping("/deleteproduct/{id}")
	public String deleteproduct(@PathVariable int id, HttpSession session) {
		Boolean deleteProduct=productService.deleteProduct(id);
		
		if(deleteProduct) {
			session.setAttribute("succMsg", "Delete Category Successfully");
		}else {
			session.setAttribute("errorMsg", "server error");
		}
		
		return "redirect:/admin/viewproduct";
	}
	
	@GetMapping("/loadEditProduct/{id}")
	public String laodEditProduct(@PathVariable int id,Model m) {
		m.addAttribute("product",productService.getProductById(id));
		m.addAttribute("categories",categoryService.getAllCategory());
		return "admin/edit_product";
	}
	
	@PostMapping("/updateProduct")
	public String updateProduct(@ModelAttribute Product product,HttpSession session,@RequestParam("file") MultipartFile image) throws IOException {
		
		Product oldProduct=productService.getProductById(product.getId());
		
		if (product.getDiscount() < 0 || product.getDiscount() > 100) {
			session.setAttribute("errorMsg", "invalid Discount");
			return "redirect:/admin/loadEditProduct/" + product.getId();
		}
	String imagename = image.isEmpty() ? oldProduct.getImage() : image.getOriginalFilename();
		
		if(!ObjectUtils.isEmpty(product)) {
		
			oldProduct.setTitle(product.getTitle());
			oldProduct.setDescription(product.getDescription());
			
			oldProduct.setPrice(product.getPrice());
			oldProduct.setStock(product.getStock());
			oldProduct.setImage(imagename);
			oldProduct.setDiscount(product.getDiscount());
			oldProduct.setIsActive(product.getIsActive());
			Double discount = product.getPrice() * (product.getDiscount() / 100.0);
			Double discountPrice = product.getPrice() - discount;
			oldProduct.setDiscountprice(discountPrice);
		}
		
		Product updateProduct = productService.saveProduct(oldProduct);
		
		if(!ObjectUtils.isEmpty(updateProduct)) {
			
			if(!image.isEmpty()) {
				String uploadDir = "src/main/resources/static/img/product_img";
				File saveFile = new File(uploadDir);
				if (!saveFile.exists()) {
				    saveFile.mkdirs(); // Create directory if it doesn't exist
				}

				Path path = Paths.get(saveFile.getAbsolutePath(), image.getOriginalFilename());
				
				Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				session.setAttribute("succMsg", "Saved successfully");
			}
			session.setAttribute("succMsg", "category update success");
		}else {
			session.setAttribute("errorMsg", "not update server error");
		}
		return "redirect:/admin/loadEditProduct/" + product.getId();
	}
}
