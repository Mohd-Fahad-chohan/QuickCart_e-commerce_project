package com.demo.service.impl;

import java.io.File;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.demo.model.Category;
import com.demo.model.Product;
import com.demo.repositiry.ProductRepository;
import com.demo.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

	@Autowired
	private ProductRepository productRepo;
	
	@Override
	public Product saveProduct(Product product) {
		
		return productRepo.save(product);
	}

	@Override
	public List<Product> getAllProduct() {
		
		return productRepo.findAll();
	}

	@Override
	public Boolean deleteProduct(int id) {
		
		Product product = productRepo.findById(id).orElse(null);
		
		if(!ObjectUtils.isEmpty(product)) {
			String uploadDir="src/main/resources/static/img/product_img";
			File file=new File(uploadDir + product.getImage());
			if(file.exists()) {
				file.delete();
			}
			productRepo.delete(product);
			return true;
		}
		return false;
	}

	@Override
	public Product getProductById(int id) {
		Product product = productRepo.findById(id).orElse(null);
		return product;
	}

	@Override
	public List<Product> getAllActiveProduct (String category) {
		List<Product> product= null;
		if(ObjectUtils.isEmpty(category)) {
			product=productRepo.findByIsActiveTrue();
		}else {
			product=productRepo.findByCategory(category);
		}
		return product;
	}
	
	@Override
	public List<Product> searchProduct(String ch) {
		return productRepo.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch);
	}

}
