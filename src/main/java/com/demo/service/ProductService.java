package com.demo.service;

import java.util.List;

import com.demo.model.Product;

public interface ProductService {

	public  Product saveProduct(Product product);
	
	public List<Product> getAllProduct();
	
	public Boolean deleteProduct(int id);
	
	public Product getProductById(int id);
	
	public List<Product> getAllActiveProduct(String category);
	
	public List<Product> searchProduct(String ch);
}
